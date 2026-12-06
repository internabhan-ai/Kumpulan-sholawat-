package com.example.ui

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.BacaanCategory
import com.example.data.model.BacaanItem
import com.example.data.model.MajelisConfig
import com.example.data.model.UiState
import com.example.data.model.UploadedAttachment
import com.example.data.preferences.ThemePreferences
import com.example.data.repository.MajelisRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AdminActionStatus {
    data object Idle : AdminActionStatus
    data object Loading : AdminActionStatus
    data class Success(val message: String) : AdminActionStatus
    data class Error(val message: String) : AdminActionStatus
}

class MajelisViewModel(
    private val repository: MajelisRepository,
    private val preferences: ThemePreferences
) : ViewModel() {

    companion object {
        private const val TAG = "MajelisViewModel"
        private const val STOP_TIMEOUT_MILLIS = 5000L
    }

    val isDarkMode: StateFlow<Boolean> = preferences.isDarkMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = false
    )

    val arabicFontSizeSp: StateFlow<Float> = preferences.arabicFontSizeSp.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = 28f
    )

    val latinFontSizeSp: StateFlow<Float> = preferences.latinFontSizeSp.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = 15f
    )

    val majelisConfigState: StateFlow<UiState<MajelisConfig>> =
        repository.observeMajelisConfig()
            .map<MajelisConfig, UiState<MajelisConfig>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing MajelisConfig", rootError)
                emit(UiState.Error(rootError.message ?: "Gagal memuat pengaturan majelis"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val allBacaanState: StateFlow<UiState<List<BacaanItem>>> =
        repository.observeAllBacaan()
            .map<List<BacaanItem>, UiState<List<BacaanItem>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing Bacaan", rootError)
                emit(UiState.Error(rootError.message ?: "Gagal memuat daftar bacaan"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private val _adminToken = MutableStateFlow<String?>(null)
    val adminToken: StateFlow<String?> = _adminToken.asStateFlow()

    val isAdminActive: StateFlow<Boolean> = _adminToken
        .map { !it.isNullOrBlank() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = false
        )

    private val _adminActionStatus = MutableStateFlow<AdminActionStatus>(AdminActionStatus.Idle)
    val adminActionStatus: StateFlow<AdminActionStatus> = _adminActionStatus.asStateFlow()

    private val _uploadProgress = MutableStateFlow<Float?>(null)
    val uploadProgress: StateFlow<Float?> = _uploadProgress.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialSeed()
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            preferences.setDarkMode(!isDarkMode.value)
        }
    }

    fun increaseFontSize() {
        viewModelScope.launch {
            preferences.updateFontSizes(
                arabicSp = arabicFontSizeSp.value + 2f,
                latinSp = latinFontSizeSp.value + 1f
            )
        }
    }

    fun decreaseFontSize() {
        viewModelScope.launch {
            preferences.updateFontSizes(
                arabicSp = arabicFontSizeSp.value - 2f,
                latinSp = latinFontSizeSp.value - 1f
            )
        }
    }

    fun clearStatus() {
        _adminActionStatus.value = AdminActionStatus.Idle
    }

    fun loginAdmin(username: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _adminActionStatus.value = AdminActionStatus.Loading
            repository.verifyAdminCredentials(username, password)
                .onSuccess { token ->
                    _adminToken.value = token
                    _adminActionStatus.value = AdminActionStatus.Idle
                    onSuccess()
                }
                .onFailure { err ->
                    _adminActionStatus.value = AdminActionStatus.Error(
                        err.message ?: "Username atau password salah."
                    )
                }
        }
    }

    fun logoutAdmin() {
        _adminToken.value = null
        _adminActionStatus.value = AdminActionStatus.Idle
    }

    fun updateMajelisName(name: String, subtitle: String, onSuccess: () -> Unit) {
        val token = _adminToken.value
        if (token.isNullOrBlank()) {
            _adminActionStatus.value = AdminActionStatus.Error("Silakan login sebagai Admin terlebih dahulu.")
            return
        }
        viewModelScope.launch {
            _adminActionStatus.value = AdminActionStatus.Loading
            repository.updateMajelisConfig(token, name, subtitle)
                .onSuccess {
                    _adminActionStatus.value = AdminActionStatus.Success("Nama majelis berhasil diperbarui.")
                    onSuccess()
                }
                .onFailure { err ->
                    _adminActionStatus.value = AdminActionStatus.Error(
                        err.message ?: "Gagal memperbarui nama majelis."
                    )
                }
        }
    }

    fun saveBacaanItem(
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
        attachmentName: String,
        onSuccess: (String) -> Unit
    ) {
        val token = _adminToken.value
        if (token.isNullOrBlank()) {
            _adminActionStatus.value = AdminActionStatus.Error("Silakan login sebagai Admin terlebih dahulu.")
            return
        }
        viewModelScope.launch {
            _adminActionStatus.value = AdminActionStatus.Loading
            repository.saveBacaanItem(
                adminToken = token,
                existingItem = existingItem,
                category = category,
                title = title,
                subtitle = subtitle,
                orderIndex = orderIndex,
                arabicText = arabicText,
                latinText = latinText,
                translationText = translationText,
                attachmentUrl = attachmentUrl,
                attachmentType = attachmentType,
                attachmentName = attachmentName
            ).onSuccess { itemId ->
                _adminActionStatus.value = AdminActionStatus.Success("Bacaan berhasil disimpan.")
                onSuccess(itemId)
            }.onFailure { err ->
                _adminActionStatus.value = AdminActionStatus.Error(
                    err.message ?: "Gagal menyimpan bacaan."
                )
            }
        }
    }

    fun deleteBacaanItem(itemId: String, onSuccess: () -> Unit) {
        val token = _adminToken.value
        if (token.isNullOrBlank()) {
            _adminActionStatus.value = AdminActionStatus.Error("Silakan login sebagai Admin terlebih dahulu.")
            return
        }
        viewModelScope.launch {
            _adminActionStatus.value = AdminActionStatus.Loading
            repository.deleteBacaanItem(token, itemId)
                .onSuccess {
                    _adminActionStatus.value = AdminActionStatus.Success("Item berhasil dihapus.")
                    onSuccess()
                }
                .onFailure { err ->
                    _adminActionStatus.value = AdminActionStatus.Error(
                        err.message ?: "Gagal menghapus item."
                    )
                }
        }
    }

    fun uploadAttachment(
        context: Context,
        uri: Uri,
        category: BacaanCategory,
        attachmentType: String,
        displayName: String,
        onUploaded: (UploadedAttachment) -> Unit
    ) {
        viewModelScope.launch {
            _uploadProgress.value = 0.05f
            _adminActionStatus.value = AdminActionStatus.Idle
            repository.uploadAttachment(
                context = context,
                uri = uri,
                category = category,
                attachmentType = attachmentType,
                displayName = displayName,
                onProgress = { progress -> _uploadProgress.value = progress }
            ).onSuccess { uploaded ->
                _uploadProgress.value = null
                _adminActionStatus.value = AdminActionStatus.Success("File lampiran berhasil diunggah.")
                onUploaded(uploaded)
            }.onFailure { err ->
                _uploadProgress.value = null
                _adminActionStatus.value = AdminActionStatus.Error(
                    err.message ?: "Gagal mengunggah lampiran."
                )
            }
        }
    }
}
