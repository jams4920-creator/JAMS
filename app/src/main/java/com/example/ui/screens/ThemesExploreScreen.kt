package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CuratedTheme
import com.example.model.CuratedThemes
import com.example.model.ThemeCategory
import com.example.model.ThemeSpec
import com.example.model.WallpaperSourceType
import com.example.ui.components.StyledIconBadge
import com.example.ui.components.ThemeWallpaperBackground
import com.example.ui.theme.displayFontFor

@Composable
fun ThemesExploreScreen(
    activeTheme: ThemeSpec,
    selectedCategory: ThemeCategory,
    favoriteIds: Set<String>,
    gridColumns: Int,
    onCategorySelected: (ThemeCategory) -> Unit,
    onThemeClick: (CuratedTheme) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCustomizeActive: () -> Unit,
    onApplyActive: () -> Unit,
    onOpenStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredThemes = remember(selectedCategory) {
        if (selectedCategory == ThemeCategory.ALL) {
            CuratedThemes.all
        } else {
            CuratedThemes.all.filter { selectedCategory in it.categories }
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(gridColumns),
        modifier = modifier
            .fillMaxSize()
            .testTag("themes_explore_grid"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Brand Header
        item(span = { GridItemSpan(maxLineSpan) }) {
            ExploreBrandHeader(activeTheme = activeTheme)
        }

        // Featured Active Theme Hero Card
        item(span = { GridItemSpan(maxLineSpan) }) {
            FeaturedThemeHero(
                spec = activeTheme,
                onCustomize = onCustomizeActive,
                onApply = onApplyActive
            )
        }

        // Section title & Category pills
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.explore_collection_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ThemeCategory.entries, key = { it.name }) { category ->
                        ThemeCategoryChip(
                            label = stringResource(category.labelRes),
                            selected = selectedCategory == category,
                            onClick = { onCategorySelected(category) },
                            modifier = Modifier.testTag("theme_chip_${category.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // Theme Pack Cards
        items(filteredThemes, key = { it.id }) { theme ->
            ThemePackCard(
                theme = theme,
                isActive = activeTheme.id == theme.id,
                isFavorite = theme.id in favoriteIds,
                onClick = { onThemeClick(theme) },
                onToggleFavorite = { onToggleFavorite(theme.id) }
            )
        }

        // Create your own theme banner
        item(span = { GridItemSpan(maxLineSpan) }) {
            CreateThemeBanner(onOpenStudio = onOpenStudio)
        }
    }
}

@Composable
private fun ExploreBrandHeader(activeTheme: ThemeSpec) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.explore_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = CircleShape,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
                Text(
                    text = stringResource(activeTheme.palette.nameRes),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FeaturedThemeHero(
    spec: ThemeSpec,
    onCustomize: () -> Unit,
    onApply: () -> Unit
) {
    val activeTitle = remember(spec.id, spec.customName) {
        spec.customName.ifBlank { null }
    } ?: CuratedThemes.byId(spec.id)?.let { stringResource(it.nameRes) }
        ?: stringResource(spec.artWallpaper.titleRes)

    val cardRadius = spec.cornerStyle.cardDp.dp

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(216.dp)
            .testTag("hero_theme_card"),
        shape = RoundedCornerShape(cardRadius),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        tonalElevation = 4.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ThemeWallpaperBackground(
                spec = spec,
                interactive = spec.wallpaperSource == WallpaperSourceType.LIVE_SCENE,
                useTiltSensor = false,
                isThumbnail = false,
                modifier = Modifier.fillMaxSize()
            )

            val overlayTint = if (spec.isDark) Color(0xFF070A10) else Color(0xFFFAF8F5)
            val heroInk = if (spec.isDark) Color(0xFFF6F8FC) else Color(0xFF171A1F)
            val heroSub = if (spec.isDark) Color(0xFFD0D8E8) else Color(0xFF454B55)

            // Horizontal readability gradient
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                overlayTint.copy(alpha = 0.10f),
                                overlayTint.copy(alpha = 0.68f),
                                overlayTint.copy(alpha = 0.94f)
                            )
                        )
                    )
            )

            // Top badges + live icon sample strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = overlayTint.copy(alpha = 0.72f),
                    shape = CircleShape,
                    border = BorderStroke(0.8.dp, heroInk.copy(alpha = 0.18f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(spec.palette.primary))
                        )
                        Text(
                            text = stringResource(R.string.explore_active_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = heroInk
                        )
                    }
                }

                // Mini icon style preview
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StyledIconBadge(Icons.Outlined.CameraAlt, spec, size = 28.dp)
                    StyledIconBadge(Icons.Outlined.MusicNote, spec, size = 28.dp)
                    StyledIconBadge(Icons.Outlined.WbSunny, spec, size = 28.dp)
                }
            }

            // Bottom title & CTAs
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = activeTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = heroInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${stringResource(spec.iconStyle.labelRes)} · ${stringResource(spec.fontStyle.labelRes)} · ${stringResource(if (spec.isDark) R.string.detail_spec_dark else R.string.detail_spec_light)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = heroSub,
                        maxLines = 1
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onCustomize,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("hero_customize_button"),
                        shape = RoundedCornerShape(spec.cornerStyle.buttonDp.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.explore_customize), style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = onApply,
                        modifier = Modifier
                            .weight(0.85f)
                            .heightIn(min = 48.dp)
                            .testTag("hero_apply_button"),
                        shape = RoundedCornerShape(spec.cornerStyle.buttonDp.dp),
                        border = BorderStroke(1.dp, heroInk.copy(alpha = 0.35f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = overlayTint.copy(alpha = 0.45f),
                            contentColor = heroInk
                        )
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.explore_apply), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeCategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
        animationSpec = spring(),
        label = "cat_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = spring(),
        label = "cat_fg"
    )

    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = bg,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = label, style = MaterialTheme.typography.labelLarge, color = fg, maxLines = 1)
        }
    }
}

@Composable
private fun ThemePackCard(
    theme: CuratedTheme,
    isActive: Boolean,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val spec = theme.spec
    val borderColor = if (isActive) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.72f)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("theme_card_${theme.id}"),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(if (isActive) 2.dp else 1.dp, borderColor),
        tonalElevation = 2.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ThemeWallpaperBackground(
                spec = spec,
                interactive = false,
                useTiltSensor = false,
                isThumbnail = true,
                modifier = Modifier.fillMaxSize()
            )

            val ink = if (spec.isDark) Color.White else Color(0xFF191C21)
            val scrim = if (spec.isDark) Color(0xFF07090F) else Color(0xFFFBF9F5)

            // Subtle clock stamp preview on top left
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = "09:41",
                    fontSize = MaterialTheme.typography.titleLarge.fontSize,
                    color = ink.copy(alpha = 0.92f),
                    fontFamily = displayFontFor(spec.fontStyle)
                )
                if (spec.wallpaperSource == WallpaperSourceType.LIVE_SCENE) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.45f),
                        shape = CircleShape,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color(spec.palette.primary),
                                modifier = Modifier.size(10.dp)
                            )
                            Text(
                                text = "VIVO",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Favorite button (48dp touch target!)
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .testTag("theme_fav_${theme.id}")
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(scrim.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(
                            if (isFavorite) R.string.action_favorite_remove else R.string.action_favorite_add
                        ),
                        tint = if (isFavorite) Color(0xFFFF5E7E) else ink,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            // Bottom glass metadata strip
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                scrim.copy(alpha = 0.80f),
                                scrim.copy(alpha = 0.96f)
                            )
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Palette dots + active check
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(spec.palette.primary, spec.palette.secondary, spec.palette.accent).forEach { c ->
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color(c))
                                )
                            }
                        }
                        if (isActive) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = stringResource(R.string.explore_active_badge),
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = stringResource(theme.nameRes),
                        style = MaterialTheme.typography.titleMedium,
                        color = ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${stringResource(spec.iconStyle.labelRes)} · ${stringResource(if (spec.isDark) R.string.detail_spec_dark else R.string.detail_spec_light)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ink.copy(alpha = 0.72f),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun CreateThemeBanner(onOpenStudio: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onOpenStudio)
            .testTag("create_theme_banner"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.explore_create_banner_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = stringResource(R.string.explore_create_banner_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
                )
            }
        }
    }
}
