package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.ScriptProjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScriptProjectDao {
    @Query("SELECT * FROM script_projects ORDER BY updatedAt DESC")
    fun getAllScripts(): Flow<List<ScriptProjectEntity>>

    @Query("SELECT * FROM script_projects WHERE aiModelAccountId = :aiAccountId ORDER BY updatedAt DESC")
    fun getScriptsByAiAccount(aiAccountId: Long): Flow<List<ScriptProjectEntity>>

    @Query("SELECT * FROM script_projects WHERE targetSocialAccountId = :socialAccountId ORDER BY updatedAt DESC")
    fun getScriptsBySocialAccount(socialAccountId: Long): Flow<List<ScriptProjectEntity>>

    @Query("SELECT * FROM script_projects WHERE id = :id")
    suspend fun getScriptById(id: Long): ScriptProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(script: ScriptProjectEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(scripts: List<ScriptProjectEntity>)

    @Update
    suspend fun update(script: ScriptProjectEntity)

    @Delete
    suspend fun delete(script: ScriptProjectEntity)

    @Query("SELECT COUNT(*) FROM script_projects")
    suspend fun getCount(): Int
}
