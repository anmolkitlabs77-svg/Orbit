package com.orbit.dashboard.apod.model

import com.google.gson.annotations.SerializedName

/**
 * One item from https://science.nasa.gov/wp-json/wp/v2/apod-basic
 *
 * Notes on the shape of this feed (it differs from api.nasa.gov/planetary/apod):
 *  - `url` / `permalink` point to the article page, NOT the image.
 *  - `hdurl` is the image (or a still for videos), but is sometimes a 48x48 thumbnail rendition.
 *  - `explanation`, `credit` and `copyright` contain HTML.
 *  - `basic_html` is the full legacy APOD page; its <IMG SRC> is the real image.
 */
data class picdayModel(
    val date: String,
    @SerializedName("post_id")
    val postId: Long? = null,
    val title: String? = null,
    val permalink: String? = null,
    @SerializedName("media_type")
    val mediaType: String? = null,
    val explanation: String? = null,
    val credit: String? = null,
    val copyright: String? = null,
    val alt: String? = null,
    val url: String? = null,
    val hdurl: String? = null,
    @SerializedName("basic_html")
    val basicHtml: String? = null,
    @SerializedName("basic_html_url")
    val basicHtmlUrl: String? = null
)
