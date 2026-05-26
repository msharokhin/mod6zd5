package com.example.module6task4.presentation.auth

import at.favre.lib.crypto.bcrypt.BCrypt
import com.example.module6task4.data.repository.UserRepositoryImpl
import com.example.module6task4.exception.AppException
import com.example.module6task4.models.dto.LoginRequest
import com.example.module6task4.models.dto.LoginResponse
import com.example.module6task4.security.JwtConfig
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

suspend fun RoutingContext.handleLogin() {
    val request  = call.receive<LoginRequest>()
    val userRepo = UserRepositoryImpl()

    val user = userRepo.findByUsername(request.username)
        ?: throw AppException.UnauthorizedException("Неверный логин или пароль")

    val passwordMatch = BCrypt.verifyer()
        .verify(request.password.toCharArray(), user.third)
        .verified

    if (!passwordMatch) throw AppException.UnauthorizedException("Неверный логин или пароль")

    val token = JwtConfig.generateToken(request.username)
    call.respond(HttpStatusCode.OK, LoginResponse(token = token))
}