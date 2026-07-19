package com.shieldteq.where.di

import android.content.Context
import com.shieldteq.where.data.repository.AuthRepositoryImpl
import com.shieldteq.where.domain.repository.AuthRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import net.openid.appauth.AuthorizationService
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    companion object {
        @Provides
        @Singleton
        fun provideAuthorizationService(@ApplicationContext context: Context): AuthorizationService {
            return AuthorizationService(context)
        }
    }
}
