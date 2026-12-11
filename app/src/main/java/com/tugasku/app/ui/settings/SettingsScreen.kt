package com.tugasku.app.ui.settings

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tugasku.app.BuildConfig
import com.tugasku.app.ui.AppViewModelProvider
import com.tugasku.app.ui.components.MoreRow
import com.tugasku.app.ui.components.SettingCard
import com.tugasku.app.ui.components.SettingRow
import com.tugasku.app.ui.components.TugasKuHeader
import com.tugasku.app.ui.components.TugasKuIcons
import com.tugasku.app.ui.components.TugasKuSwitch
import com.tugasku.app.ui.components.bottomBarContentPadding
import com.tugasku.app.ui.theme.LocalTugasKuColors
import com.tugasku.app.data.NAV_STYLE_GLASS
import com.tugasku.app.data.NAV_STYLE_LITE

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onOpenProfile: () -> Unit,
    onOpenHistory: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val extras = LocalTugasKuColors.current
    val bottomPadding = bottomBarContentPadding()
    var notificationsEnabled by remember { mutableStateOf(notificationsEnabled(context)) }
    var exactAlarmAllowed by remember { mutableStateOf(canScheduleExactAlarms(context)) }
    var batteryUnrestricted by remember { mutableStateOf(isBatteryUnrestricted(context)) }
    var showFeedback by remember { mutableStateOf(false) }
    var showUpdate by remember { mutableStateOf(false) }
    var showClassReminderDialog by remember { mutableStateOf(false) }
    var showDefaultReminderDialog by remember { mutableStateOf(false) }
    var showWeekStartDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    LifecycleResumeEffect(Unit) {
        notificationsEnabled = notificationsEnabled(context)
        exactAlarmAllowed = canScheduleExactAlarms(context)
        batteryUnrestricted = isBatteryUnrestricted(context)
        onPauseOrDispose { }
    }

    Column(Modifier.fillMaxSize()) {        TugasKuHeader(
            title = "Pengaturan",
            subtitle = "Kelola pengingat tenggat, tampilan, dan bantuan",
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            ProfileCard(state, onClick = onOpenProfile)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("Pengingat & Notifikasi")
                SettingCard {
                    SettingRow(
                        icon = Icons.Filled.Notifications,
                        title = "Pengingat Tenggat Tugas",
                        subtitle = "Ingatkan H-1 dan 2 jam sebelum batas waktu",
                        trailing = {
                            TugasKuSwitch(
                                checked = state.taskReminders,
                                onCheckedChange = viewModel::setTaskReminders,
                            )
                        },
                    )
                    SettingRow(
                        icon = Icons.Filled.Star,
                        title = "Ringkasan Harian Pagi",
                        subtitle = "Kirim daftar tugas setiap pukul 07:00",
                        trailing = {
                            TugasKuSwitch(
                                checked = state.dailySummary,
                                onCheckedChange = viewModel::setDailySummary,
                            )
                        },
                    )
                    SettingRow(
                        icon = TugasKuIcons.CalendarMonth,
                        title = "Pengingat Jadwal Kuliah",
                        subtitle = "Ingatkan sebelum kelas dimulai",
                        trailing = {
                            TugasKuSwitch(
                                checked = state.classReminders,
                                onCheckedChange = viewModel::setClassReminders,
                            )
                        },
                    )
                    MoreRow(
                        title = "Waktu Pengingat Kuliah",
                        trailingText = reminderMinutesLabel(state.classRemindMinutes),
                        onClick = { showClassReminderDialog = true },
                        icon = TugasKuIcons.Schedule,
                    )
                    SettingRow(
                        icon = Icons.Filled.Warning,
                        title = "Matikan pengingat jika tidak masuk",
                        subtitle = "Berlaku untuk status Sakit, Kosong, dan Libur",
                        showDivider = true,
                        trailing = {
                            TugasKuSwitch(
                                checked = state.muteOnAbsent,
                                onCheckedChange = viewModel::setMuteOnAbsent,
                            )
                        },
                    )
                    SettingRow(
                        icon = Icons.Filled.Notifications,
                        title = "Izin notifikasi",
                        subtitle = if (notificationsEnabled) "Aktif" else "Belum diizinkan",
                        onClick = { openNotificationSettings(context) },
                        trailing = { StatusDot(notificationsEnabled) },
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        SettingRow(
                            icon = Icons.Filled.Lock,
                            title = "Alarm presisi",
                            subtitle = if (exactAlarmAllowed) {
                                "Aktif"
                            } else {
                                "Belum diizinkan, pengingat bisa sedikit telat"
                            },
                            onClick = { openExactAlarmSettings(context) },
                            trailing = { StatusDot(exactAlarmAllowed) },
                        )
                    }
                    SettingRow(
                        icon = Icons.Filled.Info,
                        title = "Optimasi baterai",
                        subtitle = if (batteryUnrestricted) {
                            "Tanpa batas"
                        } else {
                            "Mungkin membatasi pengingat"
                        },
                        onClick = { openBatterySettings(context) },
                        showDivider = false,
                        trailing = { StatusDot(batteryUnrestricted) },
                    )
                }
                Text(
                    "Di Xiaomi, Oppo, Vivo, atau Realme: buka pengaturan aplikasi, pilih Baterai, lalu Tanpa batas. Aktifkan autostart bila ada.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("Tampilan & Preferensi")
                SettingCard {
                    ThemeSetting(
                        theme = state.theme,
                        onChange = viewModel::setTheme,
                    )
                    HorizontalDivider(color = colors.outlineVariant)
                    NavStyleSetting(
                        navStyle = state.navStyle,
                        onChange = viewModel::setNavStyle,
                    )
                    HorizontalDivider(color = colors.outlineVariant)
                    MoreRow(
                        title = "Waktu Pengingat Default",
                        trailingText = defaultReminderLabel(state.dayBefore, state.twoHours),
                        onClick = { showDefaultReminderDialog = true },
                        icon = TugasKuIcons.Schedule,
                    )
                    MoreRow(
                        title = "Hari Awal Minggu",
                        trailingText = if (state.weekStart == 1) "Senin" else "Minggu",
                        onClick = { showWeekStartDialog = true },
                        icon = TugasKuIcons.CalendarMonth,
                    )
                    SettingRow(
                        icon = TugasKuIcons.Download,
                        title = "Periksa Pembaruan",
                        subtitle = "Versi ${BuildConfig.VERSION_NAME} • Sudah versi terbaru",
                        onClick = { showUpdate = true },
                        trailing = {
                            Surface(
                                onClick = { showUpdate = true },
                                shape = CircleShape,
                                color = colors.primaryContainer,
                                contentColor = colors.onPrimaryContainer,
                            ) {
                                Text(
                                    "Cek Update",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        },
                    )
                    MoreRow(
                        title = "Tentang TugasKu",
                        trailingText = "Versi ${BuildConfig.VERSION_NAME}",
                        onClick = { showAboutDialog = true },
                        showDivider = false,
                        icon = Icons.Filled.Info,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("Bantuan")
                SettingCard {
                    SettingRow(
                        icon = Icons.Filled.Email,
                        title = "Kirim Feedback",
                        subtitle = "Saran, bug, atau ide fitur? Chat langsung ke developer",
                        onClick = { showFeedback = true },
                    )
                    SettingRow(
                        icon = TugasKuIcons.History,
                        title = "Riwayat & Progres",
                        subtitle = "Lihat tugas selesai dan progres per mata kuliah",
                        onClick = onOpenHistory,
                        showDivider = false,
                        trailing = {
                            Text(
                                "Buka",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primary,
                            )
                        },
                    )
                }
            }

            Text(
                "Made By Skyvee Tech",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (showFeedback) {
        FeedbackSheet(onDismiss = { showFeedback = false })
    }
    if (showUpdate) {
        UpdateSheet(onDismiss = { showUpdate = false })
    }
    if (showClassReminderDialog) {
        ChoiceDialog(
            title = "Waktu Pengingat Kuliah",
            options = listOf(15 to "15 menit", 30 to "30 menit", 60 to "1 jam"),
            selected = state.classRemindMinutes,
            onSelect = {
                viewModel.setClassRemindMinutes(it)
                showClassReminderDialog = false
            },
            onDismiss = { showClassReminderDialog = false },
        )
    }
    if (showWeekStartDialog) {
        ChoiceDialog(
            title = "Hari Awal Minggu",
            options = listOf(1 to "Senin", 7 to "Minggu"),
            selected = state.weekStart,
            onSelect = {
                viewModel.setWeekStart(it)
                showWeekStartDialog = false
            },
            onDismiss = { showWeekStartDialog = false },
        )
    }
    if (showDefaultReminderDialog) {
        AlertDialog(
            onDismissRequest = { showDefaultReminderDialog = false },
            title = { Text("Waktu Pengingat Default") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Berlaku untuk tugas baru. Kamu tetap bisa mengubahnya per tugas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("H-1 (sehari sebelum)", modifier = Modifier.weight(1f))
                        TugasKuSwitch(
                            checked = state.dayBefore,
                            onCheckedChange = viewModel::setDayBefore,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("2 jam sebelum", modifier = Modifier.weight(1f))
                        TugasKuSwitch(
                            checked = state.twoHours,
                            onCheckedChange = viewModel::setTwoHours,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDefaultReminderDialog = false }) { Text("Tutup") }
            },
        )
    }
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("Tentang TugasKu") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("TugasKu versi ${BuildConfig.VERSION_NAME}", fontWeight = FontWeight.SemiBold)
                    Text(
                        "Pengingat tugas dan jadwal kuliah. Semua data disimpan lokal di perangkat ini. Tidak butuh akun atau internet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Text(
                        "Made By Skyvee Tech",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primary,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text("Tutup") }
            },
        )
    }
}

@Composable
private fun ProfileCard(state: SettingsUiState, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val initials = state.profileName
        .trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "TK" }
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = colors.primary,
                modifier = Modifier.size(56.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        initials,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onPrimary,
                    )
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    state.profileName.ifBlank { "Profil lokal" },
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                )
                Text(
                    buildString {
                        if (state.profileNim.isNotBlank()) append("NIM ${state.profileNim}")
                        if (state.profileProdi.isNotBlank()) {
                            if (isNotEmpty()) append(" • ")
                            append(state.profileProdi)
                        }
                    }.ifBlank { "Lengkapi nama, NIM, dan prodi (opsional)" },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = CircleShape,
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Filled.Person,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Lokal • Belum terhubung SIKADU",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeSetting(theme: String, onChange: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.primaryContainer,
                contentColor = colors.primary,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        TugasKuIcons.DarkMode,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    "Tema",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                )
                Text(
                    "Gelap memakai AMOLED hitam pekat",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surfaceContainerLow, CircleShape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf(
                "system" to "Sistem",
                "light" to "Terang",
                "dark" to "Gelap",
            ).forEach { (value, label) ->
                val selected = theme == value
                Surface(
                    onClick = { onChange(value) },
                    shape = CircleShape,
                    color = if (selected) colors.primary else Color.Transparent,
                    contentColor = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize(),
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavStyleSetting(navStyle: String, onChange: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.primaryContainer,
                contentColor = colors.primary,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        TugasKuIcons.TaskAlt,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    "Gaya Navigasi Bawah",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                )
                Text(
                    "Pilih Lite kalau HP terasa lambat",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surfaceContainerLow, CircleShape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            NavStyleOption(
                label = "Liquid Glass",
                selected = navStyle == NAV_STYLE_GLASS,
                onClick = { onChange(NAV_STYLE_GLASS) },
                modifier = Modifier.weight(1f),
            )
            NavStyleOption(
                label = "Lite",
                selected = navStyle == NAV_STYLE_LITE,
                onClick = { onChange(NAV_STYLE_LITE) },
                modifier = Modifier.weight(1f),
                badge = "Ringan",
            )
        }
        NavStylePreview(navStyle)
        Text(
            "Lite menonaktifkan efek blur supaya aplikasi lebih lancar di HP spek rendah.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun NavStyleOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalTugasKuColors.current
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) colors.primary else Color.Transparent,
        contentColor = if (selected) colors.onPrimary else colors.onSurfaceVariant,
        modifier = modifier.minimumInteractiveComponentSize(),
    ) {
        Row(
            modifier = Modifier.padding(vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            if (badge != null) {
                Spacer(Modifier.width(4.dp))
                Surface(
                    shape = CircleShape,
                    color = extras.gold,
                    contentColor = extras.onGold,
                ) {
                    Text(
                        badge,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun NavStylePreview(navStyle: String) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalTugasKuColors.current
    val glass = navStyle == NAV_STYLE_GLASS
    val dark = colors.surface.luminance() < 0.5f
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (glass) {
            extras.navPill.copy(alpha = 0.95f)
        } else {
            extras.navPill
        },
        border = BorderStroke(
            1.dp,
            if (glass) colors.primary.copy(alpha = 0.2f) else colors.outlineVariant,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .background(
                        if (glass) {
                            Color.White.copy(alpha = if (dark) 0.12f else 0.5f)
                        } else {
                            extras.navPill
                        },
                        CircleShape,
                    )
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf(
                    "Tugas" to TugasKuIcons.TaskAlt,
                    "Jadwal" to TugasKuIcons.CalendarMonth,
                    "Kuliah" to TugasKuIcons.MenuBook,
                    "Atur" to Icons.Filled.Star,
                ).forEachIndexed { index, (label, icon) ->
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(30.dp)
                            .background(
                                if (index == 0) extras.navActive else Color.Transparent,
                                CircleShape,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = if (index == 0) {
                                if (dark) extras.gold else colors.primary
                            } else {
                                colors.primary
                            },
                            modifier = Modifier.size(11.dp),
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            label,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 8.sp,
                            color = colors.primary,
                            maxLines = 1,
                        )
                    }
                }
            }
            Surface(
                shape = CircleShape,
                color = if (glass) extras.navPill else extras.gold,
                border = if (glass) BorderStroke(1.dp, colors.primary.copy(alpha = 0.2f)) else null,
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        "+",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (glass) {
                            if (dark) extras.gold else colors.primary
                        } else {
                            extras.onGold
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusDot(ok: Boolean) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalTugasKuColors.current
    Box(
        Modifier
            .size(9.dp)
            .background(if (ok) extras.success else colors.error, CircleShape),
    )
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun ChoiceDialog(
    title: String,
    options: List<Pair<Int, String>>,
    selected: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                options.forEach { (value, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(value) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(label, modifier = Modifier.weight(1f))
                        if (value == selected) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UpdateSheet(onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalTugasKuColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceContainerLowest,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.primary,
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            TugasKuIcons.Download,
                            contentDescription = null,
                            tint = colors.onPrimary,
                        )
                    }
                }
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Pembaruan Aplikasi", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = extras.gold,
                            contentColor = extras.onGold,
                        ) {
                            Text(
                                "v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        "Versi terpasang di perangkat ini",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            Surface(
                shape = MaterialTheme.shapes.large,
                color = colors.surfaceContainerLow,
                border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        "Apa yang baru di versi ${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    listOf(
                        "Tampilan baru mengikuti design system TugasKu.",
                        "Jadwal kuliah, status harian, dan pengingat kelas.",
                        "Sub-tugas, riwayat progres, profil lokal, dan feedback.",
                    ).forEach { note ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(15.dp),
                            )
                            Text(
                                note,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurface,
                            )
                        }
                    }
                    Text(
                        "Kamu memakai versi terbaru yang tersedia.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Text(
                        "Pemeriksaan pembaruan otomatis belum tersedia karena aplikasi belum terhubung ke server pembaruan. Setelah dirilis di Play Store, pembaruan bisa dicek dari sana.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Text(
                        "Build ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Tutup")
            }
        }
    }
}

private fun reminderMinutesLabel(minutes: Int): String = when (minutes) {
    15 -> "15 menit"
    60 -> "1 jam"
    else -> "$minutes menit"
}

private fun defaultReminderLabel(dayBefore: Boolean, twoHours: Boolean): String = when {
    twoHours -> "2 jam lagi"
    dayBefore -> "H-1"
    else -> "Tidak ada"
}

private fun notificationsEnabled(context: Context): Boolean =
    NotificationManagerCompat.from(context).areNotificationsEnabled()

private fun canScheduleExactAlarms(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
        context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

private fun isBatteryUnrestricted(context: Context): Boolean =
    context.getSystemService(PowerManager::class.java)
        .isIgnoringBatteryOptimizations(context.packageName)

private fun openNotificationSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    launchSettings(context, intent)
}

@RequiresApi(Build.VERSION_CODES.S)
private fun openExactAlarmSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
        "package:${context.packageName}".toUri(),
    )
    launchSettings(context, intent)
}

private fun openBatterySettings(context: Context) {
    launchSettings(context, Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
}

private fun launchSettings(context: Context, intent: Intent) {
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        context.startActivity(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                "package:${context.packageName}".toUri(),
            ),
        )
    }
}
