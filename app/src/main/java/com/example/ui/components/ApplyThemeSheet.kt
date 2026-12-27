package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.WallpaperTarget
import com.example.model.WallpaperSourceType
import com.example.ui.ApplyTargetItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplyThemeSheet(
    item: ApplyTargetItem,
    isApplying: Boolean,
    onDismiss: () -> Unit,
    onApplyAppOnly: () -> Unit,
    onApplyTarget: (WallpaperTarget) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val isLive = when (item) {
        is ApplyTargetItem.Theme -> item.spec.wallpaperSource == WallpaperSourceType.LIVE_SCENE
        is ApplyTargetItem.LiveWall -> true
        is ApplyTargetItem.ArtWall -> false
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(
                        if (item is ApplyTargetItem.Theme) R.string.apply_sheet_title
                        else R.string.wallpapers_apply_title
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.apply_sheet_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isApplying) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else {
                if (item is ApplyTargetItem.Theme) {
                    ApplyOptionRow(
                        icon = Icons.Default.Palette,
                        title = stringResource(R.string.apply_option_app_only),
                        subtitle = stringResource(R.string.apply_option_app_only_desc),
                        highlighted = true,
                        onClick = onApplyAppOnly,
                        tag = "apply_option_app_only"
                    )
                }

                if (isLive) {
                    ApplyOptionRow(
                        icon = Icons.Default.AutoAwesome,
                        title = stringResource(R.string.apply_option_live),
                        subtitle = stringResource(R.string.apply_option_live_desc),
                        highlighted = item !is ApplyTargetItem.Theme,
                        onClick = { onApplyTarget(WallpaperTarget.BOTH) },
                        tag = "apply_option_live"
                    )
                } else {
                    ApplyOptionRow(
                        icon = Icons.Default.PhoneAndroid,
                        title = stringResource(R.string.apply_option_both),
                        subtitle = stringResource(R.string.apply_option_both_desc),
                        highlighted = item !is ApplyTargetItem.Theme,
                        onClick = { onApplyTarget(WallpaperTarget.BOTH) },
                        tag = "apply_option_both"
                    )
                    ApplyOptionRow(
                        icon = Icons.Default.Home,
                        title = stringResource(R.string.apply_option_home),
                        subtitle = stringResource(R.string.apply_option_home_desc),
                        highlighted = false,
                        onClick = { onApplyTarget(WallpaperTarget.HOME) },
                        tag = "apply_option_home"
                    )
                    ApplyOptionRow(
                        icon = Icons.Default.Lock,
                        title = stringResource(R.string.apply_option_lock),
                        subtitle = stringResource(R.string.apply_option_lock_desc),
                        highlighted = false,
                        onClick = { onApplyTarget(WallpaperTarget.LOCK) },
                        tag = "apply_option_lock"
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun ApplyOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(18.dp),
        color = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = BorderStroke(
            1.dp,
            if (highlighted) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (highlighted) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (highlighted) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (highlighted) {
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}
