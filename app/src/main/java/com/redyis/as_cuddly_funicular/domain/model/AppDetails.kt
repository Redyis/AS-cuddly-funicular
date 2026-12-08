package com.redyis.as_cuddly_funicular.domain.model

data class AppDetails(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val category: String = "",
    val iconUrl: String = "",
    val isInWishlist: Boolean = false
)