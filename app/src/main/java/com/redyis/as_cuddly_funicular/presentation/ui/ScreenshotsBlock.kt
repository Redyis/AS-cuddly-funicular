package com.redyis.as_cuddly_funicular.presentation.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.redyis.as_cuddly_funicular.domain.model.ScreenshotItem

@Composable
fun ScreenshotsBlock(
    screenshots: List<ScreenshotItem>,
    onScreenshotClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (screenshots.isEmpty()) return

    Column(modifier = modifier) {
        Text(
            text = "Снимки экрана",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(screenshots) { index, screenshot ->
                Box(
                    modifier = Modifier
                        .width(130.dp)
                        .height(220.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { onScreenshotClick(index) },
                    contentAlignment = Alignment.Center
                ) {
                    when (screenshot) {
                        is ScreenshotItem.Resource -> {
                            Image(
                                painter = painterResource(id = screenshot.resId),
                                contentDescription = "Снимок экрана ${index + 1}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        is ScreenshotItem.Url -> {
                            Text(
                                text = "URL",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        is ScreenshotItem.Invalid -> {
                            Text(
                                text = "Ошибка",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
