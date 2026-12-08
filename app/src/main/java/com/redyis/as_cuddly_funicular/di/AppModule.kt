package com.redyis.as_cuddly_funicular.di

import android.content.Context
import androidx.room.Room
import com.redyis.as_cuddly_funicular.data.AppDetailsDao
import com.redyis.as_cuddly_funicular.data.api.CatalogApi
import com.redyis.as_cuddly_funicular.data.repository.AppDetailsRepositoryImpl
import com.redyis.as_cuddly_funicular.data.repository.AppRepositoryImpl
import com.redyis.as_cuddly_funicular.data.room.AppDatabase
import com.redyis.as_cuddly_funicular.domain.repository.AppDetailsRepository
import com.redyis.as_cuddly_funicular.domain.repository.AppRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindAppRepository(
        impl: AppRepositoryImpl
    ): AppRepository

    @Binds
    @Singleton
    abstract fun bindAppDetailsRepository(
        impl: AppDetailsRepositoryImpl
    ): AppDetailsRepository

    companion object {
        private const val BASE_URL = "http://185.103.109.134/"

        @Provides
        @Singleton
        fun provideRetrofit(): Retrofit {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }

        @Provides
        @Singleton
        fun provideCatalogApi(retrofit: Retrofit): CatalogApi {
            return retrofit.create(CatalogApi::class.java)
        }

        @Provides
        @Singleton
        fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "app_database"
            ).fallbackToDestructiveMigration().build()
        }

        @Provides
        fun provideAppDetailsDao(database: AppDatabase): AppDetailsDao {
            return database.appDetailsDao()
        }
    }
}
