package com.redyis.as_cuddly_funicular.data.repository

import com.redyis.as_cuddly_funicular.data.AppDetailsDao
import com.redyis.as_cuddly_funicular.data.AppDetailsEntity
import com.redyis.as_cuddly_funicular.data.mapper.AppMapper
import com.redyis.as_cuddly_funicular.domain.model.AppDetails
import com.redyis.as_cuddly_funicular.domain.repository.AppDetailsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AppDetailsRepositoryImpl @Inject constructor(
    private val appDetailsDao: AppDetailsDao,
    private val entityMapper: AppMapper
) : AppDetailsRepository {

    override fun observeAppDetails(id: String): Flow<AppDetails> {
        return appDetailsDao.getAppDetails(id)
            .map { entity -> entity?.let { entityMapper.toDomain(it) } ?: AppDetails(id = id, isInWishlist = false) }
    }

    override suspend fun toggleWishlist(id: String) {
        val currentEntity = appDetailsDao.getAppDetails(id).firstOrNull()
        if (currentEntity != null) {
            appDetailsDao.updateWishlistStatus(id, !currentEntity.isInWishlist)
        } else {
            appDetailsDao.insertAppDetails(
                AppDetailsEntity(
                    id = id,
                    name = "",
                    description = "",
                    category = "",
                    iconUrl = "",
                    isInWishlist = true
                )
            )
        }
    }
}