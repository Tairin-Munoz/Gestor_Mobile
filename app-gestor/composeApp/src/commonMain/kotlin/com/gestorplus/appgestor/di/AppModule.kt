package com.gestorplus.appgestor.di

import com.gestorplus.appgestor.data.booking.repository.BookingRepositoryImpl
import com.gestorplus.appgestor.data.datasource.FirebaseManager
import com.gestorplus.appgestor.data.repository.ConfigRepositoryImpl
import com.gestorplus.appgestor.data.repository.EventRepositoryImpl
import com.gestorplus.appgestor.data.repository.FormRepositoryImpl
import com.gestorplus.appgestor.domain.booking.repository.BookingRepository
import com.gestorplus.appgestor.domain.booking.usecase.ConfirmBookingUseCase
import com.gestorplus.appgestor.domain.booking.usecase.GetAvailableSlotsUseCase
import com.gestorplus.appgestor.domain.repository.ConfigRepository
import com.gestorplus.appgestor.domain.repository.EventRepository
import com.gestorplus.appgestor.domain.repository.FormRepository
import com.gestorplus.appgestor.presentation.config.ConfigViewModel
import com.gestorplus.appgestor.presentation.form.FormViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    // Firebase
    single { FirebaseManager() }

    // Repositorios
    single<BookingRepository> { BookingRepositoryImpl() }
    single<ConfigRepository> { ConfigRepositoryImpl(get(), get()) }
    single<EventRepository> { EventRepositoryImpl(get(), get()) }
    single<FormRepository> { FormRepositoryImpl(get(), get()) }

    // Use Cases
    factory { GetAvailableSlotsUseCase(get()) }
    factory { ConfirmBookingUseCase(get()) }

    // ViewModels
    viewModel { ConfigViewModel(get()) }
    viewModel { FormViewModel(get()) }
}
