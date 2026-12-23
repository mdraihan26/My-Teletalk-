package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TeletalkDao {
    @Query("SELECT * FROM user_accounts WHERE userId = :userId LIMIT 1")
    fun observeAccount(userId: String): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_accounts WHERE userId = :userId LIMIT 1")
    suspend fun getAccountById(userId: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE phoneNumber = :phoneNumber LIMIT 1")
    suspend fun getAccountByPhone(phoneNumber: String): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccount(account: UserAccountEntity)

    @Query(
        """
        UPDATE user_accounts
        SET displayName = :displayName,
            phoneNumber = :phoneNumber,
            email = :email,
            gender = :gender,
            birthday = :birthday,
            address = :address,
            updatedAtMillis = :updatedAtMillis
        WHERE userId = :userId
        """
    )
    suspend fun updateProfile(
        userId: String,
        displayName: String,
        phoneNumber: String,
        email: String,
        gender: String,
        birthday: String,
        address: String,
        updatedAtMillis: Long
    )

    @Query("UPDATE user_accounts SET languageCode = :languageCode, updatedAtMillis = :updatedAtMillis WHERE userId = :userId")
    suspend fun updateLanguage(userId: String, languageCode: String, updatedAtMillis: Long)

    @Query("UPDATE user_accounts SET passwordHash = :passwordHash, updatedAtMillis = :updatedAtMillis WHERE phoneNumber = :phoneNumber")
    suspend fun updatePasswordByPhone(phoneNumber: String, passwordHash: String, updatedAtMillis: Long): Int

    @Query(
        """
        UPDATE user_accounts
        SET balance = :balance,
            dataMb = :dataMb,
            minutes = :minutes,
            smsCount = :smsCount,
            telePoints = :telePoints,
            updatedAtMillis = :updatedAtMillis
        WHERE userId = :userId
        """
    )
    suspend fun updateBalances(
        userId: String,
        balance: Double,
        dataMb: Double,
        minutes: Double,
        smsCount: Long,
        telePoints: Long,
        updatedAtMillis: Long
    )

    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY createdAtMillis DESC LIMIT 100")
    fun observeTransactions(userId: String): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE userId = :userId AND id = :transactionId")
    suspend fun deleteTransaction(userId: String, transactionId: String)

    @Query("SELECT * FROM active_packs WHERE userId = :userId ORDER BY activatedAtMillis DESC LIMIT 50")
    fun observeActivePacks(userId: String): Flow<List<ActivePackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivePack(pack: ActivePackEntity)

    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY createdAtMillis DESC LIMIT 50")
    fun observeNotifications(userId: String): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET seen = 1 WHERE userId = :userId AND id = :notificationId")
    suspend fun markNotificationSeen(userId: String, notificationId: String)

    @Query("DELETE FROM notifications WHERE userId = :userId AND id = :notificationId")
    suspend fun deleteNotification(userId: String, notificationId: String)
}
