package com.example.ui.components

import com.example.R

import android.provider.Settings
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MihrabColor
import com.example.ui.theme.MihrabMotion
import com.example.ui.theme.MihrabOctagon
import com.example.ui.theme.MihrabRadius
import com.example.ui.theme.MihrabSpace
import com.example.ui.theme.MihrabType
import com.example.ui.theme.mihrabEmerald
import com.example.ui.theme.mihrabGold
import com.example.ui.theme.mihrabHairline
import com.example.ui.theme.mihrabIsDark
import com.example.ui.theme.mihrabTextPrimary
import com.example.ui.theme.mihrabTextSecondary
import com.example.ui.theme.mihrabTextTertiary

/** True when the device asks apps to reduce motion (animator scale set to zero). */
@Composable
fun mihrabReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val resolver = context.contentResolver
        val animator = Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        val transition = Settings.Global.getFloat(resolver, Settings.Global.TRANSITION_ANIMATION_SCALE, 1f)
        animator == 0f || transition == 0f
    }
}

/** Press feedback that fades out under reduced motion, on a 48dp touch target. */
@Composable
fun Modifier.mihrabPressable(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier {
    val reduce = mihrabReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !reduce) 0.97f else 1f,
        animationSpec = tween(if (reduce) 0 else MihrabMotion.pressMs),
        label = "mihrabPress"
    )
    return this
        .scale(scale)
        .minimumInteractiveComponentSize()
        .clickable(
            interactionSource = interaction,
            indication = null,
            enabled = enabled,
            role = Role.Button,
            onClick = onClick
        )
}

/** Quiet placeholder block used while a list or card loads. */
@Composable
fun MihrabSkeleton(
    modifier: Modifier = Modifier,
    height: Dp = 16.dp
) {
    val reduce = mihrabReduceMotion()
    val alpha = if (reduce) {
        0.45f
    } else {
        val transition = rememberInfiniteTransition(label = "mihrabSkeleton")
        val pulse by transition.animateFloat(
            initialValue = 0.28f,
            targetValue = 0.62f,
            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
            label = "mihrabSkeletonAlpha"
        )
        pulse
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(MihrabRadius.inner))
            .background(mihrabTextTertiary().copy(alpha = alpha * 0.30f))
    )
}

/** Stack of skeleton rows, the standard loading state for a section. */
@Composable
fun MihrabLoadingState(
    modifier: Modifier = Modifier,
    rows: Int = 3
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = MihrabSpace.screen, vertical = MihrabSpace.l),
        verticalArrangement = Arrangement.spacedBy(MihrabSpace.cardGap)
    ) {
        repeat(rows) { index ->
            MihrabSkeleton(height = if (index == 0) 92.dp else 64.dp)
        }
    }
}

/** Arabic error state with an optional retry action. */
@Composable
fun MihrabErrorState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    retryLabel: String? = null,
    onRetry: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(MihrabSpace.xxl),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MihrabOctagon(
            modifier = Modifier.size(64.dp),
            color = mihrabGold().copy(alpha = 0.55f)
        )
        Spacer(modifier = Modifier.height(MihrabSpace.l))
        Text(
            text = title,
            style = MihrabType.section,
            color = mihrabTextPrimary(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(MihrabSpace.s))
        Text(
            text = message,
            style = MihrabType.bodySm,
            color = mihrabTextSecondary(),
            textAlign = TextAlign.Center
        )
        if (onRetry != null) {
            Spacer(modifier = Modifier.height(MihrabSpace.l))
            MihrabPrimaryButton(text = retryLabel ?: stringResource(R.string.action_retry), onClick = onRetry)
        }
    }
}

/** The single emerald action on a screen. */
@Composable
fun MihrabPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tag: String? = null
) {
    val tagged = if (tag != null) modifier.testTag(tag) else modifier
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = tagged.heightIn(min = 48.dp),
        shape = RoundedCornerShape(MihrabRadius.pill),
        colors = ButtonDefaults.buttonColors(
            containerColor = mihrabEmerald(),
            contentColor = if (mihrabIsDark()) MihrabColor.bgDark else Color.White,
            disabledContainerColor = mihrabHairline(),
            disabledContentColor = mihrabTextTertiary()
        )
    ) {
        Text(text = text, style = MihrabType.label)
    }
}

/** Secondary action: hairline pill, no fill. */
@Composable
fun MihrabGhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(MihrabRadius.pill)
    Box(
        modifier = modifier
            .clip(shape)
            .border(1.dp, mihrabHairline(), shape)
            .mihrabPressable(onClick = onClick)
            .padding(horizontal = MihrabSpace.l, vertical = MihrabSpace.m),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, style = MihrabType.label, color = mihrabTextPrimary())
    }
}
