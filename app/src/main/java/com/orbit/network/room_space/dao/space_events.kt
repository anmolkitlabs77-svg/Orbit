package com.orbit.network.room_space.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.orbit.network.room_space.entity.EventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {

    @Upsert
    fun insert(event: EventEntity)

    @Query("SELECT * FROM events ORDER BY date DESC")
    fun getAllEvents(): Flow<List<EventEntity>>

    /** Removes events that are no longer open (not in the latest response). */
    @Query("DELETE FROM events WHERE id NOT IN (:ids)")
    fun deleteNotIn(ids: List<String>)

}
