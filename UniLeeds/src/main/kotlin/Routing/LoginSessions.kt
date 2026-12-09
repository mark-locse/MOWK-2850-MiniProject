package Routing

import java.security.SecureRandom
import java.util.Base64
import java.util.concurrent.ConcurrentHashMap

object LoginSessions {
    // Sets max session age (8 hours) in seconds
    const val maxAgeSeconds = 8 * 60 * 60
    private val secureRandom = SecureRandom()
    private val sessions = ConcurrentHashMap<String, Session>()

    // Creates session for the given username and returns sessionId
    fun create(identity: LoginIdentity): String {
        val token = ByteArray(32)
        secureRandom.nextBytes(token)
        val sessionId = Base64.getUrlEncoder().withoutPadding().encodeToString(token)
        sessions[sessionId] = Session(identity, System.currentTimeMillis() + maxAgeSeconds * 1000L)
        return sessionId
    }

    // Returns the identity associated with the sessionId, or null if not found or expired
    fun identityFor(sessionId: String?): LoginIdentity? {
        if (sessionId == null) return null
        val session = sessions[sessionId] ?: return null
        if (session.expiresAtMillis <= System.currentTimeMillis()) {
            sessions.remove(sessionId, session)
            return null
        }
        return session.identity
    }

    fun invalidate(sessionId: String?) {
        if (sessionId != null) sessions.remove(sessionId)
    }

    data class LoginIdentity(
        val userId: Int,
        val username: String,
        val role: String,
        val studentId: Int?,
    )
    private data class Session(val identity: LoginIdentity, val expiresAtMillis: Long)
}