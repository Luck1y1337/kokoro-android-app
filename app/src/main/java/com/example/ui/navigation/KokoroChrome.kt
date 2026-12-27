package com.example.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.KokoroRoutes
import com.example.ui.theme.BannerSubText
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroMotion
import com.example.ui.theme.KokoroThemeTokens
import com.example.ui.theme.NightIndigo
import com.example.ui.theme.NotoSerifJpFamily

data class NavDestinationItem(
    val route: String,
    val labelKey: String,
    val icon: ImageVector,
    val deferred: Boolean = false
)

/**
 * Clean editorial KOKORO top bar.
 * Phase 0 fix: removed technical "Локальное демо" status clutter from header (moved to Settings).
 */
@Composable
fun KokoroTopBar(
    isHome: Boolean,
    showBrand: Boolean,
    isDark: Boolean,
    t: (String) -> String,
    onBrandClick: () -> Unit,
    onSearchClick: () -> Unit,
    onToggleTheme: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val barBg = if (isHome) NightIndigo else colors.paper
    val contentTint = if (isHome) Color(0xFFFFF5E8) else colors.ink

    Surface(
        color = barBg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBrand) {
                Row(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("top_bar_brand")
                        .clickable(onClick = onBrandClick)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.art_logo),
                        contentDescription = "KOKORO",
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Text(
                        text = "KOKORO",
                        fontFamily = NotoSerifJpFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        letterSpacing = (-0.5).sp,
                        color = contentTint
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            IconButton(
                onClick = onSearchClick,
                modifier = Modifier.testTag("top_bar_search")
            ) {
                Icon(
                    imageVector = KokoroIcons.Search,
                    contentDescription = t("search"),
                    tint = contentTint
                )
            }
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.testTag("top_bar_theme_toggle")
            ) {
                Icon(
                    imageVector = if (isDark) KokoroIcons.LightMode else KokoroIcons.DarkMode,
                    contentDescription = t(if (isDark) "light" else "dark"),
                    tint = contentTint
                )
            }
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.testTag("top_bar_settings")
            ) {
                Icon(
                    imageVector = KokoroIcons.Settings,
                    contentDescription = t("settings"),
                    tint = contentTint
                )
            }
        }
    }
}

@Composable
fun KokoroBottomBar(
    currentRoute: String,
    t: (String) -> String,
    onSelect: (String) -> Unit,
    onOpenMore: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val items = listOf(
        Triple(KokoroRoutes.HOME, "home", KokoroIcons.Home),
        Triple(KokoroRoutes.COURSES, "courses", KokoroIcons.BookOpen),
        Triple(KokoroRoutes.REVIEW, "review", KokoroIcons.Layers),
        Triple(KokoroRoutes.PRACTICE, "practice", KokoroIcons.Edit)
    )
    val activeSlot = when (currentRoute) {
        KokoroRoutes.HOME -> 0
        KokoroRoutes.COURSES, KokoroRoutes.LESSON -> 1
        KokoroRoutes.REVIEW -> 2
        KokoroRoutes.PRACTICE, KokoroRoutes.QUIZ -> 3
        else -> 4
    }

    Surface(
        color = colors.card,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        border = BorderStroke(1.dp, colors.line),
        shadowElevation = if (colors.isDark) 0.dp else 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            items.forEachIndexed { idx, (route, labelKey, icon) ->
                BottomNavItem(
                    label = t(labelKey),
                    icon = icon,
                    selected = activeSlot == idx,
                    testTag = "bottom_nav_$route",
                    onClick = { onSelect(route) },
                    modifier = Modifier.weight(1f)
                )
            }
            BottomNavItem(
                label = t("more"),
                icon = KokoroIcons.Menu,
                selected = activeSlot == 4,
                testTag = "bottom_nav_more",
                onClick = onOpenMore,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokoroThemeTokens.colors
    val haptic = LocalHapticFeedback.current
    val pillBg by animateColorAsState(
        targetValue = if (selected) colors.tint else Color.Transparent,
        animationSpec = tween(if (KokoroThemeTokens.reduceMotion) 0 else KokoroMotion.QUICK_MS),
        label = "nav_pill"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) colors.accent else colors.ink,
        animationSpec = tween(if (KokoroThemeTokens.reduceMotion) 0 else KokoroMotion.QUICK_MS),
        label = "nav_tint"
    )

    Column(
        modifier = modifier
            .heightIn(min = 60.dp)
            .clip(RoundedCornerShape(14.dp))
            .testTag(testTag)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .width(34.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (selected) colors.accent else Color.Transparent)
        )
        Box(
            modifier = Modifier
                .width(50.dp)
                .height(30.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(pillBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                fontSize = 11.sp
            ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KokoroMoreSheet(
    currentRoute: String,
    destinations: List<NavDestinationItem>,
    t: (String) -> String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    val colors = KokoroThemeTokens.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.card,
        contentColor = colors.ink,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = t("more"),
                style = MaterialTheme.typography.titleLarge,
                color = colors.ink,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
            destinations.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { dest ->
                        val selected = currentRoute == dest.route ||
                            (currentRoute == KokoroRoutes.LESSON && dest.route == KokoroRoutes.COURSES)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) colors.tint else colors.paperSubtle,
                            border = BorderStroke(
                                1.dp,
                                if (selected) colors.accent else colors.line
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .testTag("more_item_${dest.route}")
                                .clickable {
                                    onDismiss()
                                    onSelect(dest.route)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = dest.icon,
                                    contentDescription = null,
                                    tint = if (selected) colors.accent else colors.ink,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = t(dest.labelKey),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) colors.accent else colors.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (dest.deferred) {
                                        Text(
                                            text = t("deferredBadge"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.soft,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
fun KokoroSidebar(
    currentRoute: String,
    destinations: List<NavDestinationItem>,
    t: (String) -> String,
    onSelect: (String) -> Unit
) {
    val colors = KokoroThemeTokens.colors
    Box(
        modifier = Modifier
            .width(236.dp)
            .fillMaxHeight()
            .background(NightIndigo)
    ) {
        Image(
            painter = painterResource(id = R.drawable.art_gate),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .align(Alignment.BottomCenter)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        0.0f to NightIndigo,
                        0.5f to NightIndigo.copy(alpha = 0.72f),
                        1.0f to NightIndigo.copy(alpha = 0.25f)
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 18.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .clickable { onSelect(KokoroRoutes.HOME) }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.art_logo),
                    contentDescription = "KOKORO",
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Column {
                    Text(
                        text = "KOKORO",
                        fontFamily = NotoSerifJpFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = Color.White
                    )
                    Text(
                        text = "こころ",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 3.sp),
                        color = BannerSubText
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            destinations.forEach { dest ->
                val selected = currentRoute == dest.route ||
                    (currentRoute == KokoroRoutes.LESSON && dest.route == KokoroRoutes.COURSES)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) colors.action else Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { onSelect(dest.route) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = dest.icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = t(dest.labelKey),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
