package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.SocialAccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SocialAccountDao {
    @Query("SELECT * FROM social_accounts ORDER BY createdAt DESC")
    fun getAllAccounts(): Flow<List<SocialAccountEntity>>

    @Query("SELECT * FROM social_accounts WHERE id = :id")
    suspend fun getAccountById(id: Long): SocialAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(account: SocialAccountEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(accounts: List<SocialAccountEntity>)

    @Update
    suspend fun update(account: SocialAccountEntity)

    @Delete
    suspend fun delete(account: SocialAccountEntity)

    @Query("SELECT COUNT(*) FROM social_accounts")
    suspend fun getCount(): Int
}
