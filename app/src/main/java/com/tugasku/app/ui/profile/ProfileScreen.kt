package com.tugasku.app.ui.profile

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tugasku.app.ui.AppViewModelProvider
import com.tugasku.app.ui.components.GoldButton
import com.tugasku.app.ui.components.TugasKuField
import com.tugasku.app.ui.components.TugasKuHeader
import com.tugasku.app.ui.components.TugasKuIcons
import com.tugasku.app.ui.components.bottomBarContentPadding
import com.tugasku.app.ui.settings.SettingsViewModel
import com.tugasku.app.ui.theme.LocalTugasKuColors

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme
    val bottomPadding = bottomBarContentPadding()

    var name by remember(state.profileName) { mutableStateOf(state.profileName) }
    var nim by remember(state.profileNim) { mutableStateOf(state.profileNim) }
    var prodi by remember(state.profileProdi) { mutableStateOf(state.profileProdi) }
    var savedNote by remember { mutableStateOf(false) }

    val initials = name.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "TK" }

    Column(Modifier.fillMaxSize()) {
        TugasKuHeader(
            title = "Profil & SIKADU",
            subtitle = "Profil lokal dan status integrasi portal akademik",
            onBack = onBack,
            showBrand = false,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = colors.surfaceContainerLowest,
                border = BorderStroke(1.dp, colors.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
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
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                name.ifBlank { "Profil lokal" },
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                "Data disimpan di perangkat ini",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                    TugasKuField(
                        label = "Nama",
                        value = name,
                        onValueChange = {
                            name = it.take(60)
                            savedNote = false
                        },
                        placeholder = "Nama lengkap",
                        singleLine = true,
                    )
                    TugasKuField(
                        label = "NIM",
                        value = nim,
                        onValueChange = {
                            nim = it.filter { char -> char.isDigit() }.take(20)
                            savedNote = false
                        },
                        placeholder = "Contoh: 2206081452",
                        singleLine = true,
                    )
                    TugasKuField(
                        label = "Program Studi",
                        value = prodi,
                        onValueChange = {
                            prodi = it.take(60)
                            savedNote = false
                        },
                        placeholder = "Contoh: Teknik Informatika",
                        singleLine = true,
                    )
                    GoldButton(
                        text = if (savedNote) "Tersimpan" else "Simpan Profil",
                        onClick = {
                            viewModel.saveProfile(name.trim(), nim.trim(), prodi.trim())
                            savedNote = true
                        },
                        icon = Icons.Filled.Check,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "SIKADU",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                )
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = colors.surfaceContainerLowest,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.tertiaryContainer,
                                contentColor = colors.onTertiaryContainer,
                                modifier = Modifier.size(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Filled.Person,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Belum terhubung",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    "Integrasi SIKADU belum tersedia",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = colors.surfaceContainerLow,
                                contentColor = colors.onSurfaceVariant,
                            ) {
                                Text(
                                    "Lokal",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                        HorizontalDivider(color = colors.outlineVariant)
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                Icons.Filled.Lock,
                                contentDescription = null,
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "TugasKu tidak meminta NIM atau kata sandi SIKADU. Sampai integrasi resmi tersedia, jadwal dan tugas tetap dicatat manual dan disimpan lokal.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Surface(
                shape = MaterialTheme.shapes.large,
                color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        TugasKuIcons.School,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Portal Akademik Mahasiswa",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            "Offline-first, tanpa akun, tanpa pengiriman data ke luar perangkat.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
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
}
