package com.example.college_life.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Big serif page title + short subtitle. */
@Composable
fun CLifeScreenHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    /** Optional pill under the subtitle, e.g. "Year 3 · Semester 1". */
    tag: String? = null
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (tag != null) {
            Spacer(modifier = Modifier.height(10.dp))
            CLifeBadge(text = tag)
        }
    }
}
