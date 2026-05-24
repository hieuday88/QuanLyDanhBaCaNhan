package com.example.quanlydanhbacanhan.di

import android.app.Application
import androidx.room.Room
import com.example.quanlydanhbacanhan.data.local.AppDatabase
import com.example.quanlydanhbacanhan.data.repository.ContactRepository
import com.example.quanlydanhbacanhan.data.repository.ContactRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideContactDatabase(app: Application): AppDatabase {
        return Room.databaseBuilder(app, AppDatabase::class.java, "contact_db")
                .addMigrations(
                        AppDatabase.MIGRATION_1_2,
                        AppDatabase.MIGRATION_2_3,
                        AppDatabase.MIGRATION_3_4,
                        AppDatabase.MIGRATION_4_5
                )
                .build()
    }

    @Provides
    @Singleton
    fun provideContactRepository(db: AppDatabase): ContactRepository {
        return ContactRepositoryImpl(db.contactDao)
    }
}
