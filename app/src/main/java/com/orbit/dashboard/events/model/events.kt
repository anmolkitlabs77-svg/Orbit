package com.orbit.dashboard.events.model

// Response of https://eonet.gsfc.nasa.gov/api/v2.1/events
// Gson can leave any of these null when a field is missing, so the optional ones are nullable.
data class Events(
    val title: String?,
    val description: String?,
    val link: String?,
    val events: List<Event>?,
)

data class Event(
    val id: String,
    val title: String?,
    val description: String?,
    val link: String?,
    val categories: List<Category>?,
    val sources: List<Source>?,
    val geometries: List<Geometry>?,
)

data class Category(
    val id: Long,
    val title: String?,
)

data class Source(
    val id: String?,
    val url: String?,
)

data class Geometry(
    val date: String?,
    val type: String?,
    // GeoJSON order: [longitude, latitude]
    val coordinates: List<Double>?,
)
