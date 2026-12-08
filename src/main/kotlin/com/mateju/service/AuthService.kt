package com.mateju.service

import com.mateju.model.LoginRequest
import com.mateju.model.LoginResponse
import com.mateju.model.RegisterRequest
import com.mateju.model.StoredUser
import com.mateju.model.UserRole
import com.mateju.repository.UserRepository
import java.util.UUID
import org.mindrot.jbcrypt.BCrypt

class AuthService(
    private val userRepository: UserRepository,
) {
    fun login(request: LoginRequest): LoginResponse? {
        val user = userRepository.findByUsername(request.username.trim())
            ?.takeIf { if (it.password.startsWith("\$2")) runCatching { BCrypt.checkpw(request.password, it.password) }.getOrDefault(false) else it.password == request.password }
            ?: return null

        return LoginResponse(
            id = user.id,
            displayName = user.displayName,
            role = user.role,
        )
    }

    fun register(request: RegisterRequest): Boolean {
        val user = StoredUser(UUID.randomUUID().toString(), request.username.trim().lowercase(), BCrypt.hashpw(request.password, BCrypt.gensalt(12)), request.displayName.trim(), UserRole.STUDENT)
        return userRepository.create(user)
    }
}

