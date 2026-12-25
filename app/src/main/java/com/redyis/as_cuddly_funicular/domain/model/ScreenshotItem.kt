package com.redyis.as_cuddly_funicular.domain.model

import androidx.annotation.DrawableRes

sealed interface ScreenshotItem {
    data class Resource(@param:DrawableRes val resId: Int) : ScreenshotItem
    data class Url(val url: String) : ScreenshotItem
    data object Invalid : ScreenshotItem
}
