package com.nuvio.app.features.player

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.Image
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.accentBrush
import com.nuvio.app.core.ui.themePalette
import com.nuvio.app.core.ui.nuvioTypeScale
import com.nuvio.app.features.streams.StreamBadge
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import com.nuvio.app.core.i18n.localizedEpisodeTitle

internal val PlayerTimelineContentInset = 2.dp

@Composable
internal fun PlayerTimelineDetails(
    title: String,
    seasonNumber: Int?,
    episodeNumber: Int?,
    episodeTitle: String?,
    releaseInfo: String?,
    metrics: PlayerLayoutMetrics,
    badges: List<StreamBadge> = emptyList(),
) {
    val typeScale = MaterialTheme.nuvioTypeScale
    Column(Modifier.padding(horizontal = PlayerTimelineContentInset)) {
        Text(
            text = title,
            style = typeScale.titleLg.copy(
                fontSize = metrics.titleSize,
                lineHeight = metrics.titleSize * 1.16f,
                fontWeight = FontWeight.Normal,
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (seasonNumber != null && episodeNumber != null) {
            val episodeCode = stringResource(Res.string.compose_player_episode_code_full, seasonNumber, episodeNumber)
            val displayEpisodeTitle = localizedEpisodeTitle(episodeTitle, episodeNumber)
            Text(
                text = if (displayEpisodeTitle.isNullOrBlank()) episodeCode else "$episodeCode • $displayEpisodeTitle",
                style = typeScale.bodyMd.copy(fontSize = metrics.episodeInfoSize),
                color = Color.White.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (badges.isNotEmpty()) {
            PlayerBadges(badges = badges, modifier = Modifier.padding(vertical = 4.dp))
        }
        if (!releaseInfo.isNullOrBlank()) {
            Text(
                text = releaseInfo,
                style = typeScale.labelSm.copy(fontSize = metrics.metadataSize),
                color = Color.White.copy(alpha = 0.68f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlayerTimeline(
    snapshot: PlayerPlaybackSnapshot,
    displayedPositionMs: Long,
    onScrubChange: (Long) -> Unit,
    onScrubFinished: (Long) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    /** Each chapter after the first gets a mark where it starts. */
    chapters: List<PlayerChapter> = emptyList(),
    sourceUrl: String? = null,
    sourceHeaders: Map<String, String> = emptyMap(),
) {
    val durationMs = snapshot.durationMs.coerceAtLeast(0L)
    val rangeEnd = durationMs.coerceAtLeast(1L).toFloat()
    val bufferedFraction = (snapshot.bufferedPositionMs.toFloat() / rangeEnd).coerceIn(0f, 1f)
    val accent = MaterialTheme.colorScheme.primary
    val accentBrush = MaterialTheme.themePalette.accentBrush()
    val description = stringResource(Res.string.player_seek_position)
    var scrubPosition by remember { mutableStateOf<Long?>(null) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isDragged by interactionSource.collectIsDraggedAsState()
    val isInteracting = enabled && durationMs > 0L && (isPressed || isDragged)
    val trackThickness by animateDpAsState(
        targetValue = if (isInteracting) 10.dp else 6.dp,
        animationSpec = tween(durationMillis = if (isInteracting) 140 else 180),
        label = "playerTimelineThickness",
    )

    val sliderState = remember(rangeEnd) { SliderState(trackRange = 0f..rangeEnd) }
    sliderState.value = displayedPositionMs.coerceIn(0L, durationMs).toFloat()

    var previewBitmap by remember(sourceUrl) { mutableStateOf<ImageBitmap?>(null) }
    var previewPosition by remember { mutableStateOf<Long?>(null) }
    var previewRequestPosition by remember { mutableStateOf<Long?>(null) }
    var trackWidthPx by remember { mutableStateOf(0) }
    val density = LocalDensity.current
    val isPreviewActive = isInteracting || previewPosition != null
    LaunchedEffect(isPreviewActive, previewRequestPosition, sourceUrl, sourceHeaders) {
        if (!isPreviewActive || sourceUrl.isNullOrBlank() || previewRequestPosition == null) {
            previewBitmap = null
        } else {
            delay(85)
            previewBitmap = loadPlayerSeekThumbnail(
                sourceUrl = sourceUrl,
                headers = sourceHeaders,
                positionMs = previewRequestPosition!!,
                maxWidth = 280,
            )
            previewBitmap = loadPlayerSeekThumbnail(
                sourceUrl = sourceUrl,
                headers = sourceHeaders,
                positionMs = previewRequestPosition!!,
                maxWidth = 720,
            ) ?: previewBitmap
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Slider(
            state = sliderState,
            onValueChange = { value ->
                val position = value.toLong().coerceIn(0L, durationMs)
                scrubPosition = position
                previewPosition = position
                previewRequestPosition = seekPreviewBucketMs(position)
                onScrubChange(position)
            },
            onValueChangeFinished = {
                onScrubFinished((scrubPosition ?: displayedPositionMs).coerceIn(0L, durationMs))
                scrubPosition = null
                previewPosition = null
                previewRequestPosition = null
                previewBitmap = null
            },
            enabled = enabled && durationMs > 0L,
            interactionSource = interactionSource,
            thumb = {},
            track = { state ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .onSizeChanged { trackWidthPx = it.width }
                        .drawBehind {
                            val trackHeight = trackThickness.toPx()
                            val trackOrigin = Offset(0f, 35.dp.toPx() - trackHeight / 2)
                            val radius = CornerRadius(trackHeight / 2)
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.3f),
                                topLeft = trackOrigin,
                                size = Size(size.width, trackHeight),
                                cornerRadius = radius,
                            )
                            drawRoundRect(
                                color = accent.copy(alpha = 0.35f),
                                topLeft = trackOrigin,
                                size = Size(size.width * bufferedFraction, trackHeight),
                                cornerRadius = radius,
                            )
                            drawRoundRect(
                                brush = accentBrush,
                                topLeft = trackOrigin,
                                size = Size(size.width * (state.value / rangeEnd).coerceIn(0f, 1f), trackHeight),
                                cornerRadius = radius,
                            )
                            if (durationMs > 0L) {
                                val markWidth = 2.dp.toPx()
                                chapters.forEach { chapter ->
                                    val fraction = chapter.startMs / rangeEnd
                                    if (fraction <= 0f || fraction >= 1f) return@forEach
                                    drawRect(
                                        color = Color.Black.copy(alpha = 0.6f),
                                        topLeft = Offset(size.width * fraction - markWidth / 2f, trackOrigin.y),
                                        size = Size(markWidth, trackHeight),
                                    )
                                }
                            }
                        },
                ) {
                    val bitmap = previewBitmap
                    val position = previewPosition
                    if (isPreviewActive && bitmap != null && position != null && trackWidthPx > 0) {
                        val fraction = (position.toFloat() / rangeEnd).coerceIn(0f, 1f)
                        val previewWidth = 144.dp
                        val previewWidthPx = with(density) { previewWidth.toPx() }
                        val desiredLeft = trackWidthPx * fraction - previewWidthPx / 2f
                        val clampedLeft = desiredLeft.coerceIn(0f, (trackWidthPx - previewWidthPx).coerceAtLeast(0f))
                        Column(
                            modifier = Modifier
                                .offset { IntOffset(clampedLeft.roundToInt(), with(density) { (-104).dp.roundToPx() }) }
                                .width(previewWidth)
                                .background(Color.Black.copy(alpha = 0.92f), RoundedCornerShape(10.dp))
                                .padding(4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Image(
                                bitmap = bitmap,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(80.dp).clip(RoundedCornerShape(7.dp)),
                            )
                            Text(
                                text = formatPlaybackTime(position),
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(top = 3.dp, bottom = 1.dp),
                            )
                        }
                    }
                }
            },
            modifier = modifier
                .fillMaxWidth()
                .height(24.dp)
                .wrapContentHeight(Alignment.Bottom, unbounded = true)
                .requiredHeight(48.dp)
                .semantics { contentDescription = description },
        )
    }
}

/**
 * The name of the chapter at [positionMs], or "Chapter N" when the file gives it none. Hidden when
 * "Show Chapter Title" is off.
 */
@Composable
internal fun PlayerChapterTitle(
    chapters: List<PlayerChapter>,
    positionMs: Long,
    modifier: Modifier = Modifier,
) {
    val settings by PlayerSettingsRepository.uiState.collectAsState()
    if (!settings.chapterTitleEnabled) return
    val index = PlayerChapters.indexAt(chapters, positionMs)
    if (index < 0) return
    Text(
        text = chapters[index].title ?: stringResource(Res.string.compose_player_chapter_number, index + 1),
        style = MaterialTheme.nuvioTypeScale.bodyMd,
        color = Color.White.copy(alpha = 0.9f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.padding(horizontal = PlayerTimelineContentInset),
    )
}


internal expect suspend fun loadPlayerSeekThumbnail(
    sourceUrl: String,
    headers: Map<String, String>,
    positionMs: Long,
    maxWidth: Int = 420,
): ImageBitmap?
