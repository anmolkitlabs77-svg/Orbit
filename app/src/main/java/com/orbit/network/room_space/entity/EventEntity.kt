package com.orbit.network.room_space.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity("events")
data class EventEntity(

    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    /** One of [EventEntity.STORM], [EventEntity.WILDFIRE], [EventEntity.ICE], [EventEntity.OTHER]. */
    val category: String,
    val categoryTitle: String,
    /** Date of the most recent observation, ISO-8601 (e.g. 2026-11-21T23:15:00Z). */
    val date: String,
    val latitude: Double?,
    val longitude: Double?,
    val link: String,
) {
    companion object {
        const val STORM = "storm"
        const val WILDFIRE = "wildfire"
        const val ICE = "ice"
        const val OTHER = "other"
    }
}
