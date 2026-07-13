package com.sgdev.argenticommercemobile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sgdev.argenticommercemobile.ui.theme.ArgentiBg
import com.sgdev.argenticommercemobile.ui.theme.ArgentiBrand
import com.sgdev.argenticommercemobile.ui.theme.ArgentiBrand2
import com.sgdev.argenticommercemobile.ui.theme.ArgentiBrand3
import com.sgdev.argenticommercemobile.ui.theme.ArgentiDanger
import com.sgdev.argenticommercemobile.ui.theme.ArgentiLine
import com.sgdev.argenticommercemobile.ui.theme.ArgentiMuted
import com.sgdev.argenticommercemobile.ui.theme.ArgentiPanel
import com.sgdev.argenticommercemobile.ui.theme.ArgentiSuccess

@Composable
fun ArgentiBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFF4F9FF), ArgentiBg, Color(0xFFEDF5FF)),
                ),
            ),
    ) {
        Box(
            modifier = Modifier
                .size(250.dp)
                .align(Alignment.TopStart)
                .offset(x = (-70).dp, y = (-70).dp)
                .clip(CircleShape)
                .background(ArgentiBrand2.copy(alpha = 0.22f)),
        )
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.TopEnd)
                .offset(x = 90.dp, y = (-90).dp)
                .clip(CircleShape)
                .background(ArgentiBrand.copy(alpha = 0.2f)),
        )
        content()
    }
}

@Composable
fun ArgentiCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier
            .border(width = 1.dp, color = ArgentiLine, shape = RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ArgentiPanel),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
fun BrandWordmark(modifier: Modifier = Modifier, large: Boolean = false) {
    val iconSize = if (large) 72.dp else 40.dp
    val textSize = if (large) 34.sp else 24.sp

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .clip(CircleShape)
                .background(brush = Brush.linearGradient(listOf(ArgentiBrand3, ArgentiBrand, ArgentiBrand2))),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "A",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (large) 34.sp else 20.sp,
            )
        }

        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = ArgentiBrand, fontWeight = FontWeight.Bold)) {
                    append("Argenti")
                }
                withStyle(SpanStyle(color = Color(0xFF3D4451), fontWeight = FontWeight.Bold)) {
                    append("Commerce")
                }
            },
            fontSize = textSize,
            lineHeight = textSize,
        )
    }
}

@Composable
fun StatusLine(error: String?, message: String?) {
    if (error != null) {
        Text(text = error, color = ArgentiDanger, style = MaterialTheme.typography.bodyMedium)
    }
    if (message != null) {
        Text(text = message, color = ArgentiSuccess, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun Pill(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(color = Color(0xFFEAF4FF))
            .border(width = 1.dp, color = Color(0xFF9EC4E8), shape = RoundedCornerShape(999.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(
            text = text,
            color = Color(0xFF1D568A),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
fun SectionSubtitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = ArgentiMuted,
    )
}
