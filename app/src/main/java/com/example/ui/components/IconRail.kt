package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.NavTab
import com.example.ui.i18n.localizedNavLabel
import com.example.ui.i18n.tr
import com.example.ui.theme.TvAccentFillRail
import com.example.ui.theme.TvBorderMuted
import com.example.ui.theme.TvBorderSubtle
import com.example.ui.theme.TvGuideCyan
import com.example.ui.theme.TvLiveRed
import com.example.ui.theme.TvMoviesPurple
import com.example.ui.theme.TvPanelDark
import com.example.ui.theme.TvPillSurface
import com.example.ui.theme.TvSeriesOrange
import com.example.ui.theme.TvTextMuted
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary
import com.example.ui.theme.TvViolet

@Composable
fun IconRail(
    activeTab: NavTab,
    onSelectTab: (NavTab) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .width(74.dp)
            .fillMaxHeight()
            .testTag("icon_rail_container")
            .tvPanelCanvas(
                cornerRadius = 18.dp,
                fillColor = TvPanelDark,
                borderColor = TvBorderSubtle,
            ),
    ) {
        // Adapt vertical metrics proportionally so Profile, Search, Live TV, Guide, Movies,
        // Series, and Settings ALWAYS fit inside 1280x720 (and compact landscape viewports)
        // with Settings pinned cleanly at the bottom.
        val isCompact = maxHeight < 460.dp
        val isMedium = maxHeight in 460.dp..620.dp

        val railPadV: Dp = when {
            isCompact -> 8.dp
            isMedium -> 10.dp
            else -> 14.dp
        }
        val topBtnSize: Dp = when {
            isCompact -> 34.dp
            isMedium -> 40.dp
            else -> 44.dp
        }
        val profileCircleSize: Dp = when {
            isCompact -> 30.dp
            isMedium -> 34.dp
            else -> 38.dp
        }
        val itemHeight: Dp = when {
            isCompact -> 40.dp
            isMedium -> 48.dp
            else -> 54.dp
        }
        val itemGap: Dp = when {
            isCompact -> 3.dp
            isMedium -> 5.dp
            else -> 8.dp
        }
        val iconSize: Dp = when {
            isCompact -> 17.dp
            isMedium -> 20.dp
            else -> 22.dp
        }
        val labelSize: TextUnit = when {
            isCompact -> 8.5.sp
            isMedium -> 9.5.sp
            else -> 10.sp
        }
        val topGap: Dp = when {
            isCompact -> 3.dp
            isMedium -> 5.dp
            else -> 8.dp
        }

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth()
                .padding(vertical = railPadV, horizontal = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Profile circle
            var profileFocused by remember { mutableStateOf(false) }
            val profileCd = tr(R.string.cd_switch_profile)
            Box(
                modifier = Modifier
                    .size(topBtnSize)
                    .testTag("rail_profile_button")
                    .semantics { contentDescription = profileCd }
                    .tvInteractive(
                        focused = profileFocused,
                        focusScale = 1.08f,
                        onFocusChange = { profileFocused = it },
                        onClick = onOpenProfile,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(profileCircleSize)
                        .clip(CircleShape)
                        .drawBehind {
                            drawCircle(color = TvPillSurface)
                            drawCircle(
                                color = if (profileFocused) TvGuideCyan else TvBorderSubtle,
                                style = Stroke(width = if (profileFocused) 1.8.dp.toPx() else 1.dp.toPx()),
                            )
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountCircle,
                        contentDescription = null,
                        tint = if (profileFocused) TvGuideCyan else TvGuideCyan.copy(alpha = 0.8f),
                        modifier = Modifier.size(if (isCompact) 20.dp else 24.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(topGap))

            // Search icon
            var searchFocused by remember { mutableStateOf(false) }
            val searchCd = tr(R.string.cd_search)
            Box(
                modifier = Modifier
                    .size(topBtnSize)
                    .testTag("rail_search_button")
                    .semantics { contentDescription = searchCd }
                    .tvInteractive(
                        focused = searchFocused,
                        focusScale = 1.08f,
                        onFocusChange = { searchFocused = it },
                        onClick = onOpenSearch,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = if (searchFocused) TvViolet else TvViolet.copy(alpha = 0.82f),
                    modifier = Modifier.size(if (isCompact) 18.dp else 22.dp),
                )
            }

            Spacer(modifier = Modifier.height(topGap))
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(0.66f),
                thickness = 1.dp,
                color = TvBorderMuted,
            )
            Spacer(modifier = Modifier.height(topGap))

            // Primary colored TV+ destinations (Live TV, Guide, Movies, Series)
            Column(
                verticalArrangement = Arrangement.spacedBy(itemGap),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                RailNavItem(
                    tab = NavTab.LIVE_TV,
                    icon = Icons.Rounded.LiveTv,
                    accentColor = TvLiveRed,
                    active = activeTab == NavTab.LIVE_TV,
                    itemHeight = itemHeight,
                    iconSize = iconSize,
                    labelSize = labelSize,
                    onClick = { onSelectTab(NavTab.LIVE_TV) },
                )
                RailNavItem(
                    tab = NavTab.GUIDE,
                    icon = Icons.AutoMirrored.Rounded.ViewList,
                    accentColor = TvGuideCyan,
                    active = activeTab == NavTab.GUIDE,
                    itemHeight = itemHeight,
                    iconSize = iconSize,
                    labelSize = labelSize,
                    onClick = { onSelectTab(NavTab.GUIDE) },
                )
                RailNavItem(
                    tab = NavTab.MOVIES,
                    icon = Icons.Rounded.Movie,
                    accentColor = TvMoviesPurple,
                    active = activeTab == NavTab.MOVIES,
                    itemHeight = itemHeight,
                    iconSize = iconSize,
                    labelSize = labelSize,
                    onClick = { onSelectTab(NavTab.MOVIES) },
                )
                RailNavItem(
                    tab = NavTab.SERIES,
                    icon = Icons.Rounded.Tv,
                    accentColor = TvSeriesOrange,
                    active = activeTab == NavTab.SERIES,
                    itemHeight = itemHeight,
                    iconSize = iconSize,
                    labelSize = labelSize,
                    onClick = { onSelectTab(NavTab.SERIES) },
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Settings gear pinned at bottom
            RailNavItem(
                tab = NavTab.SETTINGS,
                icon = Icons.Rounded.Settings,
                accentColor = TvViolet,
                active = activeTab == NavTab.SETTINGS,
                itemHeight = itemHeight,
                iconSize = iconSize,
                labelSize = labelSize,
                onClick = { onSelectTab(NavTab.SETTINGS) },
            )
        }
    }
}

@Composable
private fun RailNavItem(
    tab: NavTab,
    icon: ImageVector,
    accentColor: Color,
    active: Boolean,
    itemHeight: Dp,
    iconSize: Dp,
    labelSize: TextUnit,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val showFrame = active || focused
    val navLabel = localizedNavLabel(tab)
    Column(
        modifier = Modifier
            .width(62.dp)
            .height(itemHeight)
            .testTag("rail_tab_${tab.name.lowercase()}")
            .semantics { contentDescription = navLabel }
            .tvInteractive(
                focused = focused,
                focusScale = 1.05f,
                onFocusChange = { focused = it },
                onClick = onClick,
            )
            .then(
                if (showFrame) {
                    Modifier.tvPanelCanvas(
                        cornerRadius = 12.dp,
                        fillBrush = TvAccentFillRail,
                        useGradientBorder = true,
                        showGlow = true,
                        activeBorderWidth = 1.5.dp,
                    )
                } else {
                    Modifier
                }
            )
            .padding(vertical = 3.dp, horizontal = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(iconSize + 3.dp)
                .drawBehind {
                    if (active || tab != NavTab.SETTINGS) {
                        drawCircle(
                            color = accentColor.copy(alpha = if (active) 0.24f else 0.14f),
                            radius = size.minDimension * 0.65f,
                        )
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (tab == NavTab.SETTINGS && active) TvGuideCyan else accentColor,
                modifier = Modifier.size(iconSize),
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = navLabel,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = labelSize,
                lineHeight = (labelSize.value + 1.5f).sp,
                fontWeight = if (active || focused) FontWeight.SemiBold else FontWeight.Medium,
                color = if (active || focused) TvTextPrimary else TvTextMuted,
            ),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
