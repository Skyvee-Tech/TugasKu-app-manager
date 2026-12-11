package com.tugasku.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tugasku.app.ui.components.BatikPattern
import com.tugasku.app.ui.components.GoldButton
import com.tugasku.app.ui.components.TugasKuIcons
import com.tugasku.app.ui.theme.LocalTugasKuColors
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val icon: ImageVector,
    val title: String,
    val body: String,
)

private val pages = listOf(
    OnboardingPage(
        icon = TugasKuIcons.TaskAlt,
        title = "Semua tugas di satu tempat",
        body = "Catat tugas, mata kuliah, dan deadline. Data tersimpan di HP-mu dan tetap bisa dipakai tanpa internet.",
    ),
    OnboardingPage(
        icon = TugasKuIcons.CalendarMonth,
        title = "Jadwal dan status kuliah",
        body = "Atur jadwal mingguan dan tandai status Masuk, Online, Sakit, Kosong, atau Libur setiap hari.",
    ),
    OnboardingPage(
        icon = Icons.Filled.Notifications,
        title = "Pengingat tepat waktu",
        body = "Dapatkan notifikasi H-1 dan 2 jam sebelum deadline, plus pengingat sebelum kelas dimulai.",
    ),
)

@Composable
fun OnboardingScreen(onSkip: () -> Unit, onFinish: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val isLast = pagerState.currentPage == pages.lastIndex
    val extras = LocalTugasKuColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        Surface(
            color = extras.heroGreenEnd,
            contentColor = Color.White,
            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box {
                BatikPattern(Modifier.matchParentSize(), color = extras.gold, alpha = 0.10f)
                Column(
                    Modifier
                        .statusBarsPadding()
                        .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 24.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = extras.heroGreen,
                            border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.4f)),
                            modifier = Modifier.size(36.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    TugasKuIcons.School,
                                    contentDescription = null,
                                    tint = extras.gold,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "TugasKu",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                        )
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = onSkip) {
                            Text("Lewati", color = extras.gold)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Selamat datang",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                    )
                    Text(
                        "Pengingat tugas dan jadwal kuliah yang ringan, offline, dan tanpa akun.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.78f),
                    )
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f),
        ) { index ->
            val page = pages[index]
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(80.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            page.icon,
                            contentDescription = null,
                            modifier = Modifier.size(38.dp),
                            tint = extras.gold,
                        )
                    }
                }
                Spacer(Modifier.height(22.dp))
                Text(
                    page.title,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    page.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            repeat(pages.size) { index ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (index == pagerState.currentPage) 9.dp else 7.dp)
                        .background(
                            color = if (index == pagerState.currentPage) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            shape = CircleShape,
                        ),
                )
            }
        }

        GoldButton(
            text = "Lanjut",
            onClick = {
                if (isLast) {
                    onFinish()
                } else {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                }
            },
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
        )
    }
}

@Composable
fun NotificationPermissionScreen(onEnable: () -> Unit, onLater: () -> Unit) {
    val extras = LocalTugasKuColors.current
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .background(colors.surface),
    ) {
        Surface(
            color = extras.heroGreenEnd,
            contentColor = Color.White,
            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box {
                BatikPattern(Modifier.matchParentSize(), color = extras.gold, alpha = 0.10f)
                Column(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = extras.heroGreen,
                        border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.4f)),
                        modifier = Modifier.size(64.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.Notifications,
                                contentDescription = null,
                                tint = extras.gold,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Jangan Sampai Terlewat",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Aktifkan notifikasi agar TugasKu bisa mengingatkan tenggat tugasmu tepat waktu.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.78f),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PermissionInfoCard(
                icon = Icons.Filled.Notifications,
                title = "Notifikasi Pengingat",
                body = "Kirim pengingat otomatis 2 jam & 1 hari sebelum batas waktu pengumpulan.",
            )
            PermissionInfoCard(
                icon = TugasKuIcons.Schedule,
                title = "Alarm Tepat Waktu",
                body = "Pastikan pengingat tetap muncul tepat waktu meski HP dalam mode hemat baterai.",
            )
            GoldButton(
                text = "Aktifkan Notifikasi",
                onClick = onEnable,
                icon = Icons.Filled.CheckCircle,
            )
            TextButton(
                onClick = onLater,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Nanti Saja", color = colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun PermissionInfoCard(icon: ImageVector, title: String, body: String) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.primaryContainer,
                contentColor = colors.primary,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
                }
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    body,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}
