package com.raastaable.core.data.di

import com.raastaable.core.common.ClockProvider
import com.raastaable.core.common.SystemClockProvider
import com.raastaable.core.data.repository.AuthRepositoryImpl
import com.raastaable.core.data.repository.ConsentRepositoryImpl
import com.raastaable.core.data.repository.MapRepositoryImpl
import com.raastaable.core.data.repository.ModelRepositoryImpl
import com.raastaable.core.data.repository.ObservationRepositoryImpl
import com.raastaable.core.data.repository.ProfileRepositoryImpl
import com.raastaable.core.data.sync.SyncRepositoryImpl
import com.raastaable.core.domain.repository.AuthRepository
import com.raastaable.core.domain.repository.ConsentRepository
import com.raastaable.core.domain.repository.MapRepository
import com.raastaable.core.domain.repository.ModelRepository
import com.raastaable.core.domain.repository.ObservationRepository
import com.raastaable.core.domain.repository.ProfileRepository
import com.raastaable.core.domain.repository.SyncRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds @Singleton
    abstract fun bindProfileRepository(impl: ProfileRepositoryImpl): ProfileRepository

    @Binds @Singleton
    abstract fun bindObservationRepository(impl: ObservationRepositoryImpl): ObservationRepository

    @Binds @Singleton
    abstract fun bindMapRepository(impl: MapRepositoryImpl): MapRepository

    @Binds @Singleton
    abstract fun bindSyncRepository(impl: SyncRepositoryImpl): SyncRepository

    @Binds @Singleton
    abstract fun bindConsentRepository(impl: ConsentRepositoryImpl): ConsentRepository

    @Binds @Singleton
    abstract fun bindModelRepository(impl: ModelRepositoryImpl): ModelRepository

    companion object {
        @Provides @Singleton
        fun provideClockProvider(): ClockProvider = SystemClockProvider()
    }
}
