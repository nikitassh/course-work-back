package com.businessassistant.services

import at.favre.lib.crypto.bcrypt.BCrypt
import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.businessassistant.data.repositories.UserRepository
import com.businessassistant.domain.models.User
import io.github.cdimascio.dotenv.Dotenv
import java.util.Date

class AuthService(
    private val userRepository: UserRepository,
    private val dotenv: Dotenv
) {

    private val jwtSecret = dotenv["JWT_SECRET"]
    private val jwtIssuer = dotenv["JWT_ISSUER"]
    private val jwtAudience = dotenv["JWT_AUDIENCE"]
    private val jwtExpirationMs = dotenv["JWT_EXPIRATION_MS"].toLong()

    suspend fun register(email: String, password: String, name: String): Pair<String, User> {
        if (email.isBlank()) throw ValidationException("Email cannot be blank")
        if (password.length < 6) throw ValidationException("Password must be at least 6 characters")
        if (name.isBlank()) throw ValidationException("Name cannot be blank")

        val existing = userRepository.findByEmail(email)
        if (existing != null) throw EmailAlreadyExistsException("Email '$email' is already registered")

        val passwordHash = BCrypt.withDefaults().hashToString(12, password.toCharArray())
        val user = userRepository.create(email, passwordHash, name)
        val token = generateToken(user.id)
        return Pair(token, user)
    }

    suspend fun login(email: String, password: String): Pair<String, User> {
        if (email.isBlank()) throw ValidationException("Email cannot be blank")
        if (password.isBlank()) throw ValidationException("Password cannot be blank")

        val passwordHash = userRepository.findPasswordHashByEmail(email)
            ?: throw UnauthorizedException("Invalid email or password")

        val result = BCrypt.verifyer().verify(password.toCharArray(), passwordHash)
        if (!result.verified) throw UnauthorizedException("Invalid email or password")

        val user = userRepository.findByEmail(email)
            ?: throw UnauthorizedException("Invalid email or password")

        val token = generateToken(user.id)
        return Pair(token, user)
    }

    suspend fun getUserById(userId: Int): com.businessassistant.domain.models.User {
        return userRepository.findById(userId) ?: throw UnauthorizedException("User not found")
    }

    fun generateToken(userId: Int): String {
        return JWT.create()
            .withIssuer(jwtIssuer)
            .withAudience(jwtAudience)
            .withClaim("userId", userId)
            .withExpiresAt(Date(System.currentTimeMillis() + jwtExpirationMs))
            .sign(Algorithm.HMAC256(jwtSecret))
    }
}
