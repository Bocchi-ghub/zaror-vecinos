package com.example.zarorvecinos.external

import com.example.zarorvecinos.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ExternalWeatherTest {
    @get:Rule val main = MainDispatcherRule()

    private val api = mockk<ExternalWeatherApi>()
    private val clima = CurrentWeather(temperature = 21.5, windspeed = 8.0)

    @Test fun repositorioDevuelveClimaActual() = runTest {
        coEvery { api.getSantiagoWeather() } returns WeatherResponse(clima)
        assertEquals(clima, ExternalWeatherRepository(api).fetchCurrentWeather().getOrNull())
    }

    @Test fun repositorioEnvuelveErrores() = runTest {
        coEvery { api.getSantiagoWeather() } throws IOException("sin red")
        assertTrue(ExternalWeatherRepository(api).fetchCurrentWeather().exceptionOrNull() is IOException)
    }

    @Test fun viewModelMuestraClimaAlIniciar() = runTest {
        coEvery { api.getSantiagoWeather() } returns WeatherResponse(clima)
        val vm = ExternalWeatherViewModel(ExternalWeatherRepository(api))
        assertTrue(vm.uiState.value.isLoading)
        advanceUntilIdle()
        assertEquals(WeatherUiState(temperature = 21.5, windSpeed = 8.0), vm.uiState.value)
    }

    @Test fun viewModelMuestraErrorYPuedeReintentar() = runTest {
        coEvery { api.getSantiagoWeather() } throws IOException("sin red")
        val vm = ExternalWeatherViewModel(ExternalWeatherRepository(api))
        advanceUntilIdle()
        assertEquals("Sin clima (IOException)", vm.uiState.value.errorMessage)
        coEvery { api.getSantiagoWeather() } returns WeatherResponse(clima)
        vm.loadWeather(); advanceUntilIdle()
        assertEquals(21.5, vm.uiState.value.temperature)
        assertNull(vm.uiState.value.errorMessage)
    }
}
