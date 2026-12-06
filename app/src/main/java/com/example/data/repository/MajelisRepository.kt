package com.example.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.R
import com.example.data.model.BacaanCategory
import com.example.data.model.BacaanItem
import com.example.data.model.MajelisConfig
import com.example.data.model.UploadedAttachment
import com.example.data.seed.InitialDataSeeder
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.storage
import java.security.MessageDigest
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class MajelisRepository(
    private val db: FirebaseFirestore,
    private val storage: FirebaseStorage = Firebase.storage
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        storage = Firebase.storage
    )

    companion object {
        private const val TAG = "MajelisRepository"
        private const val CREDENTIAL_SALT = "majelis_syair_v1"

        fun hashAdminCredentials(username: String, password: String): String {
            val raw = "${username.trim()}:$password:$CREDENTIAL_SALT"
            val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
            return digest.joinToString("") { "%02x".format(it) }
        }
    }

    suspend fun ensureInitialSeed() {
        val settingsRef = db.collection("majelis_config").document("settings")
        try {
            val existing = settingsRef.get().await()
            if (existing.exists()) return

            val batch = db.batch()
            val credRef = db.collection("admin_config").document("credentials")
            batch.set(
                credRef,
                mapOf(
                    "username" to InitialDataSeeder.DEFAULT_ADMIN_USERNAME,
                    "passwordHash" to InitialDataSeeder.INITIAL_ADMIN_CREDENTIAL_HASH,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            InitialDataSeeder.initialItems.forEach { entry ->
                val docRef = db.collection("bacaan").document(entry.docId)
                batch.set(
                    docRef,
                    mapOf(
                        "category" to entry.category.value,
                        "title" to entry.title,
                        "subtitle" to entry.subtitle,
                        "orderIndex" to entry.orderIndex,
                        "arabicText" to entry.arabicText,
                        "latinText" to entry.latinText,
                        "translationText" to entry.translationText,
                        "attachmentUrl" to "",
                        "attachmentType" to "",
                        "attachmentName" to "",
                        "pendingDelete" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.set(
                settingsRef,
                mapOf(
                    "majelisName" to InitialDataSeeder.DEFAULT_MAJELIS_NAME,
                    "subtitle" to InitialDataSeeder.DEFAULT_MAJELIS_SUBTITLE,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Concurrent first launch or already seeded is non-fatal
            Log.w(TAG, "Initial seed check note: ${e.message}")
        }
    }

    fun observeMajelisConfig(): Flow<MajelisConfig> {
        val docRef = db.collection("majelis_config").document("settings")
        return docRef.snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(
                        MajelisConfig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: MajelisConfig()
                } else {
                    MajelisConfig()
                }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                handleFirestoreError(firestoreError ?: error, OperationType.GET, docRef.path)
                throw error
            }
    }

    fun observeAllBacaan(): Flow<List<BacaanItem>> {
        val colRef = db.collection("bacaan")
        return colRef.snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    BacaanItem::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                    .filter { !it.pendingDelete }
                    .sortedWith(compareBy<BacaanItem> { it.orderIndex }.thenBy { it.title })
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                handleFirestoreError(firestoreError ?: error, OperationType.LIST, colRef.path)
                throw error
            }
    }

    fun observeBacaanByCategory(category: BacaanCategory): Flow<List<BacaanItem>> {
        return observeAllBacaan().map { items ->
            items.filter { it.category == category.value }
        }
    }

    fun observeBacaanItem(itemId: String): Flow<BacaanItem?> {
        val docRef = db.collection("bacaan").document(itemId)
        return docRef.snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(
                        BacaanItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                } else {
                    null
                }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                handleFirestoreError(firestoreError ?: error, OperationType.GET, docRef.path)
                throw error
            }
    }

    suspend fun verifyAdminCredentials(username: String, password: String): Result<String> {
        val trimmedUser = username.trim()
        if (trimmedUser.isEmpty() || password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Username dan password wajib diisi."))
        }
        val candidateHash = hashAdminCredentials(trimmedUser, password)
        val path = "admin_verify/$candidateHash"
        return try {
            db.collection("admin_verify").document(candidateHash).get().await()
            Result.success(candidateHash)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            val msg = if (e is FirebaseFirestoreException &&
                e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
            ) {
                "Username atau password salah."
            } else {
                "Gagal memverifikasi admin. Periksa koneksi internet Anda."
            }
            Result.failure(IllegalStateException(msg, e))
        }
    }

    suspend fun updateMajelisConfig(
        adminToken: String,
        majelisName: String,
        subtitle: String
    ): Result<Unit> {
        val cleanName = majelisName.trim()
        val cleanSubtitle = subtitle.trim()
        if (cleanName.isEmpty() || cleanName.length > 100) {
            return Result.failure(IllegalArgumentException("Nama majelis harus 1-100 karakter."))
        }
        if (cleanSubtitle.length > 160) {
            return Result.failure(IllegalArgumentException("Subjudul maksimal 160 karakter."))
        }

        val writeId = "w_${UUID.randomUUID().toString().replace("-", "")}"
        val settingsRef = db.collection("majelis_config").document("settings")
        val gateRef = db.collection("admin_writes").document(writeId)

        return try {
            val batch = db.batch()
            batch.set(
                gateRef,
                mapOf(
                    "token" to adminToken,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                settingsRef,
                mapOf(
                    "majelisName" to cleanName,
                    "subtitle" to cleanSubtitle,
                    "lastWriteId" to writeId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, settingsRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveBacaanItem(
        adminToken: String,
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
    ): Result<String> {
        val cleanTitle = title.trim()
        val cleanSubtitle = subtitle.trim()
        val cleanUrl = attachmentUrl.trim()
        val cleanType = if (cleanUrl.isEmpty()) "" else attachmentType.trim().lowercase()
        val cleanName = if (cleanUrl.isEmpty()) "" else attachmentName.trim().take(200)

        if (cleanTitle.isEmpty() || cleanTitle.length > 120) {
            return Result.failure(IllegalArgumentException("Judul harus antara 1 sampai 120 karakter."))
        }
        if (cleanSubtitle.length > 160) {
            return Result.failure(IllegalArgumentException("Subjudul maksimal 160 karakter."))
        }
        if (orderIndex < 0L || orderIndex > 10000L) {
            return Result.failure(IllegalArgumentException("Nomor urut harus antara 0 sampai 10000."))
        }
        if (cleanUrl.isNotEmpty() && !cleanUrl.startsWith("https://")) {
            return Result.failure(IllegalArgumentException("URL lampiran harus diawali dengan https://"))
        }
        if (cleanUrl.length > 2000) {
            return Result.failure(IllegalArgumentException("URL lampiran terlalu panjang."))
        }

        val writeId = "w_${UUID.randomUUID().toString().replace("-", "")}"
        val gateRef = db.collection("admin_writes").document(writeId)
        val isCreate = existingItem == null || existingItem.id.isBlank()
        val targetId = if (isCreate) {
            "${category.value}_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        } else {
            existingItem.id
        }
        val docRef = db.collection("bacaan").document(targetId)

        return try {
            val batch = db.batch()
            batch.set(
                gateRef,
                mapOf(
                    "token" to adminToken,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            if (isCreate) {
                batch.set(
                    docRef,
                    mapOf(
                        "category" to category.value,
                        "title" to cleanTitle,
                        "subtitle" to cleanSubtitle,
                        "orderIndex" to orderIndex,
                        "arabicText" to arabicText.take(50000),
                        "latinText" to latinText.take(50000),
                        "translationText" to translationText.take(50000),
                        "attachmentUrl" to cleanUrl,
                        "attachmentType" to cleanType,
                        "attachmentName" to cleanName,
                        "pendingDelete" to false,
                        "lastWriteId" to writeId,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.update(
                    docRef,
                    mapOf(
                        "category" to category.value,
                        "title" to cleanTitle,
                        "subtitle" to cleanSubtitle,
                        "orderIndex" to orderIndex,
                        "arabicText" to arabicText.take(50000),
                        "latinText" to latinText.take(50000),
                        "translationText" to translationText.take(50000),
                        "attachmentUrl" to cleanUrl,
                        "attachmentType" to cleanType,
                        "attachmentName" to cleanName,
                        "lastWriteId" to writeId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(targetId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (isCreate) OperationType.CREATE else OperationType.UPDATE,
                docRef.path
            )
            Result.failure(e)
        }
    }

    suspend fun deleteBacaanItem(adminToken: String, itemId: String): Result<Unit> {
        if (itemId.isBlank()) {
            return Result.failure(IllegalArgumentException("ID item tidak valid."))
        }
        val writeId = "w_${UUID.randomUUID().toString().replace("-", "")}"
        val gateRef = db.collection("admin_writes").document(writeId)
        val docRef = db.collection("bacaan").document(itemId)

        return try {
            val batch = db.batch()
            batch.set(
                gateRef,
                mapOf(
                    "token" to adminToken,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                docRef,
                mapOf(
                    "pendingDelete" to true,
                    "lastWriteId" to writeId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun uploadAttachment(
        context: Context,
        uri: Uri,
        category: BacaanCategory,
        attachmentType: String,
        displayName: String,
        onProgress: (Float) -> Unit
    ): Result<UploadedAttachment> {
        val safeName = displayName.replace(Regex("[^a-zA-Z0-9._\\-]"), "_").ifBlank {
            if (attachmentType == "pdf") "dokumen.pdf" else "gambar.jpg"
        }
        val objectKey = "attachments/${category.value}/${UUID.randomUUID().toString().take(8)}_$safeName"
        val storageRef = storage.reference.child(objectKey)

        return try {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return Result.failure(IllegalStateException("Gagal membaca file yang dipilih."))

            val uploadTask = storageRef.putBytes(bytes)
            uploadTask.addOnProgressListener { snapshot ->
                val total = snapshot.totalByteCount
                if (total > 0L) {
                    onProgress((snapshot.bytesTransferred.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                }
            }
            uploadTask.await()
            val downloadUrl = storageRef.downloadUrl.await().toString()
            Result.success(
                UploadedAttachment(
                    url = downloadUrl,
                    type = attachmentType,
                    fileName = displayName.ifBlank { safeName }
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase Storage upload failed", e)
            Result.failure(
                IllegalStateException(
                    "Upload ke Firebase Storage gagal (${e.localizedMessage ?: "pastikan Firebase Storage aktif di Firebase Console"}). Anda juga dapat memasukkan tautan HTTPS file secara langsung."
                )
            )
        }
    }
}
