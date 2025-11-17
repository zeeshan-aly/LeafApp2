package com.example.leefapp2.di

import com.example.leefapp2.data.LeafClassifier
import com.example.leefapp2.data.TFLiteLeafClassifier
import com.example.leefapp2.viewmodel.LeafViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val appModule = module {
    single<LeafClassifier> { TFLiteLeafClassifier(androidContext()) }
    single { LeafViewModel(get()) }
}
