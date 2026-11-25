package com.picke.di

import com.picke.config.AppConfig
import com.picke.data.di.dataModule
import org.koin.core.module.Module

fun appModules(): List<Module> = listOf(
    dataModule(AppConfig.API_BASE_URL)
)