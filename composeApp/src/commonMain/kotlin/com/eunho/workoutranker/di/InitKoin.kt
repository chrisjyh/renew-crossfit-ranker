package com.eunho.workoutranker.di

import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

/**
 * 앱 진입점에서 koin 초기화 (android: Application, ios: MainViewController)
 * */
fun initKoin(config: KoinAppDeclaration? = null) = startKoin {
    config?.invoke(this)
    modules(platformModule, dataModule, domainModule, presentationModule)
}
