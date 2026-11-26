package com.orbit.dashboard.events

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.orbit.R
import com.orbit.dashboard.events.viewModel.eventsVM
import com.orbit.network.room_space.entity.EventEntity
import com.orbit.other.BlurEffect
import com.orbit.other.helper
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.abs

@Composable
fun Events(navController: NavHostController) {

    val viewModel: eventsVM = hiltViewModel()
    val events by viewModel.events.collectAsState(initial = emptyList())

    val storms = events.filter { it.category == EventEntity.STORM }
    val wildfires = events.filter { it.category == EventEntity.WILDFIRE }
    val icebergs = events.filter { it.category == EventEntity.ICE }
    val others = events.filter { it.category == EventEntity.OTHER }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.Black)
    ) {
        if (events.isEmpty()) {
            CircularProgressIndicator(
                color = colorResource(R.color.app_blue),
                modifier = Modifier.align(Alignment.Center)
            )
        } else LazyColumn(
            modifier = Modifier.padding(10.dp)
        ) {
            item {
                Row {
                    CountCard(storms.size, "Storms", Color.Yellow)
                    CountCard(wildfires.size, "Wildfires", Color.Red)
                    CountCard(icebergs.size, "Icebergs", colorResource(R.color.ice_blue))
                }
            }

            eventSection("STORMS", storms)
            eventSection("WILDFIRES", wildfires)
            eventSection("ICEBERGS", icebergs)
            eventSection("OTHER EVENTS", others, hideWhenEmpty = true)
        }
        BlurEffect()
    }
}

private fun LazyListScope.eventSection(
    title: String,
    events: List<EventEntity>,
    hideWhenEmpty: Boolean = false
) {
    if (events.isEmpty() && hideWhenEmpty) return

    item(key = "header_$title") {
        Text(
            title,
            color = colorResource(R.color.text_blue),
            fontSize = 16.sp,
            modifier = Modifier.padding(top = 20.dp, bottom = 10.dp)
        )
    }

    if (events.isEmpty()) {
        item(key = "empty_$title") {
            Text(
                "No active events right now",
                color = colorResource(R.color.subtitle),
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }
    } else {
        items(items = events, key = { it.id }) { EventCard(it) }
    }
}

@Composable
private fun RowScope.CountCard(count: Int, label: String, countColor: Color) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = Modifier
            .weight(1f)
            .padding(end = 5.dp)
            .clip(shape)
            .background(color = colorResource(R.color.bg_black))
            .border(2.dp, color = colorResource(R.color.app_blue), shape = shape)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(horizontal = 10.dp, vertical = 15.dp)
                .fillMaxWidth()
        ) {
            Text(
                modifier = Modifier.padding(vertical = 4.dp),
                text = count.toString(),
                fontSize = 18.sp,
                color = countColor
            )
            Text(
                label,
                maxLines = 1,
                fontSize = 14.sp,
                color = colorResource(R.color.text2_blue)
            )
        }
    }
}

@Composable
private fun EventCard(event: EventEntity) {
    val thumbColors = when (event.category) {
        EventEntity.STORM -> listOf(colorResource(R.color.thumborder), colorResource(R.color.thumb2))
        EventEntity.WILDFIRE -> listOf(colorResource(R.color.thumb1), colorResource(R.color.thumb2))
        EventEntity.ICE -> listOf(colorResource(R.color.ice_blue), colorResource(R.color.thumb2))
        else -> listOf(colorResource(R.color.app_blue), colorResource(R.color.thumb2))
    }
    val icon = when (event.category) {
        EventEntity.STORM -> "\uD83C\uDF2A\uFE0F"
        EventEntity.WILDFIRE -> "🔥"
        EventEntity.ICE -> "🧊"
        else -> "🌍"
    }

    // Wildfires come with a readable place ("12 Miles SW from Monterey, VA");
    // everything else falls back to coordinates.
    val place = event.description.ifBlank { formatCoordinates(event.latitude, event.longitude) }
    val date = if (event.date.length >= 10) helper.formatDate(event.date.take(10)) else ""
    val subtitle = listOf(place, date).filter { it.isNotBlank() }.joinToString(" · ")

    Row(
        modifier = Modifier
            .padding(bottom = 10.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colorResource(R.color.cardbg))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.verticalGradient(thumbColors))
                .border(
                    1.dp,
                    colorResource(R.color.thumborder).copy(alpha = 0.5f),
                    RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(icon, fontSize = 24.sp)
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = event.title,
                color = colorResource(R.color.title),
                fontSize = 17.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = colorResource(R.color.subtitle),
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

//        StatusBadge(event.date)
    }
}

/** e.g. 38.31°N, 79.79°W */
private fun formatCoordinates(lat: Double?, lon: Double?): String {
    if (lat == null || lon == null) return ""
    val ns = if (lat >= 0) "N" else "S"
    val ew = if (lon >= 0) "E" else "W"
    return String.format(Locale.US, "%.2f°%s, %.2f°%s", abs(lat), ns, abs(lon), ew)
}

/**
 * Shows how recently NASA updated the event, coloured by freshness:
 * red = updated in the last 2 days, yellow = within a week, grey = quiet for longer.
 */
@Composable
private fun StatusBadge(isoDate: String) {
    val days = daysSince(isoDate)
    val text = when {
        days == null -> "Active"
        days <= 0 -> "Today"
        days == 1L -> "Yesterday"
        days < 7 -> "${days}d ago"
        days < 30 -> "${days / 7}w ago"
        else -> "${days / 30}mo ago"
    }
    when {
        days != null && days <= 2 -> BadgePill(
            text,
            colorResource(R.color.hazard),
            colorResource(R.color.hazardtext),
            colorResource(R.color.hazardtext)
        )
        days == null || days <= 7 -> BadgePill(
            text,
            colorResource(R.color.activebadge),
            colorResource(R.color.activebadgeborder),
            colorResource(R.color.activebadgetext)
        )
        else -> BadgePill(
            text,
            colorResource(R.color.cardbg),
            colorResource(R.color.footer),
            colorResource(R.color.subtitle)
        )
    }
}

/** Whole days between an ISO-8601 instant (e.g. 2026-11-21T23:15:00Z) and now; null if unparseable. */
private fun daysSince(isoDate: String): Long? = try {
    ChronoUnit.DAYS.between(Instant.parse(isoDate), Instant.now()).coerceAtLeast(0)
} catch (e: Exception) {
    null
}

@Composable
private fun BadgePill(text: String, bg: Color, border: Color, textColor: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(text = text, color = textColor, fontSize = 13.sp)
    }
}
