package com.example.planerpodryzaliczenie.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.planerpodryzaliczenie.domain.model.City
import com.example.planerpodryzaliczenie.domain.model.PlaceCategory

private fun cityOrNull(label: String): City? = City.entries.firstOrNull { it.label == label }

fun cityGradient(destination: String): Brush {
    val colors = when (cityOrNull(destination)) {
        City.WROCLAW -> listOf(Color(0xFF0B5CD5), Color(0xFF3FA2F7))
        City.PARYZ -> listOf(Color(0xFF3A2F9E), Color(0xFFD9578A))
        City.DREZNO -> listOf(Color(0xFF0B6E7A), Color(0xFF35B6A8))
        City.GORLITZ -> listOf(Color(0xFF2E6B2F), Color(0xFF7CB342))
        City.PRAGA -> listOf(Color(0xFFB3401C), Color(0xFFF2A03D))
        null -> listOf(Color(0xFF243B6B), Color(0xFF0B5CD5))
    }
    return Brush.linearGradient(colors)
}

fun cityFlag(destination: String): String = when (cityOrNull(destination)) {
    City.WROCLAW -> "🇵🇱"
    City.PARYZ -> "🇫🇷"
    City.DREZNO, City.GORLITZ -> "🇩🇪"
    City.PRAGA -> "🇨🇿"
    null -> "🌍"
}

val PlaceCategory.emoji: String
    get() = when (this) {
        PlaceCategory.ZABYTEK -> "🏛️"
        PlaceCategory.MUZEUM -> "🖼️"
        PlaceCategory.PARK -> "🌳"
        PlaceCategory.JEDZENIE -> "🍽️"
        PlaceCategory.NOCLEG -> "🛏️"
        PlaceCategory.TRANSPORT -> "🚆"
        PlaceCategory.INNE -> "📍"
    }

fun categoryColor(category: PlaceCategory): Color = when (category) {
    PlaceCategory.ZABYTEK -> Color(0xFF0B5CD5)
    PlaceCategory.MUZEUM -> Color(0xFF7B4BC4)
    PlaceCategory.PARK -> Color(0xFF2E8B57)
    PlaceCategory.JEDZENIE -> Color(0xFFE8890C)
    PlaceCategory.NOCLEG -> Color(0xFFC2185B)
    PlaceCategory.TRANSPORT -> Color(0xFF9A7B0A)
    PlaceCategory.INNE -> Color(0xFF607D8B)
}

@Composable
fun EmojiBadge(
    emoji: String,
    background: Color,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    Surface(
        shape = RoundedCornerShape(size / 3),
        color = background,
        modifier = modifier.size(size).clearAndSetSemantics { }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(emoji, fontSize = (size.value * 0.5f).sp)
        }
    }
}

@Composable
fun StatusChip(text: String, modifier: Modifier = Modifier) {
    Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.22f),
        contentColor = Color.White,
        modifier = modifier
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun EmptyState(
    emoji: String,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(112.dp).clearAndSetSemantics { }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(emoji, fontSize = 52.sp)
            }
        }
        Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (action != null) {
            Spacer(Modifier.height(4.dp))
            action()
        }
    }
}
