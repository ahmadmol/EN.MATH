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
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(
                                when (page) {
                                    0 -> R.drawable.entry_hero_onboarding_01_learn
                                    1 -> R.drawable.entry_hero_onboarding_02_study
                                    else -> R.drawable.entry_hero_onboarding_03_progress
                                }
                            ),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .heightIn(max = 340.dp)
                                .clip(RoundedCornerShape(24.dp)),
                            contentScale = ContentScale.Fit
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = when (page) {
                                    0 -> entryText(R.string.entry_copy_7)
                                    1 -> entryText(R.string.entry_copy_8)
                                    else -> entryText(R.string.entry_copy_9)
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = when (page) {
                                    0 -> entryText(R.string.entry_copy_10)
                                    1 -> entryText(R.string.entry_copy_11)
                                    else -> entryText(R.string.entry_copy_12)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        }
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
            Button(
                onClick = {
                    if (pager.currentPage == 2) finish()
                    else scope.launch { pager.scrollToPage(pager.currentPage + 1) }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("onboarding-continue"),
                shape = RoundedCornerShape(27.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = if (pager.currentPage == 2) entryText(R.string.entry_copy_13) else entryText(R.string.entry_copy_14),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
            }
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
