package com.example.module6task4.routing.user

import com.example.module6task4.data.repository.UserRepositoryImpl
import com.example.module6task4.models.dto.toResponse
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.userRoutes() {
    val userRepo = UserRepositoryImpl()

    routing {
        authenticate("auth-jwt") {

            // GET /users/me — профиль
            get("/users/me") {
                val principal = call.principal<JWTPrincipal>()
                val username  = principal?.payload?.getClaim("username")?.asString()
                call.respond(HttpStatusCode.OK, mapOf("username" to username))
            }

            // GET /users/me/prizes — избранные премии
            get("/users/me/prizes") {
                val principal = call.principal<JWTPrincipal>()
                val username  = principal?.payload?.getClaim("username")?.asString() ?: ""
                val user      = userRepo.findByUsername(username)
                if (user == null) {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Пользователь не найден"))
                    return@get
                }
                val prizes = userRepo.getFavoritePrizes(user.first)
                call.respond(HttpStatusCode.OK, prizes.map { it.toResponse() })
            }

            // POST /users/me/prizes/{prizeId} — добавить в избранное
            post("/users/me/prizes/{prizeId}") {
                val principal = call.principal<JWTPrincipal>()
                val username  = principal?.payload?.getClaim("username")?.asString() ?: ""
                val prizeId   = call.parameters["prizeId"]?.toIntOrNull()
                    ?: return@post call.respond(HttpStatusCode.BadRequest,
                        mapOf("error" to "Неверный ID премии"))

                val user = userRepo.findByUsername(username)
                if (user == null) {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Пользователь не найден"))
                    return@post
                }
                userRepo.addFavoritePrize(user.first, prizeId)
                call.respond(HttpStatusCode.OK, mapOf("message" to "Премия добавлена в избранное"))
            }

            // DELETE /users/me/prizes/{prizeId} — удалить из избранного
            delete("/users/me/prizes/{prizeId}") {
                val principal = call.principal<JWTPrincipal>()
                val username  = principal?.payload?.getClaim("username")?.asString() ?: ""
                val prizeId   = call.parameters["prizeId"]?.toIntOrNull()
                    ?: return@delete call.respond(HttpStatusCode.BadRequest,
                        mapOf("error" to "Неверный ID премии"))

                val user = userRepo.findByUsername(username)
                if (user == null) {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Пользователь не найден"))
                    return@delete
                }
                userRepo.removeFavoritePrize(user.first, prizeId)
                call.respond(HttpStatusCode.OK, mapOf("message" to "Премия удалена из избранного"))
            }
        }
    }
}