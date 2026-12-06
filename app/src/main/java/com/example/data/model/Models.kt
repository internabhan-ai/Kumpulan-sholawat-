package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class BacaanCategory(val value: String, val label: String) {
    MAULID("maulid", "Kumpulan Maulid"),
    SURAH_DOA("surah_doa", "Kumpulan Surah & Doa");

    companion object {
        fun fromValue(raw: String): BacaanCategory =
            entries.firstOrNull { it.value == raw } ?: MAULID
    }
}

@Keep
@IgnoreExtraProperties
data class MajelisConfig(
    @DocumentId val id: String = "settings",
    val majelisName: String = "Majelis Ta'lim & Sholawat",
    val subtitle: String = "Kumpulan Maulid, Surah Pilihan & Do'a",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BacaanItem(
    @DocumentId val id: String = "",
    val category: String = BacaanCategory.MAULID.value,
    val title: String = "",
    val subtitle: String = "",
    val orderIndex: Long = 0L,
    val arabicText: String = "",
    val latinText: String = "",
    val translationText: String = "",
    val attachmentUrl: String = "",
    val attachmentType: String = "",
    val attachmentName: String = "",
    val pendingDelete: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val hasAttachment: Boolean
        get() = attachmentUrl.isNotBlank()

    val isPdfAttachment: Boolean
        get() = attachmentType.equals("pdf", ignoreCase = true)

    val isImageAttachment: Boolean
        get() = attachmentType.equals("image", ignoreCase = true)
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class UploadedAttachment(
    val url: String,
    val type: String,
    val fileName: String
)
