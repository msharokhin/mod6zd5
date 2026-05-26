package com.example.module6task4.domain.repository

import com.example.module6task4.domain.model.Laureate
import com.example.module6task4.domain.model.NobelPrize

interface PrizeRepository {
    suspend fun getAllPrizes(): List<NobelPrize>
    suspend fun getPrize(year: Int, category: String): NobelPrize?
    suspend fun getLaureates(year: Int, category: String): List<Laureate>?
}