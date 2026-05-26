package com.example.module6task4.data.repository

import com.example.module6task4.data.database.PrizesTable
import com.example.module6task4.data.database.UserPrizesTable
import com.example.module6task4.data.database.UsersTable
import com.example.module6task4.domain.model.NobelPrize
import com.example.module6task4.domain.repository.UserRepository
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import java.time.Instant

class UserRepositoryImpl : UserRepository {

    override suspend fun findByUsername(username: String) = newSuspendedTransaction {
        UsersTable.selectAll()
            .where { UsersTable.username eq username }
            .firstOrNull()
            ?.let {
                Triple(
                    it[UsersTable.id],
                    it[UsersTable.username],
                    it[UsersTable.passwordHash]
                )
            }
    }

    override suspend fun getFavoritePrizes(userId: Int): List<NobelPrize> =
        newSuspendedTransaction {
            (UserPrizesTable innerJoin PrizesTable)
                .selectAll()
                .where { UserPrizesTable.userId eq userId }
                .map { row ->
                    NobelPrize(
                        year      = row[PrizesTable.awardYear],
                        category  = row[PrizesTable.category],
                        laureates = emptyList()
                    )
                }
        }

    override suspend fun addFavoritePrize(userId: Int, prizeId: Int) =
        newSuspendedTransaction {
            val exists = UserPrizesTable.selectAll()
                .where {
                    (UserPrizesTable.userId eq userId) and
                            (UserPrizesTable.prizeId eq prizeId)
                }.count() > 0

            if (!exists) {
                UserPrizesTable.insert {
                    it[UserPrizesTable.userId]  = userId
                    it[UserPrizesTable.prizeId] = prizeId
                    it[addedAt]                 = Instant.now()
                }
            }
        }

    override suspend fun removeFavoritePrize(userId: Int, prizeId: Int) =
        newSuspendedTransaction {
            UserPrizesTable.deleteWhere {
                (UserPrizesTable.userId eq userId) and
                        (UserPrizesTable.prizeId eq prizeId)
            }
            Unit
        }
}