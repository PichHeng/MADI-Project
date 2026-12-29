package com.example.college_life.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.college_life.domain.model.Course
import com.example.college_life.ui.components.CLifeBadge
import com.example.college_life.ui.components.CLifeCard

/**
 * Hero card for the class that is happening now / starts next.
 *
 * @param statusLabel e.g. "Happening now" or "Up next"
 * @param countdown   e.g. "Starts in 19 min"
 */
@Composable
fun TodayClassCard(
    course: Course,
    statusLabel: String,
    countdown: String,
    modifier: Modifier = Modifier
) {
    val onPrimary = MaterialTheme.colorScheme.onPrimary

    CLifeCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = onPrimary,
        borderColor = null
    ) {
        Column(modifier = Modifier.padding(22.dp)) {

            CLifeBadge(
                text = statusLabel,
                containerColor = onPrimary.copy(alpha = 0.16f),
                contentColor = onPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = course.name,
                style = MaterialTheme.typography.headlineMedium,
                color = onPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${course.timeRange} • ${course.room}",
                style = MaterialTheme.typography.bodyMedium,
                color = onPrimary.copy(alpha = 0.85f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = onPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = countdown,
                    style = MaterialTheme.typography.labelLarge,
                    color = onPrimary
                )
            }
        }
    }
}

/** Shown when there is no class left today. */
@Composable
fun NoClassCard(
    title: String,
    message: String,
    modifier: Modifier = Modifier
) {
    CLifeCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        borderColor = null
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}
