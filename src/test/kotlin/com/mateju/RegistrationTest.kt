package com.mateju

import com.mateju.model.LoginRequest
import com.mateju.model.RegisterRequest
import com.mateju.model.StoredUser
import com.mateju.model.UserRole
import com.mateju.repository.UserRepository
import com.mateju.service.AuthService
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RegistrationTest {
    @Test fun registrationHashesPasswordAndCreatesOnlyStudents() {
        val users = mutableMapOf<String, StoredUser>()
        val repository = object : UserRepository {
            override fun findByUsername(username: String) = users[username]
            override fun create(user: StoredUser): Boolean = if (users.containsKey(user.username)) false else { users[user.username] = user; true }
        }
        val service = AuthService(repository)
        val request = RegisterRequest("nueva", "clave-segura-123", "Nueva Persona")
        assertTrue(service.register(request))
        assertNotEquals(request.password, users["nueva"]?.password)
        assertEquals(UserRole.STUDENT, service.login(LoginRequest("nueva", request.password))?.role)
        assertNull(service.login(LoginRequest("nueva", "incorrecta")))
        assertFalse(service.register(request))
    }
}
