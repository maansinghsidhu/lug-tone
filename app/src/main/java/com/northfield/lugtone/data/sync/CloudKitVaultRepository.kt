package com.northfield.lugtone.data.sync

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.lugtone.BuildConfig
import com.northfield.lugtone.data.ai.AiTuningAdvice
import com.northfield.lugtone.data.local.UserPreferences
import com.northfield.lugtone.domain.model.DrumKit
import com.northfield.lugtone.domain.model.HeadDriftLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudAccountState(
    val isFirebaseConfigured: Boolean = false,
    val uid: String? = null,
    val email: String? = null,
    val displayName: String? = null,
    val isBusy: Boolean = false,
    val lastSyncedAt: Long? = null,
    val statusMessage: String? = null,
)

class CloudKitVaultRepository(private val context: Context) {

    private val _accountState = MutableStateFlow(loadInitialAccountState())
    val accountState: StateFlow<CloudAccountState> = _accountState.asStateFlow()

    private fun isFirebaseAvailable(): Boolean =
        FirebaseApp.getApps(context).isNotEmpty()

    private fun tenantAuth(): FirebaseAuth? {
        if (!isFirebaseAvailable()) return null
        return runCatching {
            FirebaseAuth.getInstance().apply {
                tenantId = BuildConfig.FIREBASE_TENANT_ID
            }
        }.getOrNull()
    }

    private fun namedFirestore(): FirebaseFirestore? {
        if (!isFirebaseAvailable()) return null
        return runCatching {
            FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
        }.getOrNull()
    }

    private fun loadInitialAccountState(): CloudAccountState {
        val configured = isFirebaseAvailable()
        val user = tenantAuth()?.currentUser
        return CloudAccountState(
            isFirebaseConfigured = configured,
            uid = user?.uid,
            email = user?.email,
            displayName = user?.displayName,
        )
    }

    suspend fun signInWithGoogle(activity: Activity): Result<Unit> = withContext(Dispatchers.IO) {
        val auth = tenantAuth()
        if (auth == null) {
            _accountState.value = _accountState.value.copy(
                statusMessage = "Cloud sync requires Firebase configuration.",
            )
            return@withContext Result.failure(IllegalStateException("Firebase not initialized"))
        }

        val clientIdRes = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        if (clientIdRes == 0) {
            _accountState.value = _accountState.value.copy(
                statusMessage = "Missing Google Web Client ID configuration.",
            )
            return@withContext Result.failure(IllegalStateException("Missing default_web_client_id"))
        }

        val webClientId = context.getString(clientIdRes)
        _accountState.value = _accountState.value.copy(isBusy = true, statusMessage = null)

        val result = runCatching {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(false)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credentialManager = CredentialManager.create(activity)
            val response = withContext(Dispatchers.Main) {
                credentialManager.getCredential(activity, request)
            }
            val googleCred = GoogleIdTokenCredential.createFrom(response.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            auth.signInWithCredential(firebaseCred).await()
            Unit
        }

        val currentUser = auth.currentUser
        _accountState.value = _accountState.value.copy(
            isFirebaseConfigured = true,
            isBusy = false,
            uid = currentUser?.uid,
            email = currentUser?.email,
            displayName = currentUser?.displayName,
            statusMessage = if (result.isSuccess) {
                "Signed in to tenant vault."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Sign-in canceled."
            },
        )
        result
    }

    fun signOut() {
        tenantAuth()?.signOut()
        _accountState.value = _accountState.value.copy(
            uid = null,
            email = null,
            displayName = null,
            statusMessage = "Signed out. Local kit data remains on device.",
        )
    }

    suspend fun syncToCloudVault(
        kits: List<DrumKit>,
        driftLogs: List<HeadDriftLog>,
        preferences: UserPreferences,
        latestAdvice: AiTuningAdvice? = null,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val auth = tenantAuth()
        val db = namedFirestore()
        val uid = auth?.currentUser?.uid
        if (auth == null || db == null || uid.isNullOrBlank()) {
            _accountState.value = _accountState.value.copy(
                statusMessage = "Sign in with Google first to sync your Cloud Kit Vault.",
            )
            return@withContext Result.failure(IllegalStateException("Not signed in"))
        }

        _accountState.value = _accountState.value.copy(isBusy = true, statusMessage = null)
        val result = runCatching {
            val userRoot = db.collection("users").document(uid)
            val now = System.currentTimeMillis()

            kits.forEach { kit ->
                userRoot.collection("records").document("drum_kits")
                    .collection("items").document(kit.id)
                    .set(
                        mapOf(
                            "id" to kit.id,
                            "name" to kit.name,
                            "genre" to kit.genre,
                            "venue" to kit.venue,
                            "isDefault" to kit.isDefault,
                            "updatedAt" to kit.updatedAt,
                        ),
                        SetOptions.merge(),
                    ).await()

                kit.shells.forEach { shell ->
                    userRoot.collection("records").document("shell_tunings")
                        .collection("items").document(shell.id)
                        .set(
                            mapOf(
                                "id" to shell.id,
                                "kitId" to shell.kitId,
                                "name" to shell.name,
                                "lugCount" to shell.lugCount,
                                "batterTargetHz" to shell.batterTargetHz,
                                "resoTargetHz" to shell.resoTargetHz,
                                "updatedAt" to shell.updatedAt,
                            ),
                            SetOptions.merge(),
                        ).await()
                }
            }

            driftLogs.take(50).forEach { log ->
                userRoot.collection("records").document("head_change_logs")
                    .collection("items").document(log.id)
                    .set(
                        mapOf(
                            "id" to log.id,
                            "shellId" to log.shellId,
                            "headBrandModel" to log.headBrandModel,
                            "avgDeltaHz" to log.avgDeltaHz,
                            "notes" to log.notes,
                            "loggedAt" to log.loggedAt,
                        ),
                        SetOptions.merge(),
                    ).await()
            }

            userRoot.collection("preferences").document("app")
                .set(
                    mapOf(
                        "a4ReferenceHz" to preferences.a4ReferenceHz,
                        "hapticLockEnabled" to preferences.hapticLockEnabled,
                        "dynamicColorEnabled" to preferences.dynamicColorEnabled,
                        "updatedAt" to now,
                    ),
                    SetOptions.merge(),
                ).await()

            userRoot.collection("backups").document("latest")
                .set(
                    mapOf(
                        "kitCount" to kits.size,
                        "driftLogCount" to driftLogs.size,
                        "syncedAt" to now,
                    ),
                    SetOptions.merge(),
                ).await()

            if (latestAdvice != null) {
                userRoot.collection("ai_history").document("latest_$now")
                    .set(
                        mapOf(
                            "summary" to latestAdvice.summary,
                            "buzzDiagnostics" to latestAdvice.buzzDiagnostics,
                            "createdAt" to now,
                        ),
                    ).await()
            }
            now
        }

        _accountState.value = _accountState.value.copy(
            isBusy = false,
            lastSyncedAt = result.getOrNull() ?: _accountState.value.lastSyncedAt,
            statusMessage = if (result.isSuccess) {
                "Cloud Kit Vault synced (${kits.size} kit(s))."
            } else {
                "Sync failed: ${result.exceptionOrNull()?.localizedMessage ?: "Network unavailable"}"
            },
        )
        result.map { }
    }
}
