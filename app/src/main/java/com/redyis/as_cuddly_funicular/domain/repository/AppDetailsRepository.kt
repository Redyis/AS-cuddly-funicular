package com.redyis.as_cuddly_funicular.domain.repository

import com.redyis.as_cuddly_funicular.domain.model.AppDetails
import kotlinx.coroutines.flow.Flow

interface AppDetailsRepository {
    fun observeAppDetails(id: String): Flow<AppDetails>
    suspend fun toggleWishlist(id: String)
}