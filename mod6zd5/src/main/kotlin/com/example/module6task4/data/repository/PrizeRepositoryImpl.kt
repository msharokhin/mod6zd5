package com.example.module6task4.data.repository

import com.example.module6task4.data.database.LaureatesTable
import com.example.module6task4.data.database.PrizesTable
import com.example.module6task4.domain.model.Laureate
import com.example.module6task4.domain.model.NobelPrize
import com.example.module6task4.domain.repository.PrizeRepository
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

class PrizeRepositoryImpl : PrizeRepository {

    override suspend fun getAllPrizes(): List<NobelPrize> = newSuspendedTransaction {
        PrizesTable.selectAll().map { prizeRow ->
            val laureates = LaureatesTable
                .selectAll()
                .where { LaureatesTable.prizeId eq prizeRow[PrizesTable.id] }
                .map { it.toLaureate() }
            prizeRow.toPrize(laureates)
        }
    }

    override suspend fun getPrize(year: Int, category: String): NobelPrize? =
        newSuspendedTransaction {
            PrizesTable.selectAll()
                .where {
                    (PrizesTable.awardYear eq year) and
                            (PrizesTable.category.lowerCase() eq category.lowercase())
                }
                .firstOrNull()
                ?.let { prizeRow ->
                    val laureates = LaureatesTable
                        .selectAll()
                        .where { LaureatesTable.prizeId eq prizeRow[PrizesTable.id] }
                        .map { it.toLaureate() }
                    prizeRow.toPrize(laureates)
                }
        }

    override suspend fun getLaureates(year: Int, category: String): List<Laureate>? =
        getPrize(year, category)?.laureates

    // Маппинг строки БД → доменная модель
    private fun ResultRow.toPrize(laureates: List<Laureate>) = NobelPrize(
        year      = this[PrizesTable.awardYear],
        category  = this[PrizesTable.category],
        laureates = laureates
    )

    private fun ResultRow.toLaureate() = Laureate(
        id           = this[LaureatesTable.id].toString(),
        fullName     = this[LaureatesTable.fullName],
        motivation   = this[LaureatesTable.motivation] ?: "",
        share        = this[LaureatesTable.portion].toIntOrNull() ?: 1,
        birthCountry = null,
        birthDate    = null
    )
}