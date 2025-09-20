package com.example.miammiam6.di

import android.content.Context
import com.example.miammiam6.data.AppDatabase
import com.example.miammiam6.repository.InventoryRepository
import com.example.miammiam6.repository.ShoppingRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
  @Provides @Singleton fun provideDb(@ApplicationContext ctx: Context) = AppDatabase.get(ctx)
  @Provides @Singleton fun provideInventoryRepo(db: AppDatabase) = InventoryRepository(db.itemDao())
  @Provides @Singleton fun provideShoppingRepo(db: AppDatabase) = ShoppingRepository(db.shoppingDao())
}
