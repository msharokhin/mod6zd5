package com.example.module6task4.data.database

import com.example.module6task4.data.datasource.NobelPrizeDataSource
import com.example.module6task4.domain.model.NobelPrize // Убедись, что импортировал модели
import com.example.module6task4.domain.model.Laureate
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import at.favre.lib.crypto.bcrypt.BCrypt
import java.time.Instant

object DatabaseFactory {

    fun init(jdbcUrl: String, user: String, password: String) {
        val config = HikariConfig().apply {
            this.jdbcUrl         = jdbcUrl
            driverClassName      = "org.postgresql.Driver"
            username             = user
            this.password        = password
            maximumPoolSize      = 10
            addDataSourceProperty("sslmode", "require")
        }

        val dataSource = HikariDataSource(config)
        Database.connect(dataSource)

        transaction {
            SchemaUtils.create(
                UsersTable,
                PrizesTable,
                LaureatesTable,
                UserPrizesTable
            )
        }
        seedAdmin()
    }

    private fun seedAdmin() {
        transaction {
            // 1. Проверка админа
            val adminExists = UsersTable
                .selectAll()
                .where { UsersTable.username eq "admin" }
                .count() > 0

            if (!adminExists) {
                UsersTable.insert {
                    it[username]     = "admin"
                    it[passwordHash] = BCrypt.withDefaults().hashToString(12, "123".toCharArray())
                    it[role]         = "admin"
                }
            }

            // 2. Наполнение данными
            if (PrizesTable.selectAll().count() == 0L) {
                // Если getPrizes() подчеркнуто красным, проверь NobelPrizeDataSource.
                // Возможно, там просто поле val prizes, а не функция.
                val prizesData: List<NobelPrize> = NobelPrizeDataSource.prizes

                prizesData.forEach { prize: NobelPrize ->
                    val insertedPrizeId = PrizesTable.insert {
                        it[PrizesTable.awardYear] = prize.year.toInt()
                        // Явное указание PrizesTable.category решает проблему с CharCategory
                        it[PrizesTable.category]  = prize.category
                    }[PrizesTable.id]

                    prize.laureates.forEach { laureate: Laureate ->
                        LaureatesTable.insert {
                            it[LaureatesTable.prizeId]    = insertedPrizeId
                            it[LaureatesTable.fullName]   = laureate.fullName

                            // Мапим твой share (Int) в колонку portion (String)
                            it[LaureatesTable.portion]    = laureate.share.toString()

                            it[LaureatesTable.motivation] = laureate.motivation

                            // Так как в твоей модели нет portraitUrl, записываем null
                            // (в таблице это поле помечено как .nullable())
                            it[LaureatesTable.portraitUrl] = null
                        }
                    }
                }
            }
        }
    }
}