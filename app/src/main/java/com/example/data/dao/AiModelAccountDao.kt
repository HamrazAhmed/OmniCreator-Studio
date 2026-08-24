package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.AiModelAccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AiModelAccountDao {
    @Query("SELECT * FROM ai_model_accounts ORDER BY createdAt DESC")
    fun getAllAiAccounts(): Flow<List<AiModelAccountEntity>>

    @Query("SELECT * FROM ai_model_accounts WHERE id = :id")
    suspend fun getAiAccountById(id: Long): AiModelAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(account: AiModelAccountEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(accounts: List<AiModelAccountEntity>)

    @Update
    suspend fun update(account: AiModelAccountEntity)

    @Delete
    suspend fun delete(account: AiModelAccountEntity)

    @Query("SELECT COUNT(*) FROM ai_model_accounts")
    suspend fun getCount(): Int
}
