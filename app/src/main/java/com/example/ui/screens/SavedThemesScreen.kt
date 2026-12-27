package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SavedThemeEntity
import com.example.model.CuratedTheme
import com.example.model.CuratedThemes
import com.example.model.ThemeSpec
import com.example.ui.components.ThemeWallpaperBackground

@Composable
fun SavedThemesScreen(
    activeTheme: ThemeSpec,
    savedThemes: List<SavedThemeEntity>,
    favoriteIds: Set<String>,
    onOpenStudio: () -> Unit,
    onOpenExplore: () -> Unit,
    onOpenThemeDetail: (CuratedTheme) -> Unit,
    onEditSpec: (ThemeSpec) -> Unit,
    onApplySpec: (ThemeSpec) -> Unit,
    onDeleteSaved: (Long) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val favoriteCurated = remember(favoriteIds) {
        CuratedThemes.all.filter { it.id in favoriteIds }
    }
    val totalCount = savedThemes.size + favoriteCurated.size

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("saved_themes_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.saved_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = stringResource(R.string.saved_count_format, totalCount),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Active Theme Banner
        item {
            Text(
                text = stringResource(R.string.saved_active_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            ActiveThemeRowCard(
                spec = activeTheme,
                onEdit = { onEditSpec(activeTheme) }
            )
        }

        // Empty State
        if (totalCount == 0) {
            item {
                EmptySavedCard(
                    onOpenStudio = onOpenStudio,
                    onOpenExplore = onOpenExplore
                )
            }
        }

        // Custom User Themes
        if (savedThemes.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.saved_custom_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(savedThemes, key = { "saved_${it.id}" }) { entity ->
                val spec = remember(entity) { entity.toThemeSpec() }
                SavedThemeItemCard(
                    title = entity.name,
                    spec = spec,
                    isFavoriteItem = false,
                    onCardClick = { onEditSpec(spec) },
                    onEdit = { onEditSpec(spec) },
                    onApply = { onApplySpec(spec) },
                    onRemove = { onDeleteSaved(entity.id) },
                    tagSuffix = "custom_${entity.id}"
                )
            }
        }

        // Favorite Curated Themes
        if (favoriteCurated.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.saved_favorites_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(favoriteCurated, key = { "fav_${it.id}" }) { theme ->
                SavedThemeItemCard(
                    title = stringResource(theme.nameRes),
                    spec = theme.spec,
                    isFavoriteItem = true,
                    onCardClick = { onOpenThemeDetail(theme) },
                    onEdit = { onEditSpec(theme.spec) },
                    onApply = { onApplySpec(theme.spec) },
                    onRemove = { onToggleFavorite(theme.id) },
                    tagSuffix = "fav_${theme.id}"
                )
            }
        }
    }
}

@Composable
private fun ActiveThemeRowCard(spec: ThemeSpec, onEdit: () -> Unit) {
    val name = spec.customName.ifBlank { null }
        ?: CuratedThemes.byId(spec.id)?.let { stringResource(it.nameRes) }
        ?: stringResource(spec.palette.nameRes)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                ThemeWallpaperBackground(
                    spec = spec,
                    isThumbnail = true,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${stringResource(spec.palette.nameRes)} · ${stringResource(spec.iconStyle.labelRes)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            OutlinedButton(
                onClick = onEdit,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("saved_active_edit_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_edit))
            }
        }
    }
}

@Composable
private fun SavedThemeItemCard(
    title: String,
    spec: ThemeSpec,
    isFavoriteItem: Boolean,
    onCardClick: () -> Unit,
    onEdit: () -> Unit,
    onApply: () -> Unit,
    onRemove: () -> Unit,
    tagSuffix: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onCardClick)
            .testTag("saved_card_$tagSuffix"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    ThemeWallpaperBackground(
                        spec = spec,
                        isThumbnail = true,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavoriteItem) Icons.Default.Favorite else Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = if (isFavoriteItem) Color(0xFFFF5E7E) else Color(spec.palette.primary),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "${stringResource(spec.iconStyle.labelRes)} · ${stringResource(spec.fontStyle.labelRes)} · ${stringResource(if (spec.isDark) R.string.detail_spec_dark else R.string.detail_spec_light)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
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
                }

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("saved_remove_$tagSuffix")
                ) {
                    Icon(
                        imageVector = if (isFavoriteItem) Icons.Filled.Favorite else Icons.Default.DeleteOutline,
                        contentDescription = stringResource(
                            if (isFavoriteItem) R.string.action_favorite_remove else R.string.action_delete
                        ),
                        tint = if (isFavoriteItem) Color(0xFFFF5E7E) else MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("saved_edit_$tagSuffix"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.action_edit))
                }
                Button(
                    onClick = onApply,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("saved_apply_$tagSuffix"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.action_apply))
                }
            }
        }
    }
}

@Composable
private fun EmptySavedCard(
    onOpenStudio: () -> Unit,
    onOpenExplore: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp)
                )
            }
            Text(
                text = stringResource(R.string.saved_empty_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.saved_empty_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(top = 6.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenExplore,
                    modifier = Modifier.heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(stringResource(R.string.saved_go_explore))
                }
                Button(
                    onClick = onOpenStudio,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("empty_open_studio_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.saved_go_studio))
                }
            }
        }
    }
}
