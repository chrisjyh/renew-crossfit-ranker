package com.eunho.workoutranker.di

import org.koin.core.module.Module
import org.koin.core.qualifier.named

/**
 * IO dispatcher 주입용 qualifier
 * */
val ioDispatcherQualifier = named("ioDispatcher")

/**
 * 플랫폼 별 제공 의존성 (SqlDriver, dispatcher, ChallengeCapability)
 * */
expect val platformModule: Module
