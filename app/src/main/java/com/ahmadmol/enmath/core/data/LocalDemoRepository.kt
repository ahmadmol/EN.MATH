package com.ahmadmol.enmath.core.data

import android.content.Context
import android.content.SharedPreferences
import com.ahmadmol.enmath.core.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Local demo session/preferences only. Never stores passwords or sends network requests. */
class LocalDemoRepository internal constructor(
    private val allowDemoAccounts: Boolean = true,
    private val internalContentEnabled: Boolean = true,
    private val preferences: (String) -> SharedPreferences,
) : LearningRepository, StudentStores, LocalProfiles {
    internal constructor(allowDemoAccounts: Boolean, preferences: (String) -> SharedPreferences) :
        this(allowDemoAccounts, true, preferences)

    constructor(context: Context) : this(
        context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0,
        context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0,
        { name -> context.getSharedPreferences(name, Context.MODE_PRIVATE) })
    private val prefs = preferences("enmath_demo")
    private val local = LocalLearnerStore(preferences)
    private val studentSession = StudentSession({ state.value }, this)
    override val planner = PlannerRepository(preferences, studentSession) { state.value }
    override val sourceWorkspace = SourceWorkspaceRepository(preferences, studentSession) { state.value }
    override val grade9Study = Grade9StudyRepository(preferences, studentSession) { state.value }
    override val naturePractice = NaturePracticeRepository(preferences, studentSession) { state.value }
    override val focusSessions = FocusSessionRepository(preferences, current = { state.value }, session = studentSession)
    override val studentExperience = ModernStudentRepository(preferences, { state.value }, session = studentSession, evidence = {
        val s = state.value
        buildMap {
            StudentCatalog.attempts(s).filter { it.answers.values.any(String::isNotBlank) }.forEach {
                put("practice:${it.commandId}", it.timestamp)
            }
            StudentCatalog.scope(s)?.let { scope ->
                (grade9Study.read(scope) as? G9StudyRead.Ready)?.data?.attempts?.forEach {
                    if (it.record.answers.values.any(String::isNotBlank)) put("g9-pilot:${it.record.commandId}", it.record.timestamp)
                }
                // Finished Nature sessions only. Drafts, source visits and unapproved QA stay out.
                (naturePractice.read(scope) as? NatureRead.Ready)?.data?.attempts?.forEach { attempt ->
                    if (attempt.answers.values.any(String::isNotBlank)) put("nature:${attempt.id}", attempt.finishedAt)
                }
            }
        }
    })
    private val legacyProduct = runCatching { ProductCodec.load(prefs) }
    // New isolated guest scope; unscoped legacy progress is never assigned to it.
    private val guestId = prefs.getString("w1_guest_uuid", null) ?: java.util.UUID.randomUUID().toString().also {
        if (!prefs.edit().putString("w1_guest_uuid", it).commit()) throw LocalDataWriteFailed()
    }

    private fun <T : Enum<T>> enumValue(value: String?, values: Array<T>, fallback: T): T =
        values.find { it.name == value } ?: fallback

    private val sessionEpoch = System.nanoTime()
    private val _state =
        MutableStateFlow(
            LearningState(
                internalContentEnabled = internalContentEnabled,
                localGuestId = guestId,
                generation = sessionEpoch,
                user =
                    prefs.getString("name", null)?.let {
                        User(
                            it,
                            prefs.getString("email", "").orEmpty(),
                            enumValue(
                                prefs.getString("role", null),
                                AccountType.entries.toTypedArray(),
                                AccountType.Guest,
                            ),
                        ).takeIf { user -> legacyProduct.isSuccess && (allowDemoAccounts || user.type == AccountType.Guest) }
                    },
                completed =
                    prefs.getStringSet("completed", null)?.toSet()
                        ?: DemoContent.initiallyCompleted,
                lastLessonId = prefs.getString("last", "limits-practice").orEmpty(),
                theme =
                    enumValue(
                        prefs.getString("theme", null),
                        ThemeMode.entries.toTypedArray(),
                        ThemeMode.System,
                    ),
                language =
                    enumValue(
                        prefs.getString("language", null),
                        Language.entries.toTypedArray(),
                        Language.Arabic,
                    ),
                onboarded = prefs.getBoolean("onboarded", false),
                product = legacyProduct.getOrElse { ProductState() },
                storageIssue = if (legacyProduct.isFailure) "LEGACY_CORRUPT_PRESERVED" else null,
            )
        )
    override val state: StateFlow<LearningState> = _state.asStateFlow()

    // Additive account snapshots. Legacy keys remain available and are never deleted.
    // Historic markers are retained; they do not authorize new imports while D03 is open.
    private val legacyOwner = prefs.getString("personal_legacy_owner", null)
    // A single known pre-upgrade owner retains its existing submission/classroom ID.
    // This alias is scoped to that owner and is never inferred for subsequent accounts.
    private val legacyRecordId = prefs.getString("personal_legacy_record_id", null)
    // Retain an already recorded compatibility claim. Never infer one from a name or email prefix.
    private val recordOwners = legacyRecordId?.takeIf { it.isNotBlank() }
        ?.let { id -> legacyOwner?.let { mapOf(id to it) } }.orEmpty()
    private fun personalPrefs(user: User?) = user?.takeIf {
        it.type == AccountType.Guest || it.email.isNotBlank()
    }?.let {
        val owner = if (it.type == AccountType.Guest) "guest:$guestId" else LearningRules.activeStudentId(LearningState(user = it))
        val key = java.security.MessageDigest.getInstance("SHA-256")
            .digest(owner.toByteArray(Charsets.UTF_8)).joinToString("") { byte -> "%02x".format(byte) }
        preferences("enmath_personal_$key")
    }

    private fun studentRecords(): Map<String, StudentLearningRecord> =
        prefs.getStringSet("student_snapshot_files", emptySet()).orEmpty().mapNotNull { file ->
            val stored = preferences(file)
            val id = stored.getString("record_owner", null) ?: return@mapNotNull null
            runCatching { id to StudentLearningRecord(stored.getStringSet("completed", emptySet()).orEmpty().toSet(), ProductCodec.load(stored)) }.getOrNull()
        }.toMap()

    private fun shared(personal: ProductState, global: ProductState) = personal.copy(
        classes = global.classes, assignments = global.assignments, submissions = global.submissions,
        resources = global.resources, questions = global.questions, notifications = global.notifications,
    )

    init {
        val initial = _state.value
        // Unknown legacy ownership is retained in place for approved recovery, never inferred.
        if (initial.user?.type != AccountType.Teacher) {
            _state.value = initial.copy(product = shared(ProductState(), initial.product), completed = emptySet(), lastLessonId = "limits-practice")
        }
        personalPrefs(initial.user)?.takeIf { it.contains("product_v1") }?.let { scoped ->
            _state.value = _state.value.copy(
                product = shared(ProductCodec.load(scoped), initial.product),
                studentRecordId = scoped.getString("student_record_id", null),
                completed = scoped.getStringSet("completed", null)?.toSet() ?: emptySet(),
                lastLessonId = scoped.getString("last", "limits-practice").orEmpty(),
            )
        }
        if (_state.value.studentRecordId == null && initial.user?.type == AccountType.Student &&
            LearningRules.activeStudentId(initial) == legacyOwner) {
            _state.value = _state.value.copy(studentRecordId = legacyRecordId)
        }
        _state.value = _state.value.copy(studentRecords = studentRecords(), studentRecordOwners = recordOwners)
        local.resumeMigrations()
        local.active()?.let { profile ->
            try { activateLocal(profile) } catch (_: CorruptLocalData) {
                _state.value = _state.value.copy(user = null, completed = emptySet(), product = ProductState(),
                    localProfiles = local.profiles(), acknowledgedGuestStages = local.guestNotices(), legacyCandidates = local.legacyCandidates(), storageIssue = "CORRUPT_PROFILE_PRESERVED")
            }
        } ?: run {
            _state.value = _state.value.copy(localProfiles = local.profiles(), acknowledgedGuestStages = local.guestNotices(), legacyCandidates = local.legacyCandidates())
        }
        _state.value = _state.value.copy(catalogAvailable = _state.value.user != null)
    }

    private fun activateLocal(profile: LocalLearner) {
        val saved = local.load(profile.id)
        _state.value = _state.value.copy(user = profile.user(), localGuestId = profile.id.takeIf { profile.guest },
            studentRecordId = null, studentRecordOwners = emptyMap(), studentRecords = emptyMap(),
            catalogAvailable = true, generation = _state.value.generation + 1, reviewRequired = profile.legacySource != null,
            completed = saved.completed, lastLessonId = saved.last, product = saved.product,
            localProfiles = local.profiles(), acknowledgedGuestStages = local.guestNotices(), legacyCandidates = local.legacyCandidates(), storageIssue = null)
    }

    @Synchronized override fun createLocalProfile(name: String, stage: StudyStage, guest: Boolean) =
        local.create(name, stage, guest).also(::activateLocal)

    @Synchronized override fun selectLocalProfile(id: String) {
        local.select(id)
        activateLocal(requireNotNull(local.active()))
    }

    @Synchronized override fun importConfirmedLegacy(source: String, stage: StudyStage, name: String) =
        local.profiles().firstOrNull { it.legacySource == source }?.also {
            require(it.stage == stage); local.select(it.id); activateLocal(it)
        } ?: throw IllegalArgumentException("ReviewRequired: curriculum provenance is not verified; source preserved")

    @Synchronized override fun acknowledgeGuestNotice(stage: StudyStage) {
        local.acknowledgeGuestNotice(stage)
        _state.value = _state.value.copy(acknowledgedGuestStages = local.guestNotices())
    }

    @Synchronized override fun forgetLocalProfile(id: String) {
        val wasActive = local.active()?.id == id
        local.forget(id)
        if (wasActive) {
            _state.value = _state.value.copy(user = null, localGuestId = null, completed = emptySet(), product = ProductState(),
                studentRecordId = null, catalogAvailable = false, generation = _state.value.generation + 1)
        }
        _state.value = _state.value.copy(localProfiles = local.profiles())
    }

    @Synchronized fun reportStorageIssue() { _state.value = _state.value.copy(storageIssue = "LOCAL_STORAGE_UNAVAILABLE") }

    @Synchronized private fun update(transform: (LearningState) -> LearningState) {
        val state = transform(_state.value)
        state.user?.localId?.let { id ->
            val identity = local.profiles().first { it.id == id }
            require(state.user == identity.user()) { "Local identity and stage are immutable" }
            if (state.theme != _state.value.theme || state.language != _state.value.language || state.onboarded != _state.value.onboarded) {
                if (!prefs.edit().putString("theme", state.theme.name).putString("language", state.language.name)
                    .putBoolean("onboarded", state.onboarded).commit()) throw LocalDataWriteFailed()
            }
            local.save(id, LearnerSnapshot(state.completed, state.lastLessonId, state.product))
            _state.value = state
            return
        }
        val scoped = personalPrefs(state.user)
        // Check both stores before the first write; a corrupt global store must not partially
        // publish a successful personal update. Cross-store crash atomicity is DATA-01 work.
        ProductCodec.load(prefs)
        scoped?.let { ProductCodec.load(it) }
        if (scoped != null) {
            ProductCodec.save(scoped, state.product)
            if (!scoped.edit().putStringSet("completed", state.completed).putString("last", state.lastLessonId).putString("student_record_id", state.studentRecordId).commit()) throw LocalDataWriteFailed()
            if (state.user?.type == AccountType.Student) {
                val id = state.activeStudentId
                if (!scoped.edit().putString("record_owner", id).commit()) throw LocalDataWriteFailed()
                val owner = LearningRules.activeStudentId(LearningState(user = state.user))
                val hash = java.security.MessageDigest.getInstance("SHA-256")
                    .digest(owner.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
                if (!prefs.edit().putStringSet("student_snapshot_files",
                    prefs.getStringSet("student_snapshot_files", emptySet()).orEmpty() + "enmath_personal_$hash").commit()) throw LocalDataWriteFailed()
            }
            // Shared classroom records retain their existing storage and IDs.
            ProductCodec.save(prefs, shared(ProductCodec.load(prefs), state.product))
        } else if (state.user?.type == AccountType.Teacher) {
            ProductCodec.save(prefs, state.product)
        }
        val sessionSaved = prefs.edit().apply {
            putString("name", state.user?.name)
            putString("email", state.user?.email)
            putString("role", state.user?.type?.name)
            putString("theme", state.theme.name)
            putString("language", state.language.name)
            putBoolean("onboarded", state.onboarded)
        }.commit()
        if (!sessionSaved) throw LocalDataWriteFailed()
        _state.value = state.copy(studentRecords = studentRecords())
    }

    @Synchronized override fun signIn(user: User) {
        user.localId?.let { id ->
            require(local.profiles().first { it.id == id }.user() == user)
            selectLocalProfile(id); return
        }
        check(allowDemoAccounts || user.type == AccountType.Guest) { "Demo accounts are unavailable in production; Guest remains local" }
        // Flush the departing account before switching; never copy its personal state.
        update { it }
        val current = _state.value
        val global = ProductCodec.load(prefs)
        val scoped = personalPrefs(user)
        val id = LearningRules.activeStudentId(current.copy(user = user, studentRecordId = null))
        // D03 is open: even a historic inferred owner marker is not approval to import.
        val personal = if (scoped?.contains("product_v1") == true) ProductCodec.load(scoped) else ProductState()
        val completed = when {
            scoped?.contains("completed") == true -> scoped.getStringSet("completed", null).orEmpty().toSet()
            else -> emptySet()
        }
        update { current.copy(user = user, catalogAvailable = true, studentRecordId = scoped?.getString("student_record_id", null) ?: if (id == legacyOwner) legacyRecordId else null, product = shared(personal, global), completed = completed,
            lastLessonId = scoped?.getString("last", "limits-practice") ?: "limits-practice") }
    }

    @Synchronized override fun logout() {
        if (_state.value.user?.localId != null) {
            local.select(null)
            _state.value = _state.value.copy(user = null, localGuestId = null, completed = emptySet(),
                product = ProductState(), studentRecordId = null, catalogAvailable = false, generation = _state.value.generation + 1)
            return
        }
        update { it }
        update { it.copy(user = null, studentRecordId = null, completed = emptySet(), product = ProductState(), catalogAvailable = false) }
    }

    override fun finishOnboarding() = update { it.copy(onboarded = true) }

    @Synchronized override fun completeLesson(id: String) {
        if (_state.value.user?.localId == null && _state.value.lesson(id) != null)
            update { it.copy(completed = it.completed + id, lastLessonId = id) }
    }

    @Synchronized override fun openLesson(id: String) {
        if (_state.value.user?.localId == null && _state.value.lesson(id) != null) update { it.copy(lastLessonId = id) }
    }

    override fun setTheme(mode: ThemeMode) = update { it.copy(theme = mode) }

    override fun setLanguage(language: Language) = update { it.copy(language = language) }

    @Synchronized override fun changeProduct(transform: (ProductState) -> ProductState) {
        check(_state.value.user?.localId == null) { "A scoped operation is required for a local learner" }
        updateProduct(transform)
    }
    private fun updateProduct(transform: (ProductState) -> ProductState) = update {
        val next = transform(it.product)
        require(it.user?.localId == null || StudentCatalog.validDelta(it, next)) { "WrongStage or invalid learning provenance" }
        it.copy(product = next)
    }

    @Synchronized override fun recordLearning(owner: String?, command: String, lesson: String?,
        transform: (ProductState) -> ProductState): Boolean {
        val before = state.value
        if (before.user?.localId == null) return super<LearningRepository>.recordLearning(owner, command, lesson, transform)
        val scope = StudentCatalog.scope(before) ?: return false
        if (!StudentCatalog.accepts(before, scope) || !LearningRules.acceptsCommand(before, owner) || command.isBlank()) return false
        val next = transform(before.product)
        if (state.value !== before) return false
        if (command in before.product.learningCommands)
            return next == before.product // no new effect can hide behind an older receipt
        if (!StudentCatalog.validDelta(_state.value, next) || next.pendingGemEvents.filterNot { it in _state.value.product.pendingGemEvents }.any { it.id != command }) return false
        if (lesson != null && _state.value.lesson(lesson) == null) return false
        update { state -> state.copy(
            completed = if (lesson == null) state.completed else state.completed + lesson,
            lastLessonId = lesson ?: state.lastLessonId,
            product = next.copy(learningCommands = state.product.learningCommands + command,
                completionRefs = if (lesson == null) next.completionRefs else next.completionRefs +
                    (lesson to StudentCatalog.referenceKey(requireNotNull(StudentCatalog.ref(state, lesson)))))) }
        return true
    }

    @Synchronized override fun openScoped(scope: StudentScope, ref: ContentRef): Boolean {
        if (!StudentCatalog.accepts(state.value, scope) || !StudentCatalog.accepts(state.value, ref)) return false
        update { it.copy(lastLessonId = ref.lessonId) }; return true
    }
    @Synchronized override fun changeScoped(scope: StudentScope, transform: (ProductState) -> ProductState): Boolean {
        val before = state.value
        if (!StudentCatalog.accepts(before, scope)) return false
        val next = transform(before.product)
        if (state.value !== before) return false
        if (!StudentCatalog.validDelta(state.value, next) || next.pendingGemEvents != state.value.product.pendingGemEvents) return false
        updateProduct { next }; return true
    }
    @Synchronized override fun recordCommand(scope: StudentScope, ref: ContentRef?, command: String, payload: String,
        transform: (ProductState) -> ProductState): Boolean {
        val before = state.value
        if (!StudentCatalog.accepts(before, scope) || command.isBlank() || payload.isBlank() ||
            (ref != null && !StudentCatalog.accepts(before, ref))) return false
        val old = before.product
        val digest = java.security.MessageDigest.getInstance("SHA-256").digest("${scope.ownerId}|${scope.stage.name}|${scope.edition}|${ref?.let(StudentCatalog::referenceKey).orEmpty()}|$payload".toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        old.commandReceipts[command]?.let { return it == digest }
        if (command in old.learningCommands) return false // preserved legacy receipt has no comparable payload
        val next = transform(old)
        if (state.value !== before) return false
        if (!StudentCatalog.validDelta(state.value, next) || next.pendingGemEvents.filterNot { it in old.pendingGemEvents }.any { it.id != command }) return false
        update { it.copy(completed = if (ref == null) it.completed else it.completed + ref.lessonId,
            lastLessonId = ref?.lessonId ?: it.lastLessonId,
            product = next.copy(learningCommands = old.learningCommands + command,
                completionRefs = if (ref == null) next.completionRefs else next.completionRefs + (ref.lessonId to StudentCatalog.referenceKey(ref)),
                commandReceipts = old.commandReceipts + (command to digest))) }
        return true
    }

    @Synchronized fun lesson(scope: StudentScope, ref: ContentRef): Lesson? =
        if (StudentCatalog.accepts(state.value, scope) && StudentCatalog.accepts(state.value, ref)) state.value.lesson(ref.lessonId) else null

    @Synchronized fun recordScopedLearning(scope: StudentScope, ref: ContentRef?, command: String,
        transform: (ProductState) -> ProductState): Boolean {
        if (!StudentCatalog.accepts(state.value, scope) || (ref != null && !StudentCatalog.accepts(state.value, ref))) return false
        return recordLearning(LearningRules.sessionOwner(state.value), command, ref?.lessonId, transform)
    }

    @Synchronized override fun acknowledgeGem(owner: String, event: String) {
        val profile = local.profiles().find { it.id == owner }
            ?: return super<LearningRepository>.acknowledgeGem(owner, event)
        val saved = local.load(profile.id)
        if (saved.product.pendingGemEvents.none { it.id == event }) return
        val next = saved.copy(product = saved.product.copy(pendingGemEvents = saved.product.pendingGemEvents.filterNot { it.id == event }))
        local.save(profile.id, next)
        if (_state.value.user?.localId == owner) _state.value = _state.value.copy(product = next.product)
    }
}
