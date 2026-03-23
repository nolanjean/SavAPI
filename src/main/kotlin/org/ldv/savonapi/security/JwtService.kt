package org.ldv.savonapi.security

import org.springframework.stereotype.Service
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.ldv.savonapi.model.dao.UtilisateurDAO
import java.util.*
import javax.crypto.SecretKey

@Service
class JwtService (
    val utilisateurDAO: UtilisateurDAO,
    private val jwtConfig: JwtConfig, // AJOUTER L'INJECTION
) {

    private val secret: SecretKey = Keys.hmacShaKeyFor(
        jwtConfig.getSigningKey()
    )

    fun generateToken(username: String): String {
        val user = utilisateurDAO.findByUsernameOrEmail(username,username)
        return Jwts.builder()
            .subject(username)
            .claim("role",user?.role?.nomLogic )
            .issuedAt(Date())
            .expiration(Date(System.currentTimeMillis() + jwtConfig.expiration))
// REMPLACER DUREE
            .signWith(secret)
            .compact()
    }

    fun extractUsername(token: String): String {
        val claims = Jwts.parser()
            .verifyWith(secret)
            .build()
            .parseSignedClaims(token)
            .payload

        return claims.subject
    }

    fun extractClaim(token: String): String {
        val claims = Jwts.parser()
            .verifyWith(secret)
            .build()
            .parseSignedClaims(token)
            .payload

        return claims["role"].toString()
    }

    fun isTokenValid(token: String, username: String): Boolean {
        return extractUsername(token) == username
    }
}