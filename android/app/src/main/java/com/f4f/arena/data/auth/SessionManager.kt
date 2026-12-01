package com.f4f.arena.data.auth

import android.content.Context
import android.content.SharedPreferences
import com.f4f.arena.data.api.NetworkClient
import com.f4f.arena.data.model.LoginRequest
import com.f4f.arena.data.model.LoginResponse
import com.f4f.arena.data.model.RegisterRequest
import com.f4f.arena.data.model.ResetPinRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Session manager storing the JWT, role (ADMIN / PLAYER), and player profile ID.
 * Persists credentials in app-private SharedPreferences when initialized from Application.
 */
object SessionManager {
    private const val PREFS_NAME = "f4f_arena_session"
    private const val KEY_TOKEN = "jwt_token"
    private const val KEY_USERNAME = "admin_username"
    private const val KEY_ROLE = "user_role"
    private const val KEY_PLAYER_ID = "player_id"
    private const val KEY_DISPLAY_NAME = "display_name"
    private const val KEY_PENDING_PHONE = "pending_phone"

    private var prefs: SharedPreferences? = null

    private val _token = MutableStateFlow<String?>(null)
    val token: StateFlow<String?> = _token.asStateFlow()

    private val _adminUsername = MutableStateFlow<String?>(null)
    val adminUsername: StateFlow<String?> = _adminUsername.asStateFlow()

    private val _role = MutableStateFlow<String?>(null)
    val role: StateFlow<String?> = _role.asStateFlow()

    private val _playerId = MutableStateFlow<String?>(null)
    val playerId: StateFlow<String?> = _playerId.asStateFlow()

    private val _displayName = MutableStateFlow<String?>(null)
    val displayName: StateFlow<String?> = _displayName.asStateFlow()

    private val _authPromptRequired = MutableStateFlow(false)
    val authPromptRequired: StateFlow<Boolean> = _authPromptRequired.asStateFlow()

    private val _pendingPhone = MutableStateFlow<String?>(null)
    val pendingPhone: StateFlow<String?> = _pendingPhone.asStateFlow()

    private val _acceptedMessage = MutableStateFlow<String?>(null)
    val acceptedMessage: StateFlow<String?> = _acceptedMessage.asStateFlow()

    fun init(context: Context) {
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        _token.value = sp.getString(KEY_TOKEN, null)
        _adminUsername.value = sp.getString(KEY_USERNAME, null)
        _role.value = sp.getString(KEY_ROLE, null)
        _playerId.value = sp.getString(KEY_PLAYER_ID, null)
        _displayName.value = sp.getString(KEY_DISPLAY_NAME, null)
        _pendingPhone.value = sp.getString(KEY_PENDING_PHONE, null)
    }

    fun getBearerToken(): String {
        val current = _token.value ?: return ""
        return if (current.startsWith("Bearer ")) current else "Bearer $current"
    }

    fun isLoggedIn(): Boolean = !_token.value.isNullOrBlank()

    fun isAdmin(): Boolean = isLoggedIn() && _role.value == "ADMIN"

    private fun saveSession(username: String, body: LoginResponse) {
        val resolvedRole = body.role ?: "ADMIN"
        val resolvedName = body.displayName ?: username
        _token.value = body.token
        _adminUsername.value = username
        _role.value = resolvedRole
        _playerId.value = body.playerId
        _displayName.value = resolvedName
        _authPromptRequired.value = false
        prefs?.edit()
            ?.putString(KEY_TOKEN, body.token)
            ?.putString(KEY_USERNAME, username)
            ?.putString(KEY_ROLE, resolvedRole)
            ?.putString(KEY_PLAYER_ID, body.playerId)
            ?.putString(KEY_DISPLAY_NAME, resolvedName)
            ?.apply()
    }

    suspend fun login(username: String, password: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val trimmedUser = username.trim()
            val response = NetworkClient.authApi.login(LoginRequest(trimmedUser, password))
            if (response.isSuccessful && response.body() != null && !response.body()!!.token.isNullOrBlank()) {
                val body = response.body()!!
                saveSession(trimmedUser, body)
                clearPendingPhone()
                if (body.justAccepted) {
                    _acceptedMessage.value = "You have been accepted in the community."
                }
                Result.success(Unit)
            } else if (response.code() == 403) {
                Result.failure(Exception("Requesting admin to accept your new profile into the community."))
            } else {
                Result.failure(Exception("Invalid credentials (HTTP ${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun phoneLookup(phone: String): Result<com.f4f.arena.data.model.PhoneLookupResponse> = withContext(Dispatchers.IO) {
        try {
            val res = NetworkClient.authApi.phoneLookup(
                com.f4f.arena.data.model.PhoneLookupRequest(phone.trim())
            )
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!)
            } else {
                Result.failure(Exception("Lookup failed (HTTP ${res.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun claimProfile(
        playerId: String,
        phone: String,
        pin: String,
        age: Int? = null
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val phoneDigits = phone.filter { it.isDigit() }
            val derivedUser = if (phoneDigits.length >= 10) phoneDigits.takeLast(10) else phone.trim()
            val response = NetworkClient.authApi.claimProfile(
                com.f4f.arena.data.model.ClaimProfileRequest(
                    playerId = playerId,
                    phone = phone.trim(),
                    age = age,
                    password = pin
                )
            )
            if (response.isSuccessful && response.body() != null && !response.body()!!.token.isNullOrBlank()) {
                saveSession(derivedUser, response.body()!!)
                Result.success(Unit)
            } else {
                Result.failure(Exception("Claim failed (HTTP ${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(
        displayName: String,
        phone: String,
        age: Int,
        pin: String,
        firebaseIdToken: String? = null
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val phoneDigits = phone.filter { it.isDigit() }
            val derivedUser = if (phoneDigits.length >= 10) phoneDigits.takeLast(10) else displayName.trim().lowercase().replace(" ", "_")
            val response = NetworkClient.authApi.register(
                RegisterRequest(
                    displayName = displayName.trim(),
                    username = derivedUser,
                    phone = phone.trim(),
                    age = age,
                    password = pin,
                    firebaseIdToken = firebaseIdToken
                )
            )
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.pendingApproval || body.token.isNullOrBlank()) {
                    _pendingPhone.value = phone.trim()
                    prefs?.edit()?.putString(KEY_PENDING_PHONE, phone.trim())?.apply()
                    Result.success(true)
                } else {
                    saveSession(derivedUser, body)
                    Result.success(false)
                }
            } else if (response.code() == 409) {
                Result.failure(Exception("Phone number is already registered. Try signing in instead."))
            } else {
                Result.failure(Exception("Sign up failed (HTTP ${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun checkPendingApprovalStatus(): String? = withContext(Dispatchers.IO) {
        val phone = _pendingPhone.value ?: return@withContext null
        return@withContext try {
            val res = NetworkClient.authApi.checkPendingStatus(
                com.f4f.arena.data.model.PhoneLookupRequest(phone)
            )
            if (res.isSuccessful && res.body() != null) {
                val body = res.body()!!
                if (body.approvalStatus == "APPROVED") {
                    clearPendingPhone()
                    _acceptedMessage.value = "You have been accepted in the community."
                } else if (body.approvalStatus == "REJECTED") {
                    clearPendingPhone()
                }
                body.approvalStatus
            } else null
        } catch (_: Exception) {
            null
        }
    }

    fun clearPendingPhone() {
        _pendingPhone.value = null
        prefs?.edit()?.remove(KEY_PENDING_PHONE)?.apply()
    }

    fun consumeAcceptedMessage() {
        _acceptedMessage.value = null
    }

    suspend fun resetPin(
        username: String,
        phone: String,
        newPin: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val response = NetworkClient.authApi.resetPin(
                ResetPinRequest(
                    username = username.trim(),
                    phone = phone.trim(),
                    newPassword = newPin
                )
            )
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "PIN updated successfully")
            } else {
                Result.failure(Exception("Reset failed (HTTP ${response.code()}): check username & phone"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun changePassword(
        currentPassword: String,
        newPassword: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val response = NetworkClient.authApi.changePassword(
                bearerToken = getBearerToken(),
                request = com.f4f.arena.data.model.ChangePasswordRequest(
                    currentPassword = currentPassword,
                    newPassword = newPassword
                )
            )
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Password updated successfully")
            } else if (response.code() == 401) {
                Result.failure(Exception("Current password is incorrect"))
            } else {
                Result.failure(Exception("Update failed (HTTP ${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateOwnProfile(
        displayName: String? = null,
        avatarUrl: String? = null
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = NetworkClient.authApi.updateProfile(
                bearerToken = getBearerToken(),
                request = com.f4f.arena.data.model.UpdateProfileRequest(
                    displayName = displayName?.trim()?.ifBlank { null },
                    avatarUrl = avatarUrl
                )
            )
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                _displayName.value = body.displayName
                prefs?.edit()?.putString(KEY_DISPLAY_NAME, body.displayName)?.apply()
                Result.success(Unit)
            } else {
                Result.failure(Exception("Profile update failed (HTTP ${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun requestLoginPrompt() {
        _authPromptRequired.value = true
    }

    fun onUnauthorized() {
        logout()
        _authPromptRequired.value = true
    }

    fun consumeAuthPrompt() {
        _authPromptRequired.value = false
    }

    fun logout() {
        _token.value = null
        _adminUsername.value = null
        _role.value = null
        _playerId.value = null
        _displayName.value = null
        prefs?.edit()
            ?.remove(KEY_TOKEN)
            ?.remove(KEY_USERNAME)
            ?.remove(KEY_ROLE)
            ?.remove(KEY_PLAYER_ID)
            ?.remove(KEY_DISPLAY_NAME)
            ?.apply()
    }
}
