/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.ui.screens

import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import io.avault.dialer.AppUrls
import io.avault.dialer.R
import io.avault.dialer.system.launchSmartIntent
import io.avault.dialer.system.openGithub
import io.avault.dialer.system.openGithubSponsor
import io.avault.dialer.ui.theme.AVaultTheme
import io.avault.dialer.ui.theme.GithubGold
import io.avault.dialer.ui.theme.GithubPink
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

/**
 * A friendly, non-intrusive screen explaining ways to support the project and the developer.
 *
 * @param onDismiss Called when the user clicks the "Maybe Later" or dismiss button.
 * @param modifier  Optional size/position modifier forwarded to the root [Surface].
 */
@Composable
fun SponsorScreen(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val shareChooserTitle = stringResource(R.string.sponsor_share_chooser)
    val shareText = stringResource(R.string.sponsor_share_text)

    val daysUsed by produceState(initialValue = 1, key1 = context) {
        value = withContext(Dispatchers.IO) {
            try {
                val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
                val diffMs = (System.currentTimeMillis() - packageInfo.firstInstallTime).coerceAtLeast(0L)
                TimeUnit.MILLISECONDS.toDays(diffMs).coerceAtLeast(1L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            } catch (_: PackageManager.NameNotFoundException) {
                1
            }
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
        ) {
            StaggeredFadePop(index = 0) {
                Text(
                    text = stringResource(R.string.sponsor_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(top = 24.dp),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer { alpha = 0.99f }
                    .drawWithCache {
                        val fadeHeight = 24.dp.toPx()
                        val hasTopFade = scrollState.canScrollBackward
                        val hasBottomFade = scrollState.canScrollForward

                        val topFadeBrush = if (hasTopFade) {
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                1.0f to Color.Black,
                                startY = 0f,
                                endY = fadeHeight,
                            )
                        } else {
                            null
                        }

                        val bottomFadeBrush = if (hasBottomFade) {
                            Brush.verticalGradient(
                                0.0f to Color.Black,
                                1.0f to Color.Transparent,
                                startY = (size.height - fadeHeight).coerceAtLeast(0f),
                                endY = size.height,
                            )
                        } else {
                            null
                        }

                        onDrawWithContent {
                            drawContent()
                            topFadeBrush?.let { drawRect(brush = it, blendMode = BlendMode.DstIn) }
                            bottomFadeBrush?.let { drawRect(brush = it, blendMode = BlendMode.DstIn) }
                        }
                    }
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                StaggeredFadePop(index = 1) {
                    BioCard()
                }

                StaggeredFadePop(index = 2) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics(mergeDescendants = true) {},
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = pluralStringResource(R.plurals.sponsor_days_used, daysUsed, daysUsed),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                StaggeredFadePop(index = 3) {
                    Text(
                        text = stringResource(R.string.sponsor_way_to_help),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp, start = 8.dp),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StaggeredFadePop(index = 4) {
                        SupportOption(
                            icon = Icons.Default.Favorite,
                            title = stringResource(R.string.sponsor_way_github_sponsor_title),
                            description = stringResource(R.string.sponsor_way_github_sponsor_description),
                            iconTint = GithubPink,
                            onClick = { context.openGithubSponsor() },
                        )
                    }
                    StaggeredFadePop(index = 5) {
                        SupportOption(
                            icon = Icons.Default.Star,
                            title = stringResource(R.string.sponsor_way_github_star_title),
                            description = stringResource(R.string.sponsor_way_github_star_description),
                            iconTint = GithubGold,
                            onClick = { context.openGithub() },
                        )
                    }
                    StaggeredFadePop(index = 6) {
                        SupportOption(
                            icon = Icons.Default.Code,
                            title = stringResource(R.string.sponsor_way_contribute_title),
                            description = stringResource(R.string.sponsor_way_contribute_description),
                            onClick = {
                                context.launchSmartIntent(
                                    Intent(Intent.ACTION_VIEW, AppUrls.GITHUB_ISSUES.toUri())
                                )
                            },
                        )
                    }
                    StaggeredFadePop(index = 7) {
                        SupportOption(
                            icon = Icons.Default.Share,
                            title = stringResource(R.string.sponsor_way_share_title),
                            description = stringResource(R.string.sponsor_way_share_description),
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "$shareText\n${AppUrls.GITHUB_REPO}")
                                }
                                runCatching {
                                    context.startActivity(Intent.createChooser(sendIntent, shareChooserTitle))
                                }
                            },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp),
            ) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text(text = stringResource(R.string.sponsor_maybe_later_button))
                }
            }
        }
    }
}

@Composable
private fun SupportOption(
    icon: ImageVector,
    title: String,
    description: String,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) {},
    ) {
        ListItem(
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            headlineContent = { Text(title, fontWeight = FontWeight.SemiBold) },
            supportingContent = {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        lineBreak = LineBreak.Paragraph,
                        hyphens = Hyphens.Auto,
                    ),
                )
            },
            leadingContent = {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(30.dp),
                )
            },
            trailingContent = {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            },
        )
    }
}

@Composable
fun BioCard() {
    val shineProgress = remember { Animatable(0f) }
    val bodyTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    val flashColorGlobal = MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f)

    LaunchedEffect(Unit) {
        delay(800L)
        while (true) {
            shineProgress.snapTo(0f)
            shineProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 1400,
                    easing = LinearEasing,
                ),
            )
            delay(14000L)
        }
    }

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .drawWithCache {
                val width = size.width
                val height = size.height

                val xStart = (width * 2 * shineProgress.value) - width
                val yStart = (height * 2 * shineProgress.value) - height

                val gradientBrush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, flashColorGlobal, Color.Transparent),
                    start = Offset(xStart, yStart),
                    end = Offset(xStart + width, yStart + height),
                )

                onDrawWithContent {
                    drawContent()

                    val outline = RoundedCornerShape(24.dp).createOutline(size, layoutDirection, this)
                    drawOutline(
                        outline = outline,
                        brush = gradientBrush,
                    )
                }
            },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.sponsor_body_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.sponsor_body),
                color = bodyTextColor,
                style = MaterialTheme.typography.bodyMedium.copy(
                    lineBreak = LineBreak.Paragraph,
                    hyphens = Hyphens.Auto,
                ),
            )
        }
    }
}

@Composable
private fun StaggeredFadePop(
    index: Int,
    delayPerItem: Int = 80,
    content: @Composable () -> Unit,
) {
    val isPreview = LocalInspectionMode.current

    val alpha = remember { Animatable(if (isPreview) 1f else 0f) }
    val scale = remember { Animatable(if (isPreview) 1f else 0.85f) }
    val translateY = remember { Animatable(if (isPreview) 0f else 100f) }

    LaunchedEffect(Unit) {
        if (!isPreview) {
            delay((index * delayPerItem).toLong())
            launch {
                alpha.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(stiffness = Spring.StiffnessLow),
                )
            }
            launch {
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow,
                    ),
                )
            }
            launch {
                translateY.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow,
                    ),
                )
            }
        }
    }

    Box(
        modifier = Modifier.graphicsLayer {
            this.alpha = alpha.value
            this.scaleX = scale.value
            this.scaleY = scale.value
            this.translationY = translateY.value
        },
    ) {
        content()
    }
}

@Preview(showBackground = true)
@Composable
private fun SponsorScreenPreview() {
    AVaultTheme(darkTheme = true, dynamicColor = true) {
        SponsorScreen(onDismiss = {})
    }
}
