package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.NicheProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NicheProfileDao {
    @Query("SELECT * FROM niche_profiles ORDER BY updatedAt DESC")
    fun getAllNicheProfiles(): Flow<List<NicheProfileEntity>>

    @Query("SELECT * FROM niche_profiles WHERE id = :id")
    suspend fun getNicheProfileById(id: Long): NicheProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: NicheProfileEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(profiles: List<NicheProfileEntity>)

    @Update
    suspend fun update(profile: NicheProfileEntity)

    @Delete
    suspend fun delete(profile: NicheProfileEntity)

    @Query("SELECT COUNT(*) FROM niche_profiles")
    suspend fun getCount(): Int
}
