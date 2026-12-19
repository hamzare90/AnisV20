package com.example.ui.screens

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.ui.components.AnisCard
import com.example.ui.components.MihrabGhostButton
import com.example.ui.components.MihrabPrimaryButton
import com.example.ui.theme.MihrabArch
import com.example.ui.theme.MihrabOctagon
import com.example.ui.theme.MihrabSpace
import com.example.ui.theme.MihrabType
import com.example.ui.theme.mihrabBg
import com.example.ui.theme.mihrabGold
import com.example.ui.theme.mihrabGoldHairline
import com.example.ui.theme.mihrabHairline
import com.example.ui.theme.mihrabSurface
import com.example.ui.theme.mihrabTextPrimary
import com.example.ui.theme.mihrabTextSecondary
import com.example.ui.theme.mihrabTextTertiary

/**
 * First-run screen. Each permission is asked for here, with the reason written next to it, so the app
 * never opens a system dialog without saying why.
 */
@Composable
fun WelcomeScreen(
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var notificationsAllowed by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var locationAllowed by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var exactAlarmsAllowed by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < 31 ||
                context.getSystemService(AlarmManager::class.java)?.canScheduleExactAlarms() == true
        )
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { notificationsAllowed = it }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { locationAllowed = it }

    val exactAlarmLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        exactAlarmsAllowed =
            Build.VERSION.SDK_INT < 31 ||
            context.getSystemService(AlarmManager::class.java)?.canScheduleExactAlarms() == true
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(mihrabBg())
            .verticalScroll(rememberScrollState())
            .padding(horizontal = MihrabSpace.screen, vertical = MihrabSpace.xxl),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MihrabArch)
                .background(mihrabSurface())
                .border(1.dp, mihrabGoldHairline(), MihrabArch)
                .padding(start = 32.dp, end = 32.dp, top = 54.dp, bottom = MihrabSpace.xl),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.Center) {
                MihrabOctagon(
                    modifier = Modifier.size(96.dp),
                    color = mihrabGold().copy(alpha = 0.20f)
                )
                Text(text = stringResource(R.string.welcome_title), style = MihrabType.display, color = mihrabGold())
            }
            Spacer(modifier = Modifier.height(MihrabSpace.m))
            Text(
                text = stringResource(R.string.welcome_subtitle),
                style = MihrabType.title,
                color = mihrabTextPrimary(),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(MihrabSpace.xs))
            Text(
                text = stringResource(R.string.welcome_intro),
                style = MihrabType.bodySm,
                color = mihrabTextSecondary(),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(MihrabSpace.l))

        PermissionCard(
            icon = Icons.Rounded.Notifications,
            title = stringResource(R.string.welcome_notif_title),
            reason = stringResource(R.string.welcome_notif_reason),
            granted = notificationsAllowed,
            grantedLabel = stringResource(R.string.welcome_granted),
            actionLabel = stringResource(R.string.welcome_allow_notif),
            tag = "welcome_notifications",
            onRequest = {
                if (Build.VERSION.SDK_INT >= 33) {
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    notificationsAllowed = true
                }
            }
        )

        Spacer(modifier = Modifier.height(MihrabSpace.cardGap))

        PermissionCard(
            icon = Icons.Rounded.LocationOn,
            title = stringResource(R.string.welcome_location_title),
            reason = stringResource(R.string.welcome_location_reason),
            granted = locationAllowed,
            grantedLabel = stringResource(R.string.welcome_granted),
            actionLabel = stringResource(R.string.welcome_allow_location),
            tag = "welcome_location",
            onRequest = { locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) }
        )

        Spacer(modifier = Modifier.height(MihrabSpace.cardGap))

        PermissionCard(
            icon = Icons.Rounded.Alarm,
            title = stringResource(R.string.welcome_alarm_title),
            reason = stringResource(R.string.welcome_alarm_reason),
            granted = exactAlarmsAllowed,
            grantedLabel = stringResource(R.string.welcome_granted),
            actionLabel = stringResource(R.string.welcome_allow_alarm),
            tag = "welcome_exact_alarm",
            onRequest = {
                if (Build.VERSION.SDK_INT >= 31) {
                    runCatching {
                        exactAlarmLauncher.launch(
                            android.content.Intent(
                                android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                android.net.Uri.parse("package:${context.packageName}")
                            )
                        )
                    }
                } else {
                    exactAlarmsAllowed = true
                }
            }
        )

        Spacer(modifier = Modifier.height(MihrabSpace.xl))

        MihrabPrimaryButton(
            text = stringResource(R.string.welcome_continue),
            onClick = onDone,
            modifier = Modifier.fillMaxWidth(),
            tag = "welcome_continue"
        )
        Spacer(modifier = Modifier.height(MihrabSpace.s))
        Text(
            text = stringResource(R.string.welcome_footnote),
            style = MihrabType.caption,
            color = mihrabTextTertiary(),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PermissionCard(
    icon: ImageVector,
    title: String,
    reason: String,
    granted: Boolean,
    grantedLabel: String,
    actionLabel: String,
    tag: String,
    onRequest: () -> Unit
) {
    AnisCard(modifier = Modifier.testTag(tag)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = mihrabGold(),
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(MihrabSpace.m))
            Text(text = title, style = MihrabType.title, color = mihrabTextPrimary())
            Spacer(modifier = Modifier.weight(1f))
            if (granted) {
                Text(text = grantedLabel, style = MihrabType.label, color = mihrabGold())
            }
        }
        Spacer(modifier = Modifier.height(MihrabSpace.xs))
        Text(text = reason, style = MihrabType.bodySm, color = mihrabTextSecondary())
        if (!granted) {
            Spacer(modifier = Modifier.height(MihrabSpace.s))
            MihrabGhostButton(
                text = actionLabel,
                onClick = onRequest,
                modifier = Modifier.testTag("${tag}_action")
            )
        }
    }
}
