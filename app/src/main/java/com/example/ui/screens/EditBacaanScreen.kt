package com.example.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.BacaanCategory
import com.example.data.model.BacaanItem
import com.example.data.model.UploadedAttachment
import com.example.ui.AdminActionStatus
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.LocalMajelisColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditBacaanScreen(
    initialCategory: BacaanCategory,
    existingItem: BacaanItem?,
    defaultOrderIndex: Long,
    actionStatus: AdminActionStatus,
    uploadProgress: Float?,
    onBack: () -> Unit,
    onUploadAttachment: (
        context: Context,
        uri: Uri,
        category: BacaanCategory,
        attachmentType: String,
        displayName: String,
        onUploaded: (UploadedAttachment) -> Unit
    ) -> Unit,
    onSave: (
        existingItem: BacaanItem?,
        category: BacaanCategory,
        title: String,
        subtitle: String,
        orderIndex: Long,
        arabicText: String,
        latinText: String,
        translationText: String,
        attachmentUrl: String,
        attachmentType: String,
        attachmentName: String
    ) -> Unit
) {
    val context = LocalContext.current
    val ext = LocalMajelisColors.current
    val isEditing = existingItem != null

    var category by remember(existingItem) {
        mutableStateOf(
            if (existingItem != null) BacaanCategory.fromValue(existingItem.category) else initialCategory
        )
    }
    var title by remember(existingItem) { mutableStateOf(existingItem?.title.orEmpty()) }
    var subtitle by remember(existingItem) { mutableStateOf(existingItem?.subtitle.orEmpty()) }
    var orderText by remember(existingItem) {
        mutableStateOf((existingItem?.orderIndex ?: defaultOrderIndex).toString())
    }
    var arabicText by remember(existingItem) { mutableStateOf(existingItem?.arabicText.orEmpty()) }
    var latinText by remember(existingItem) { mutableStateOf(existingItem?.latinText.orEmpty()) }
    var translationText by remember(existingItem) {
        mutableStateOf(existingItem?.translationText.orEmpty())
    }
    var attachmentUrl by remember(existingItem) { mutableStateOf(existingItem?.attachmentUrl.orEmpty()) }
    var attachmentType by remember(existingItem) { mutableStateOf(existingItem?.attachmentType.orEmpty()) }
    var attachmentName by remember(existingItem) { mutableStateOf(existingItem?.attachmentName.orEmpty()) }
    var showManualUrlInput by remember { mutableStateOf(false) }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val fileName = resolveFileName(context, it, "dokumen.pdf")
            onUploadAttachment(context, it, category, "pdf", fileName) { uploaded ->
                attachmentUrl = uploaded.url
                attachmentType = uploaded.type
                attachmentName = uploaded.fileName
            }
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            val fileName = resolveFileName(context, it, "lampiran_gambar.jpg")
            onUploadAttachment(context, it, category, "image", fileName) { uploaded ->
                attachmentUrl = uploaded.url
                attachmentType = uploaded.type
                attachmentName = uploaded.fileName
            }
        }
    }

    val isSaving = actionStatus is AdminActionStatus.Loading
    val isUploading = uploadProgress != null
    val errorMsg = (actionStatus as? AdminActionStatus.Error)?.message

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (isEditing) "Edit Bacaan" else "Tambah Bacaan Baru",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("edit_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_navigate_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Category Selector
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BacaanCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 120) title = it },
                    label = { Text("Judul Bacaan *") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_title_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = subtitle,
                        onValueChange = { if (it.length <= 160) subtitle = it },
                        label = { Text("Subjudul / Pengarang") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edit_subtitle_input")
                    )

                    OutlinedTextField(
                        value = orderText,
                        onValueChange = { raw ->
                            if (raw.all { it.isDigit() } && raw.length <= 5) {
                                orderText = raw
                            }
                        },
                        label = { Text("No. Urut") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .width(110.dp)
                            .testTag("edit_order_input")
                    )
                }

                // Arabic Text
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    OutlinedTextField(
                        value = arabicText,
                        onValueChange = { arabicText = it },
                        label = { Text("Teks Arab") },
                        textStyle = TextStyle(
                            fontFamily = ArabicFontFamily,
                            fontSize = 20.sp,
                            lineHeight = 32.sp
                        ),
                        minLines = 3,
                        maxLines = 10,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_arabic_input")
                    )
                }

                OutlinedTextField(
                    value = latinText,
                    onValueChange = { latinText = it },
                    label = { Text("Teks Latin") },
                    minLines = 3,
                    maxLines = 10,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_latin_input")
                )

                OutlinedTextField(
                    value = translationText,
                    onValueChange = { translationText = it },
                    label = { Text("Terjemahan Indonesia") },
                    minLines = 3,
                    maxLines = 10,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_translation_input")
                )

                // File Attachment Card (PDF / Image Upload via Firebase Storage)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.goldAccent.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AttachFile,
                                contentDescription = null,
                                tint = ext.goldAccent
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Lampiran File (PDF atau Gambar)",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                                enabled = !isUploading && !isSaving,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("upload_pdf_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PictureAsPdf,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Upload PDF")
                            }

                            OutlinedButton(
                                onClick = {
                                    imagePickerLauncher.launch(
                                        PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly
                                        )
                                    )
                                },
                                enabled = !isUploading && !isSaving,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("upload_image_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Image,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Upload Gambar")
                            }
                        }

                        if (uploadProgress != null) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                LinearProgressIndicator(
                                    progress = { uploadProgress },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "Mengunggah file (${(uploadProgress * 100).toInt()}%)...",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (attachmentUrl.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ext.goldSubtle,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (attachmentType == "pdf") {
                                            Icons.Rounded.PictureAsPdf
                                        } else {
                                            Icons.Rounded.Image
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = attachmentName.ifBlank { "Lampiran Terpasang" },
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        Text(
                                            text = if (attachmentType == "pdf") "Dokumen PDF" else "Gambar",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            attachmentUrl = ""
                                            attachmentType = ""
                                            attachmentName = ""
                                        },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("remove_attachment_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Hapus lampiran",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }

                        TextButton(
                            onClick = { showManualUrlInput = !showManualUrlInput }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Link,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (showManualUrlInput) "Sembunyikan tautan HTTPS"
                                else "Atau tempel tautan HTTPS file (PDF/Gambar)"
                            )
                        }

                        if (showManualUrlInput) {
                            OutlinedTextField(
                                value = attachmentUrl,
                                onValueChange = { url ->
                                    attachmentUrl = url
                                    if (attachmentType.isBlank()) {
                                        attachmentType = if (url.lowercase().contains(".pdf")) "pdf" else "image"
                                    }
                                },
                                label = { Text("Tautan HTTPS Lampiran") },
                                placeholder = { Text("https://...") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = attachmentType == "pdf",
                                    onClick = { attachmentType = "pdf" },
                                    label = { Text("Tipe: PDF") }
                                )
                                FilterChip(
                                    selected = attachmentType == "image",
                                    onClick = { attachmentType = "image" },
                                    label = { Text("Tipe: Gambar") }
                                )
                            }
                        }
                    }
                }

                if (!errorMsg.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMsg,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        val order = orderText.toLongOrNull() ?: defaultOrderIndex
                        onSave(
                            existingItem,
                            category,
                            title,
                            subtitle,
                            order,
                            arabicText,
                            latinText,
                            translationText,
                            attachmentUrl,
                            attachmentType,
                            attachmentName
                        )
                    },
                    enabled = !isSaving && !isUploading && title.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("save_bacaan_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Text(
                            text = if (isEditing) "Simpan Perubahan" else "Tambahkan ke Daftar",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

private fun resolveFileName(context: Context, uri: Uri, fallback: String): String {
    return try {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIdx >= 0 && cursor.moveToFirst()) {
                cursor.getString(nameIdx) ?: fallback
            } else {
                fallback
            }
        } ?: fallback
    } catch (_: Exception) {
        fallback
    }
}
