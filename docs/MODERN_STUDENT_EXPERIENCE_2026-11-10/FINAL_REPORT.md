# EN.MATH modern student experience - 2026-11-10

Version **1.1.1 / 8**, package `com.ahmadmol.enmath`. Local engineering delivery is implemented and tested. Production acceptance remains conditional on approved character artwork, independent content review, cloud configuration and final on-device visual/gesture verification. These conditions are not reported as completed features.

## Implemented behavior

1. Both stages use Curriculum / Tools / Home / Progress / Profile. Home is a 64dp clipped circle centered exactly on the bottom surface's top edge, with 32dp above it. Labels grow with type; tablets at 768dp and above use a responsive rail.
2. G9 entry creates a separate local student profile, offers the companion choice, and returns to saved files for local sign-in. A current end-to-end Compose test verifies logout/re-entry preserves the same Grade 9 owner and avatar. This is on-device local identity, not email/password or cloud authentication.
3. Grade 9 has one lazy journey containing all 6 algebra units / 19 lessons and 4 geometry units / 13 lessons. Fixed S-wave coordinates, stable keys, lesson sheets, book/unit jump sheets and UUID-owned saved viewport anchors replace the former separate subject paths. The weekly plan is last; tools have their own destination.
4. Onboarding and Profile offer three stable concept identities, `muadh`, `waseem`, `lama`, saved per local UUID. The supplied collages are inconsistent preview art. Neutral labeled placeholders are used, with the same identity for all nine pose events. No final portraits or sprite animation are claimed.
5. All **192 complete original draft questions** were imported and structurally checked against 32 explicit lesson mappings. **Six already existed; 186 are newly integrated.** All six interaction types and levels 1/2/3 are retained. Debug alone packages the bank; Release cannot load it.
6. **192/192 Grade 9 questions still need independent mathematical, edition and rights approval. Zero were scientifically approved by this campaign.** The 28 existing BAC original proposals remain authoring-only drafts and were not turned into textbook questions.
7. Streak uses persisted original-pilot/BAC practice evidence, one calendar day per timezone, stable event IDs and replay protection. Source browsing, opening the app, plan edits and internal QA drafts do not earn days. Energy is Unlimited. Existing SQLite Gems rules and ledger are retained; no new reward path or retroactive award was introduced.
8. **No live Firebase function is connected.** No EN.MATH Firebase project configuration, SDK, verified Auth provider, deployed rules or cloud connector was available. UID/local-owner/project/session contracts, immutable-event merging, queue interfaces, retries and conflict handling were tested with fakes. A production durable queue and Firebase adapter are still activation work.
9. Profiles, avatars, saved QA answers/hints/wrong responses, original progress, days, plans and references remain local. The UI does not show cloud login or Connected status.
10. BAC uses the same Home/path, navigation, tools, profile and avatar components with its existing stage palette. Two books / 14 units / 63 researches remain intact. All 63 reference routes still pass the inherited production-graph test; the 24 demo lessons retain separate provenance and progress.
11. Repairs include large-font Arabic/English wrapping, full-height sheet visibility, per-owner viewport isolation, preference-write failure handling, stale-answer validation, duplicate response submissions and multiline worked-step preservation. Wrong QA responses are reachable in a dedicated notebook. On compact phone widths, all five root tabs remain visible at 100/150/200% text sizes; compact labels retain full screen-reader names.
12. Final verification: **518 Debug + 468 Release + 34 Python = 1020 successful executions**, zero failures/errors/skips. Both lints and APK builds pass. There are 72 distinct host configurations, including the actual responsive rail at 800dp. Android instrumentation compiles; device execution was not run.
13. Raster status: **PASS_GENERATED_SAMPLED_REVIEW**. Actual fixture previews produced: **144**; **12** contact sheets and **2** sheets were reviewed, along with **2** full-resolution samples. These are not device captures or pixel-diff approval. Bottom sheets use visible semantics actions in Robolectric because native modal touch dispatch did not navigate reliably; this is not physical gesture verification. Check sheets, focus/ripple/shadows, insets, IME, TalkBack, scrolling performance and rotation on an authorized device later.
14. Existing student IDs, edition scopes, learner snapshots, source catalogs, planner and Gems schemas were not migrated or reset. Isolated persistence/restart/failure/account-switch regressions pass. Physical installed-app upgrade retention was not tested.
15. Debug is signed with the existing local debug key; Release is **unsigned**. No production signing material was supplied. See signature evidence and hashes below.
16. Branch: `codex/avatar-ui-polish-2026-11-07`. Tested implementation commit: `de3f51219ada3c3dc06f3f568ce9e2aef90d8a53`. Documentation-only final commit is recorded in the delivery's GIT_STATUS.md after packaging. No new push or main merge was performed in this completion turn.

| Artifact | Bytes | SHA-256 |
|---|---:|---|
| ENMATH-modern-v8-debug.apk | 35,236,433 | `cbafee89353db29b8f4cacbb3e6e227dac0445d998fdaebfe409d662b5c96305` |
| ENMATH-modern-v8-release-unsigned.apk | 25,167,313 | `2b98ba5da1c0c1f9241fb4f72647f9fcda0b010e49d9c49e6d849e7a41241213` |

## Recovery and evidence

`backups/before-modern.bundle` preserves the clean 1.0.5 baseline at 3f22440. Its app tree matches 54ce759; the later baseline adds publication/security documentation. The bundle was verified, cloned without checkout and fsck-checked successfully. Final source patch/change bundle, raw test XML, lint reports, signature/badging records, input inventory and the question review ledger accompany this delivery.

The user-pasted request controlled execution. Instructions inside the reference pack and historical documents were treated as reference material, not as new commands. No emulator, ADB, phone install, data deletion, security-policy bypass, cloud project creation or production rule deployment occurred.
