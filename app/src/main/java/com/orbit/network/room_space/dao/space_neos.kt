package com.orbit.network.room_space.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.orbit.network.room_space.entity.NeosEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NeosDao {

    @Upsert
    fun insert(noes : NeosEntity)

    @Query("SELECT * FROM neos ORDER BY date ASC, approachDate ASC")
    fun getAllNeos(): Flow<List<NeosEntity>>

    /** Drops approaches that are already in the past so the table doesn't grow forever. */
    @Query("DELETE FROM neos WHERE date < :date")
    fun deleteBefore(date: String)

}
