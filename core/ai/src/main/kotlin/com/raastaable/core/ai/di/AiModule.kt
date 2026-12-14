package com.raastaable.core.ai.di

import com.raastaable.core.ai.BarrierDetectionEngine
import com.raastaable.core.ai.LiteRtBarrierDetectionEngine
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AiModule {
    @Binds
    @Singleton
    abstract fun bindBarrierDetectionEngine(
        impl: LiteRtBarrierDetectionEngine
    ): BarrierDetectionEngine
}
