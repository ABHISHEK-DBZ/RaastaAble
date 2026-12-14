package com.raastaable.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Help
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dangerous
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.raastaable.core.designsystem.theme.RaastaColors
import com.raastaable.core.designsystem.theme.RaastaSpacing
import com.raastaable.core.domain.model.AccessibilityState

data class StatusVisual(
    val label: String,
    val icon: ImageVector,
    val fg: Color,
    val bg: Color
)

@Composable
fun accessibilityStatusVisual(state: AccessibilityState): StatusVisual {
    val dark = isSystemInDarkTheme()
    return when (state) {
        AccessibilityState.VERIFIED_ACCESSIBLE -> StatusVisual(
            label = "Verified Accessible",
            icon = Icons.Rounded.CheckCircle,
            fg = if (dark) RaastaColors.AccessibleDark else RaastaColors.AccessibleLight,
            bg = if (dark) RaastaColors.AccessibleBgDark else RaastaColors.AccessibleBgLight
        )
        AccessibilityState.REPORTED_BARRIER -> StatusVisual(
            label = "Reported Barrier",
            icon = Icons.Rounded.Dangerous,
            fg = if (dark) RaastaColors.BarrierDark else RaastaColors.BarrierLight,
            bg = if (dark) RaastaColors.BarrierBgDark else RaastaColors.BarrierBgLight
        )
        AccessibilityState.TEMPORARILY_BLOCKED -> StatusVisual(
            label = "Temporarily Blocked",
            icon = Icons.Rounded.Warning,
            fg = if (dark) RaastaColors.CautionDark else RaastaColors.CautionLight,
            bg = if (dark) RaastaColors.CautionBgDark else RaastaColors.CautionBgLight
        )
        AccessibilityState.UNKNOWN -> StatusVisual(
            label = "Unknown / Unverified",
            icon = Icons.AutoMirrored.Rounded.Help,
            fg = if (dark) RaastaColors.UnknownDark else RaastaColors.UnknownLight,
            bg = if (dark) RaastaColors.UnknownBgDark else RaastaColors.UnknownBgLight
        )
        AccessibilityState.NEEDS_REVERIFICATION -> StatusVisual(
            label = "Needs Re-verification",
            icon = Icons.Rounded.Refresh,
            fg = if (dark) RaastaColors.ReverifyDark else RaastaColors.ReverifyLight,
            bg = if (dark) RaastaColors.ReverifyBgDark else RaastaColors.ReverifyBgLight
        )
    }
}

@Composable
fun AccessibilityStatusBadge(
    state: AccessibilityState,
    modifier: Modifier = Modifier
) {
    val visual = accessibilityStatusVisual(state)
    Surface(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "Accessibility status: ${visual.label}"
        },
        color = visual.bg,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, visual.fg.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = visual.icon,
                contentDescription = null,
                tint = visual.fg,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = visual.label,
                style = MaterialTheme.typography.labelMedium,
                color = visual.fg,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun RaastaCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (pressed && onClick != null) 0.98f else 1f, label = "cardScale")

    if (onClick != null) {
        Card(
            onClick = onClick,
            interactionSource = interactionSource,
            modifier = modifier.scale(scale),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = containerColor),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(RaastaSpacing.md), content = content)
        }
    } else {
        Card(
            modifier = modifier,
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = containerColor),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(RaastaSpacing.md), content = content)
        }
    }
}

@Composable
fun RaastaPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun RaastaSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun RaastaStatusBanner(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    background: Color,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = background,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = tint,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (actionLabel != null && onAction != null) {
                OutlinedButton(
                    onClick = onAction,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}
