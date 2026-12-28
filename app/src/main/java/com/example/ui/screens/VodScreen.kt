package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.VodItem
import com.example.ui.components.CategoryPill
import com.example.ui.components.StatusBadgeRow
import com.example.ui.components.TvPlusListLoader
import com.example.ui.components.TvSkeletonCard
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.rememberSkeletonPulseAlpha
import com.example.ui.components.tvInteractive
import com.example.ui.components.tvPanelCanvas
import com.example.ui.i18n.localizedCategoryLabel
import com.example.ui.i18n.tr
import com.example.ui.theme.TvAccentGradient
import com.example.ui.theme.TvBackground
import com.example.ui.theme.TvBorderSubtle
import com.example.ui.theme.TvGold
import com.example.ui.theme.TvPanelOpaque
import com.example.ui.theme.TvPillSurface
import com.example.ui.theme.TvSurface
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary

private val VOD_CATEGORIES = listOf("Trending", "Sci-Fi", "Action", "Drama", "4K HDR")
private const val VOD_GRID_COLS = 6
private const val VOD_SKELETON_ROWS = 2

@Composable
fun VodScreen(
    pageTitle: String,
    items: List<VodItem>,
    selectedCategory: String,
    focusedItemId: String?,
    onSelectCategory: (String) -> Unit,
    onFocusItem: (VodItem) -> Unit,
    onWatchItem: (VodItem) -> Unit,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val filtered = remember(items, selectedCategory) {
        when (selectedCategory) {
            "Trending" -> items
            "4K HDR" -> items.filter { it.qualityBadge.contains("4K", true) }
            else -> items.filter { it.genres.any { g -> g.equals(selectedCategory, true) } }
                .ifEmpty { items }
        }
    }
    val heroItem = remember(filtered, focusedItemId) {
        filtered.firstOrNull { it.id == focusedItemId } ?: filtered.firstOrNull()
    }
    val visibleRowItems = remember(filtered) { filtered.take(VOD_GRID_COLS) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isCompactH = maxHeight < 460.dp
        val isMediumH = maxHeight in 460.dp..600.dp
        val isNarrowW = maxWidth < 680.dp

        val posterRowHeight: Dp = minOf(
            when {
                isCompactH -> 128.dp
                isMediumH -> 162.dp
                else -> 196.dp
            },
            maxHeight * 0.37f,
        ).coerceAtLeast(108.dp)
        val gap: Dp = if (isCompactH) 6.dp else 10.dp
        val heroTitleSize = when {
            isCompactH -> 18.sp
            isMediumH -> 24.sp
            else -> 28.sp
        }
        val ctaHeight: Dp = if (isCompactH) 34.dp else 44.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            // Header row (always full brightness — nothing dims during loading)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = pageTitle,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = if (isCompactH) 19.sp else 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = TvTextPrimary,
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                        ),
                    )
                    StatusBadgeRow(showLabel = !isCompactH && !isNarrowW)
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(if (isCompactH || isNarrowW) 4.dp else 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    VOD_CATEGORIES.forEach { category ->
                        CategoryPill(
                            keyId = category,
                            label = localizedCategoryLabel(category),
                            accentColor = categoryAccentColor(category),
                            isActive = category == selectedCategory,
                            onClick = { onSelectCategory(category) },
                            minHeight = if (isCompactH) 28.dp else 32.dp,
                            padH = if (isNarrowW) 7.dp else if (isCompactH) 9.dp else 13.dp,
                            padV = if (isCompactH) 4.dp else 6.dp,
                            fontSize = if (isNarrowW) 9.5.sp else if (isCompactH) 10.sp else 11.5.sp,
                        )
                    }
                }
            }

            if (filtered.isEmpty() || heroItem == null) {
                // Before any content exists: 2 rows of 6 pulsing 166:250 skeleton cards (#24242A, 12dp radius),
                // zero scrolling, plus 48×48 crimson loader 46dp up from bottom & flush right of this content region.
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("vod_skeleton_grid"),
                ) {
                    val pulseAlpha = rememberSkeletonPulseAlpha()
                    val gapH = if (isCompactH) 10.dp else 16.dp
                    val gapV = if (isCompactH) 8.dp else 14.dp
                    val maxCardWFromWidth = (maxWidth - gapH * (VOD_GRID_COLS - 1)) / VOD_GRID_COLS.toFloat()
                    val maxCardHFromHeight = (maxHeight - gapV) / VOD_SKELETON_ROWS.toFloat()
                    val cardH = minOf(250.dp, maxCardHFromHeight, maxCardWFromWidth * (250f / 166f)).coerceAtLeast(48.dp)
                    val cardW = (cardH * (166f / 250f)).coerceAtMost(166.dp)

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(gapV, Alignment.Top),
                    ) {
                        repeat(VOD_SKELETON_ROWS) { r ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(gapH),
                            ) {
                                repeat(VOD_GRID_COLS) { c ->
                                    val idx = r * VOD_GRID_COLS + c
                                    TvSkeletonCard(
                                        pulseAlpha = pulseAlpha,
                                        cornerRadius = 12.dp,
                                        modifier = Modifier
                                            .size(width = cardW, height = cardH)
                                            .testTag("vod_skeleton_card_$idx"),
                                    )
                                }
                            }
                        }
                    }

                    if (isLoading) {
                        TvPlusListLoader(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 0.dp, bottom = 46.dp),
                        )
                    }
                }
            } else {
                // Hero banner bounded via weight(1f) + clipToBounds so poster row below never overflows bottom edge
                val heroRes = heroItem.heroRes.takeIf { it != 0 } ?: R.drawable.img_hero_solaris
                val previewPainter = if (LocalInspectionMode.current) painterResource(heroRes) else null

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = true)
                        .clipToBounds()
                        .testTag("vod_hero_banner")
                        .tvPanelCanvas(
                            cornerRadius = 18.dp,
                            fillColor = TvSurface,
                            borderColor = TvBorderSubtle,
                        )
                        .clip(RoundedCornerShape(18.dp)),
                ) {
                    AsyncImage(
                        model = heroRes,
                        contentDescription = heroItem.title,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to TvPanelOpaque.copy(alpha = 0.96f),
                                    0.45f to TvPanelOpaque.copy(alpha = 0.88f),
                                    0.76f to TvPanelOpaque.copy(alpha = 0.20f),
                                    1.0f to Color.Transparent,
                                )
                            ),
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxWidth(0.68f)
                            .padding(
                                horizontal = if (isCompactH) 18.dp else 28.dp,
                                vertical = if (isCompactH) 8.dp else 14.dp,
                            ),
                        verticalArrangement = Arrangement.spacedBy(if (isCompactH) 3.dp else 6.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (heroItem.isTrending) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(TvPillSurface)
                                        .border(0.75.dp, TvBorderSubtle, RoundedCornerShape(50.dp))
                                        .padding(horizontal = 10.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = tr(R.string.cat_trending),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = TvTextPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                        maxLines = 1,
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(TvPillSurface)
                                    .border(0.75.dp, TvBorderSubtle, RoundedCornerShape(50.dp))
                                    .padding(horizontal = 10.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = heroItem.qualityBadge,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TvTextSecondary,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    maxLines = 1,
                                )
                            }
                        }

                        Text(
                            text = heroItem.title,
                            modifier = Modifier.testTag("vod_hero_title"),
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = heroTitleSize,
                                lineHeight = (heroTitleSize.value + 3f).sp,
                                fontWeight = FontWeight.Bold,
                                color = TvTextPrimary,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${heroItem.genres.joinToString(" • ")} • ${heroItem.runtime}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = if (isCompactH) 11.sp else 13.sp,
                                color = TvTextSecondary,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = TvGold,
                                    modifier = Modifier.size(if (isCompactH) 13.dp else 16.dp),
                                )
                                Text(
                                    text = "${heroItem.rating}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = TvTextPrimary,
                                        fontFeatureSettings = "tnum",
                                    ),
                                )
                            }
                            Text(
                                text = heroItem.audioSpec,
                                style = MaterialTheme.typography.labelMedium.copy(color = TvTextSecondary),
                                maxLines = 1,
                            )
                        }

                        if (!isCompactH) {
                            Spacer(modifier = Modifier.height(2.dp))
                        }

                        var ctaFocused by remember { mutableStateOf(false) }
                        Row(
                            modifier = Modifier
                                .height(ctaHeight)
                                .testTag("vod_watch_now_button")
                                .tvInteractive(
                                    focused = ctaFocused,
                                    focusScale = 1.05f,
                                    onFocusChange = { ctaFocused = it },
                                    onClick = { onWatchItem(heroItem) },
                                )
                                .tvPanelCanvas(
                                    cornerRadius = 12.dp,
                                    fillBrush = TvAccentGradient,
                                    useGradientBorder = ctaFocused,
                                    showGlow = true,
                                )
                                .padding(horizontal = if (isCompactH) 16.dp else 22.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = tr(R.string.vod_watch_now),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = if (isCompactH) 12.sp else 13.sp,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }

                // Content region under hero banner: non-scrolling 6-slot poster row fitting 100% inside content area,
                // plus 48×48 crimson loader anchored 46dp up from bottom and flush with right edge.
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(posterRowHeight)
                        .testTag("vod_poster_list"),
                ) {
                    val outerPadH = 6.dp
                    val outerPadV = if (isCompactH) 4.dp else 7.dp
                    val spacing = if (isCompactH || isNarrowW) 8.dp else 12.dp
                    val cardWidth = ((maxWidth - outerPadH * 2 - spacing * (VOD_GRID_COLS - 1)) / VOD_GRID_COLS.toFloat())
                        .coerceAtLeast(52.dp)

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = outerPadH, vertical = outerPadV),
                        horizontalArrangement = Arrangement.spacedBy(spacing),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        visibleRowItems.forEach { item ->
                            val isSelected = item.id == heroItem.id
                            VodPosterCard(
                                item = item,
                                cardWidth = cardWidth,
                                isSelected = isSelected,
                                compact = isCompactH,
                                onFocus = { onFocusItem(item) },
                                onClick = { onWatchItem(item) },
                            )
                        }
                    }

                    if (isLoading) {
                        TvPlusListLoader(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 0.dp, bottom = 46.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VodPosterCard(
    item: VodItem,
    cardWidth: Dp,
    isSelected: Boolean,
    compact: Boolean,
    onFocus: () -> Unit,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val active = isSelected || focused
    val posterRes = item.posterRes.takeIf { it != 0 } ?: R.drawable.img_card_neon_drift
    val previewPainter = if (LocalInspectionMode.current) painterResource(posterRes) else null

    Box(
        modifier = Modifier
            .width(cardWidth)
            .fillMaxHeight()
            .testTag("vod_poster_${item.id}")
            .tvInteractive(
                focused = active,
                focusScale = 1.035f,
                onFocusChange = {
                    focused = it
                    if (it) onFocus()
                },
                onClick = {
                    onFocus()
                    onClick()
                },
            )
            .tvPanelCanvas(
                cornerRadius = 12.dp,
                fillColor = TvSurface,
                borderColor = TvBorderSubtle,
                useGradientBorder = active,
                showGlow = active,
                activeBorderWidth = 2.dp,
            )
            .padding(3.dp)
            .clip(RoundedCornerShape(10.dp)),
    ) {
        AsyncImage(
            model = posterRes,
            contentDescription = item.title,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.36f to Color.Transparent,
                        1.0f to Color(0xEC0B0B0D),
                    )
                ),
        )
        val narrowCard = cardWidth < 96.dp
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .testTag("vod_poster_meta_${item.id}")
                .padding(
                    horizontal = if (compact || narrowCard) 5.dp else 8.dp,
                    vertical = if (compact) 4.dp else 6.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = Color.White,
                    fontSize = if (compact || narrowCard) 9.5.sp else 11.5.sp,
                    lineHeight = if (compact || narrowCard) 11.5.sp else 13.5.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${item.year} • ★ ${item.rating}",
                modifier = Modifier.testTag("vod_poster_year_${item.id}"),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color(0xFFE2E8F0),
                    fontSize = if (compact || narrowCard) 8.5.sp else 9.5.sp,
                    lineHeight = if (compact || narrowCard) 10.5.sp else 11.5.sp,
                    fontFeatureSettings = "tnum",
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
