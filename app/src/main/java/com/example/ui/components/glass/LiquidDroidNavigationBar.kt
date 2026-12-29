package com.example.ui.components.glass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.glass.BottomNavigationContact
import io.github.neoruaa.glasmio.glass.LocalGlassBackdrop
import io.github.neoruaa.glasmio.icons.SfSymbol
import io.github.neoruaa.glasmio.scaffold.GlasmioAdaptiveNavigationDefaults as DockDefaults
import io.github.neoruaa.glasmio.scaffold.GlasmioFloatingSearchButton as GlassFloatingSearchButton
import io.github.neoruaa.glasmio.scaffold.glasmioNavigationBarStyle as glassNavigationBarStyle
import io.github.neoruaa.glasmio.ui.CompactBottomControlSize
import io.github.neoruaa.glasmio.ui.GlasmioNavigationBar as GlassNavigationBar
import io.github.neoruaa.glasmio.ui.GlasmioNavigationBarStyle as GlassNavigationBarStyle
import io.github.neoruaa.glasmio.ui.GlasmioTabItem as GlassTabItem

private fun LiquidGlassNavItem.toSfSymbol(selected: Boolean): SfSymbol = when (id) {
    "home" -> if (selected) SfSymbol.HouseFilled else SfSymbol.House
    "actor_studio" -> if (selected) SfSymbol.SquareStackFilled else SfSymbol.SquareStack
    "onlyhaven" -> SfSymbol.Sparkles
    "kanime" -> if (selected) SfSymbol.StarFilled else SfSymbol.Star
    "settings" -> if (selected) SfSymbol.Settings else SfSymbol.Gearshape
    else -> SfSymbol.House
}

/**
 * Direct port of LiquidDroid's LiquidDock adapted for Garos's 5 core navigation tabs.
 *
 * Uses Glasmio's exact BottomNavigationContact, GlasmioNavigationBar (which natively supports
 * 4..5 tabs), compactProgress collapse into the active-tab circular button (44.dp), and the
 * adjacent GlasmioFloatingSearchButton anchored with the exact same spacing and surface height.
 */
@Composable
fun LiquidDroidNavigationBar(
    selectedId: String,
    onItemSelected: (LiquidGlassNavItem) -> Unit,
    onItemReselected: (LiquidGlassNavItem) -> Unit,
    modifier: Modifier = Modifier,
    items: List<LiquidGlassNavItem> = LiquidGlassNavItem.defaultNavItems,
    onSearch: (() -> Unit)? = null,
    searchContentDescription: String = "Search",
    compactProgress: State<Float> = remember { mutableFloatStateOf(0f) },
    onExpand: () -> Unit = {},
    windowInsets: WindowInsets = WindowInsets.navigationBars.union(WindowInsets.displayCutout)
        .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
        .union(WindowInsets(bottom = DockDefaults.PortraitLayoutSideMargin)),
) {
    val localizedLabels = items.map { item ->
        if (item.titleRes != 0) stringResource(id = item.titleRes) else item.title
    }
    val itemById = remember(items) { items.associateBy { it.id } }
    val resolvedSelectedKey = remember(items, selectedId) {
        if (items.any { it.id == selectedId }) selectedId else items.first().id
    }
    val tabs = remember(items, localizedLabels, resolvedSelectedKey) {
        items.mapIndexed { index, item ->
            val label = localizedLabels[index]
            GlassTabItem(
                key = item.id,
                label = label,
                contentDescription = label,
                symbol = item.toSfSymbol(selected = item.id == resolvedSelectedKey),
                badge = null,
            )
        }
    }

    val feedback by rememberUpdatedState(LocalHapticFeedback.current)
    val selectCallback by rememberUpdatedState(onItemSelected)
    val reselectCallback by rememberUpdatedState(onItemReselected)
    val searchCallback by rememberUpdatedState(onSearch)
    val expandCallback by rememberUpdatedState(onExpand)

    val changeTab = remember(itemById) {
        { key: String ->
            itemById[key]?.let { item ->
                feedback.performHapticFeedback(HapticFeedbackType.SegmentTick)
                selectCallback(item)
            }
            Unit
        }
    }
    val repeatTab = remember(itemById) {
        { key: String ->
            itemById[key]?.let { item ->
                feedback.performHapticFeedback(HapticFeedbackType.SegmentTick)
                reselectCallback(item)
            }
            Unit
        }
    }
    val expandTabs = remember {
        {
            feedback.performHapticFeedback(HapticFeedbackType.SegmentTick)
            expandCallback()
        }
    }
    val openSearch = remember {
        {
            searchCallback?.let {
                feedback.performHapticFeedback(HapticFeedbackType.VirtualKey)
                it()
            }
            Unit
        }
    }

    val style = glassNavigationBarStyle()
    val margin = if (style == GlassNavigationBarStyle.Horizontal) {
        DockDefaults.HorizontalLayoutSideMargin
    } else {
        DockDefaults.PortraitLayoutSideMargin
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(windowInsets),
        contentAlignment = Alignment.BottomCenter,
    ) {
        BottomNavigationContact(
            backdrop = LocalGlassBackdrop.current,
            modifier = Modifier
                .widthIn(max = 620.dp)
                .padding(horizontal = margin),
        ) {
            GlassNavigationBar(
                items = tabs,
                selectedKey = resolvedSelectedKey,
                onSelected = changeTab,
                onReselect = repeatTab,
                onExpand = expandTabs,
                compactProgress = compactProgress,
                compactSize = CompactBottomControlSize,
                modifier = Modifier
                    .weight(1f)
                    .selectableGroup(),
                style = style,
                equalHorizontalTabs = true,
            )
            if (onSearch != null) {
                Spacer(Modifier.width(8.dp))
                GlassFloatingSearchButton(
                    compactProgress = compactProgress,
                    onClick = openSearch,
                    contentDescription = searchContentDescription,
                    modifier = Modifier
                        .size(style.surfaceHeight)
                        .clearAndSetSemantics {
                            role = Role.Button
                            contentDescription = searchContentDescription
                            onClick { openSearch(); true }
                        },
                )
            }
        }
    }
}
