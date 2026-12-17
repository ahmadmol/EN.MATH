package com.ahmadmol.enmath.features.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.R
import com.ahmadmol.enmath.core.design.*
import kotlinx.coroutines.launch

@Composable fun LocalOnboarding(initialPage: Int = 0, onDone: () -> Unit) {
    val pager = rememberPagerState(initialPage = initialPage, pageCount = { 3 })
    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf(false) }
    val finish = { error = runCatching(onDone).isFailure }
    BackHandler(pager.currentPage > 0) { scope.launch { pager.scrollToPage(pager.currentPage - 1) } }
    val bgRes = when (pager.currentPage) {
        0 -> R.drawable.bg_onboarding_math
        1 -> R.drawable.bg_onboarding_plan
        else -> R.drawable.bg_onboarding_companions
    }
    EntryBackdrop(bgRes) {
        Column(
            Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .testTag("screen-onboarding")
                .align(Alignment.TopCenter)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                EntryBrand()
                TextButton(finish, Modifier.testTag("onboarding-skip")) {
                    Text(
                        entryText(R.string.entry_copy_6),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            HorizontalPager(pager, Modifier.weight(1f).testTag("onboarding-pager")) { page ->
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    val p = L3.c
                    Box(Modifier.fillMaxWidth().weight(1f, fill = false).padding(top = 28.dp, bottom = 8.dp), contentAlignment = Alignment.Center) {
                        when (page) {
                            0 -> L3EntryScene(com.ahmadmol.enmath.core.model.StudyStage.G9, 280.dp, girlMood = L3Mood.Study, single = L3Kind.G9F)
                            1 -> L3EntryScene(com.ahmadmol.enmath.core.model.StudyStage.G9, 280.dp, girlMood = L3Mood.Retry, single = L3Kind.G9M, tone = p.acc)
                            else -> L3EntryScene(com.ahmadmol.enmath.core.model.StudyStage.BAC, 280.dp, girlMood = L3Mood.Welcome)
                        }
                    }
                    Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = when (page) {
                                0 -> entryText(R.string.entry_copy_7)
                                1 -> entryText(R.string.entry_copy_8)
                                else -> entryText(R.string.entry_copy_9)
                            },
                            style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center, color = p.ink
                        )
                        Text(
                            text = when (page) {
                                0 -> entryText(R.string.entry_copy_10)
                                1 -> entryText(R.string.entry_copy_11)
                                else -> entryText(R.string.entry_copy_12)
                            },
                            style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, color = p.ink2,
                            modifier = Modifier.widthIn(max = 340.dp)
                        )
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { index ->
                    val active = index == pager.currentPage
                    Box(
                        Modifier
                            .size(width = if (active) 24.dp else 8.dp, height = 8.dp)
                            .background(
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(4.dp)
                            )
                    )
                }
            }
            L3Button(
                text = if (pager.currentPage == 2) entryText(R.string.entry_copy_13) else entryText(R.string.entry_copy_14),
                onClick = {
                    if (pager.currentPage == 2) finish()
                    else scope.launch { pager.scrollToPage(pager.currentPage + 1) }
                },
                modifier = Modifier.fillMaxWidth().testTag("onboarding-continue")
            )
            if (error) {
                Text(
                    entryText(R.string.entry_copy_15),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
