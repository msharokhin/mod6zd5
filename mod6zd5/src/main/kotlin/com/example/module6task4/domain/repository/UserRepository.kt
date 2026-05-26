package com.example.module6task4.domain.repository

import com.example.module6task4.domain.model.NobelPrize

interface UserRepository {
    suspend fun findByUsername(username: String): Triple<Int, String, String>?
    suspend fun getFavoritePrizes(userId: Int): List<NobelPrize>
    suspend fun addFavoritePrize(userId: Int, prizeId: Int)
    suspend fun removeFavoritePrize(userId: Int, prizeId: Int)
}