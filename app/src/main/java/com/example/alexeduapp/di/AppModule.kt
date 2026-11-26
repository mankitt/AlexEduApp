package com.example.alexeduapp.di

import com.example.alexeduapp.database.AppDatabase
import com.example.alexeduapp.practice.Difficulty
import com.example.alexeduapp.practice.PracticeRepository
import com.example.alexeduapp.practice.PracticeViewModel
import com.example.alexeduapp.practice.ProgressViewModel
import com.example.alexeduapp.reading.ReadingRepository
import com.example.alexeduapp.reading.ReadingViewModel
import com.example.alexeduapp.reading.createReadingApi
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val appModule = module {
    single { AppDatabase.getInstance(androidContext()) }
    single { get<AppDatabase>().practiceDao() }
    single { PracticeRepository(get()) }
    single { createReadingApi() }
    single { ReadingRepository(get()) }

    // Navigation supplies the chosen difficulty. Koin resolves the SavedStateHandle.
    viewModel { (difficulty: Difficulty) -> PracticeViewModel(difficulty, get()) }
    viewModelOf(::ProgressViewModel)
    viewModelOf(::ReadingViewModel)
}
