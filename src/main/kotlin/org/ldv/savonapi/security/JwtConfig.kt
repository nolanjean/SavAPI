package org.ldv.savonapi.security
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Configuration
@Configuration
class JwtConfig {
    @Value("\${jwt.secret}")
    lateinit var secret: String
    @Value("\${jwt.expiration:3600000}")
    var expiration: Long = 3600000
    fun getSigningKey(): ByteArray {
        require(secret.length >= 32) {
            "JWT secret must be at least 32 characters for HMAC-SHA-256"
        }
        return secret.toByteArray()
    }
}