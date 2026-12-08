package com.mateju.routes

import com.mateju.model.ApiError
import com.mateju.model.LoginRequest
import com.mateju.model.RegisterRequest
import com.mateju.service.AuthService
import io.ktor.http.HttpStatusCode
import io.ktor.server.plugins.ContentTransformationException
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.authRoutes(authService: AuthService) {
    route("/api/v1/auth") {
        post("/register") {
            val request = try { call.receive<RegisterRequest>() } catch (_: ContentTransformationException) {
                call.respond(HttpStatusCode.BadRequest, ApiError("El cuerpo debe contener un JSON válido.")); return@post
            }
            if (!request.username.matches(Regex("[a-z0-9._-]{3,32}")) || request.displayName.trim().length !in 2..80 || request.password.length !in 8..72 || request.password.toByteArray(Charsets.UTF_8).size > 72) {
                call.respond(HttpStatusCode.BadRequest, ApiError("Usuario: 3 a 32 letras minúsculas, números o ._-; nombre: 2 a 80 caracteres; contraseña: 8 a 72 bytes.")); return@post
            }
            if (!authService.register(request)) { call.respond(HttpStatusCode.Conflict, ApiError("No se pudo crear la cuenta; el usuario podría estar ocupado.")); return@post }
            call.respond(HttpStatusCode.Created, mapOf("message" to "Cuenta creada. Ya puedes iniciar sesión."))
        }
        post("/login") {
            val request = try {
                call.receive<LoginRequest>()
            } catch (_: ContentTransformationException) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ApiError("El cuerpo debe contener un JSON válido."),
                )
                return@post
            }

            if (request.username.isBlank() || request.password.isBlank()) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ApiError("username y password son obligatorios."),
                )
                return@post
            }

            val response = authService.login(request)
            if (response == null) {
                call.respond(HttpStatusCode.Unauthorized, ApiError("Credenciales inválidas."))
                return@post
            }

            call.respond(HttpStatusCode.OK, response)
        }
    }
}

