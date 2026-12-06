package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.BacaanCategory
import com.example.data.model.BacaanItem
import com.example.data.model.MajelisConfig
import com.example.data.model.UiState
import com.example.ui.components.AdminModeBanner
import com.example.ui.components.GoldOrnamentDivider
import com.example.ui.components.IslamicGeometricHeaderContainer
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.LocalMajelisColors

@Composable
fun HomeScreen(
    majelisConfigState: UiState<MajelisConfig>,
    allBacaanState: UiState<List<BacaanItem>>,
    isDarkMode: Boolean,
    isAdminActive: Boolean,
    onToggleTheme: () -> Unit,
    onOpenAdminLogin: () -> Unit,
    onLogoutAdmin: () -> Unit,
    onUpdateMajelisConfig: (String, String) -> Unit,
    onOpenCategory: (BacaanCategory) -> Unit
) {
    val ext = LocalMajelisColors.current
    val config = (majelisConfigState as? UiState.Success)?.data ?: MajelisConfig()
    val items = (allBacaanState as? UiState.Success)?.data.orEmpty()
    val maulidCount = items.count { it.category == BacaanCategory.MAULID.value }
    val surahCount = items.count { it.category == BacaanCategory.SURAH_DOA.value }

    var showEditMajelisDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Luxury Islamic Geometric Header
        IslamicGeometricHeaderContainer(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                // Top Action Row: Day/Night Switch + Admin Lock Icon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = ext.goldAccent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, ext.goldAccent.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = if (isDarkMode) "Mode Malam" else "Mode Siang",
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.goldAccent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Day / Night Switch Button
                        Surface(
                            shape = CircleShape,
                            color = ext.headerText.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, ext.goldAccent.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable(onClick = onToggleTheme)
                                .testTag("mode_toggle_button")
                        ) {
                            Box(
                                modifier = Modifier.padding(10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    contentDescription = stringResource(R.string.cd_toggle_theme),
                                    tint = ext.goldAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        // Admin Lock Icon Button
                        Surface(
                            shape = CircleShape,
                            color = if (isAdminActive) ext.goldAccent.copy(alpha = 0.25f) else ext.headerText.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, ext.goldAccent.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable(onClick = onOpenAdminLogin)
                                .testTag("admin_lock_button")
                        ) {
                            Box(
                                modifier = Modifier.padding(10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isAdminActive) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                    contentDescription = stringResource(R.string.cd_admin_login),
                                    tint = ext.goldAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Greeting & Majelis Name
                Text(
                    text = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
                    fontFamily = ArabicFontFamily,
                    fontSize = 20.sp,
                    color = ext.goldAccent.copy(alpha = 0.92f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.greeting_assalamualaikum),
                    style = MaterialTheme.typography.displayLarge,
                    color = ext.headerText
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = config.majelisName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = ext.goldAccent,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .testTag("majelis_name_text")
                    )
                    if (isAdminActive) {
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = { showEditMajelisDialog = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("edit_majelis_name_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit Nama Majelis",
                                tint = ext.goldAccent
                            )
                        }
                    }
                }

                Text(
                    text = config.subtitle.ifBlank { stringResource(R.string.welcome_subtitle) },
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.headerSubtext.copy(alpha = 0.88f)
                )

                Spacer(modifier = Modifier.height(18.dp))
            }
        }

        // Centered responsive body column
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isAdminActive) {
                AdminModeBanner(onLogout = onLogoutAdmin)
            }

            GoldOrnamentDivider()

            Text(
                text = "KITAB & BACAAN MAJELIS",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            // Main Menu Card 1: Kumpulan Maulid
            MainMajelisMenuCard(
                title = stringResource(R.string.menu_maulid_title),
                subtitle = stringResource(R.string.menu_maulid_desc),
                countLabel = if (maulidCount > 0) "$maulidCount Kitab & Sholawat" else "6 Kitab Awal",
                icon = Icons.Rounded.AutoAwesome,
                testTag = "card_kumpulan_maulid",
                onClick = { onOpenCategory(BacaanCategory.MAULID) }
            )

            // Main Menu Card 2: Kumpulan Surah & Doa
            MainMajelisMenuCard(
                title = stringResource(R.string.menu_surah_doa_title),
                subtitle = stringResource(R.string.menu_surah_doa_desc),
                countLabel = if (surahCount > 0) "$surahCount Surah & Do'a" else "7 Bacaan Awal",
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                testTag = "card_kumpulan_surah_doa",
                onClick = { onOpenCategory(BacaanCategory.SURAH_DOA) }
            )

            Spacer(modifier = Modifier.height(8.dp))
            GoldOrnamentDivider()

            Text(
                text = "\"Sebaik-baik perkumpulan adalah majelis yang di dalamnya senantiasa disebut nama Allah dan dilantunkan sholawat kepada Rasulullah ﷺ.\"",
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }

    if (showEditMajelisDialog) {
        EditMajelisConfigDialog(
            initialName = config.majelisName,
            initialSubtitle = config.subtitle,
            onDismiss = { showEditMajelisDialog = false },
            onSave = { newName, newSubtitle ->
                onUpdateMajelisConfig(newName, newSubtitle)
                showEditMajelisDialog = false
            }
        )
    }
}

@Composable
private fun MainMajelisMenuCard(
    title: String,
    subtitle: String,
    countLabel: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    val ext = LocalMajelisColors.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(22.dp),
        color = ext.cardElevated,
        border = BorderStroke(1.2.dp, ext.goldAccent.copy(alpha = 0.65f)),
        tonalElevation = 4.dp,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ext.goldAccent.copy(alpha = 0.08f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(60.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, ext.goldAccent.copy(alpha = 0.7f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ext.goldSubtle
                ) {
                    Text(
                        text = countLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                contentDescription = null,
                tint = ext.goldAccent,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun EditMajelisConfigDialog(
    initialName: String,
    initialSubtitle: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var subtitle by remember { mutableStateOf(initialSubtitle) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Nama Majelis",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 100) name = it },
                    label = { Text("Nama Majelis") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_majelis_name_input")
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { if (it.length <= 160) subtitle = it },
                    label = { Text("Subjudul / Keterangan") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, subtitle) },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("save_majelis_name_button")
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
