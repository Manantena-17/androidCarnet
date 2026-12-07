package com.example.tp3.di

import android.content.Context
import androidx.room.Room
import com.example.tp3.data.AppDatabase
import com.example.tp3.data.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    // Crée la base SQLite "carnet.db" une seule fois pour toute l'application
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "carnet.db").build()

    // Fournit le DAO à partir de la base (utilisé par le Repository)
    @Provides
    fun provideTransactionDao(db: AppDatabase): TransactionDao = db.transactionDao()
}