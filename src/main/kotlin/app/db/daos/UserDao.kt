
package com.mashiverse.app.db.daos

import com.mashiverse.app.db.PostgresManager
import com.mashiverse.app.db.entities.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.Connection
import java.sql.SQLException

class UserDao {

    private fun getConnection(): Connection = PostgresManager.dataSource().connection
    private val queries by lazy { Queries() }

    init {
        getConnection().use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeUpdate(queries.createTable)
            }
        }
    }

    // --------------------------------------------------
    // Create / Update
    // --------------------------------------------------

    suspend fun connectWallet(user: User) = withContext(Dispatchers.IO) {
        getConnection().use { conn ->
            try {
                conn.prepareStatement(queries.upsertUserWallet).use { stmt ->
                    stmt.setLong(1, user.id)
                    stmt.setString(2, user.wallet)
                    stmt.executeUpdate()
                }
            } catch (e: SQLException) {
                if (e.sqlState == "23505") {
                    throw IllegalArgumentException(
                        "Wallet address '${user.wallet}' is already registered.",
                        e
                    )
                }
                throw e
            }
        }
    }

    suspend fun connectWallet(userId: Long, wallet: String) =
        connectWallet(User(userId, wallet))

    // --------------------------------------------------
    // Delete
    // --------------------------------------------------

    suspend fun disconnectWallet(userId: Long) =
        withContext(Dispatchers.IO) {
            getConnection().use { conn ->
                conn.prepareStatement(queries.deleteUser).use { stmt ->
                    stmt.setLong(1, userId)
                    stmt.executeUpdate()
                }
            }
        }

    // --------------------------------------------------
    // Read
    // --------------------------------------------------

    suspend fun getUser(userId: Long): User? =
        withContext(Dispatchers.IO) {
            getConnection().use { conn ->
                conn.prepareStatement(queries.selectUserById).use { stmt ->
                    stmt.setLong(1, userId)

                    stmt.executeQuery().use { rs ->
                        if (rs.next()) {
                            User(
                                id = rs.getLong("id"),
                                wallet = rs.getString("wallet")
                            )
                        } else {
                            null
                        }
                    }
                }
            }
        }

    suspend fun getUserByWallet(wallet: String): User? =
        withContext(Dispatchers.IO) {
            getConnection().use { conn ->
                conn.prepareStatement(queries.selectUserByWallet).use { stmt ->
                    stmt.setString(1, wallet)

                    stmt.executeQuery().use { rs ->
                        if (rs.next()) {
                            User(
                                id = rs.getLong("id"),
                                wallet = rs.getString("wallet")
                            )
                        } else {
                            null
                        }
                    }
                }
            }
        }

    suspend fun getWallet(userId: Long): String? =
        getUser(userId)?.wallet

    suspend fun getIdByWallet(wallet: String): Long? =
        getUserByWallet(wallet)?.id

    // --------------------------------------------------
    // Existence
    // --------------------------------------------------

    suspend fun isExist(wallet: String): Boolean =
        withContext(Dispatchers.IO) {
            getConnection().use { conn ->
                conn.prepareStatement(queries.checkWalletExists).use { stmt ->
                    stmt.setString(1, wallet)

                    stmt.executeQuery().use { rs ->
                        rs.next()
                    }
                }
            }
        }

    suspend fun existsById(userId: Long): Boolean =
        withContext(Dispatchers.IO) {
            getConnection().use { conn ->
                conn.prepareStatement(queries.checkUserExists).use { stmt ->
                    stmt.setLong(1, userId)

                    stmt.executeQuery().use { rs ->
                        rs.next()
                    }
                }
            }
        }

    // --------------------------------------------------
    // SQL Queries
    // --------------------------------------------------

    private class Queries {

        val createTable = """
            CREATE TABLE IF NOT EXISTS users (
                id BIGINT PRIMARY KEY,
                wallet VARCHAR(128) NOT NULL UNIQUE,
                reaction_count INT NOT NULL DEFAULT 0
            )
        """.trimIndent()

        val upsertUserWallet = """
            INSERT INTO users (id, wallet)
            VALUES (?, ?)
            ON CONFLICT (id)
            DO UPDATE SET wallet = EXCLUDED.wallet
        """.trimIndent()

        val deleteUser =
            "DELETE FROM users WHERE id = ?"

        val selectUserById = """
            SELECT id, wallet
            FROM users
            WHERE id = ?
        """.trimIndent()

        val selectUserByWallet = """
            SELECT id, wallet
            FROM users
            WHERE wallet = ?
        """.trimIndent()

        val checkWalletExists =
            "SELECT 1 FROM users WHERE wallet = ? LIMIT 1"

        val checkUserExists =
            "SELECT 1 FROM users WHERE id = ? LIMIT 1"
    }
}
