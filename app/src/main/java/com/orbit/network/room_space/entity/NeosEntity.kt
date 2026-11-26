package com.orbit.network.room_space.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "neos")
data class NeosEntity(

    // NASA's NEO id; several asteroids can share the same close-approach date.
    @PrimaryKey
    val id: String,
    val date: String,
    val title: String,
    val status: String,
    val isHazardous: Boolean,
    val isSentry: Boolean,
    val distance: String,
    val velocity: String,
    val diameter: String,
    val approachDate: String
    )
