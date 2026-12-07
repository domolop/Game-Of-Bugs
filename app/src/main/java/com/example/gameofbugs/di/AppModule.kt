package com.example.gameofbugs.di

import androidx.room.Room
import com.example.gameofbugs.data.ActiveUserPreferences
import com.example.gameofbugs.data.AppDatabase
import com.example.gameofbugs.data.DailyActivityRepository
import com.example.gameofbugs.data.GamePreferences
import com.example.gameofbugs.data.GameRepository
import com.example.gameofbugs.data.GoldApi
import com.example.gameofbugs.data.GoldRepository
import com.example.gameofbugs.viewmodel.DailyActivityViewModel
import com.example.gameofbugs.viewmodel.GameViewModel
import com.example.gameofbugs.viewmodel.RecordsViewModel
import com.example.gameofbugs.viewmodel.RegistrationViewModel
import com.example.gameofbugs.viewmodel.SettingsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory

val appModule = module {
    single {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, "game_of_bugs.db")
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .build()
    }
    single { get<AppDatabase>().userDao() }
    single { get<AppDatabase>().gameRecordDao() }
    single { get<AppDatabase>().dailyActivityDao() }

    single {
        Retrofit.Builder()
            .baseUrl("https://www.cbr.ru/")
            .addConverterFactory(ScalarsConverterFactory.create())
            .build()
            .create(GoldApi::class.java)
    }

    single { ActiveUserPreferences(androidContext()) }
    single { GamePreferences(androidContext()) }
    single { GameRepository(get(), get(), get()) }
    single { DailyActivityRepository(get()) }
    single { GoldRepository(get(), androidContext()) }

    viewModel { GameViewModel(get(), get(), get(), get()) }
    viewModel { DailyActivityViewModel(get(), get()) }
    viewModel { RegistrationViewModel(get(), get()) }
    viewModel { RecordsViewModel(get()) }
    viewModel { SettingsViewModel(get()) }
}
