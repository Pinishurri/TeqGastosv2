package com.duoc.teqgastos.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.duoc.teqgastos.ui.viewmodel.GastoViewModel
import com.duoc.teqgastos.ui.viewmodel.SesionViewModel

/**
 * Los ViewModels reciben repositorios en el constructor, por eso Android necesita
 * una Factory que sepa como crearlos (y asi sobreviven a la rotacion de pantalla).
 */
class ViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(GastoViewModel::class.java) -> GastoViewModel(
            container.gastoRepository,
            container.catalogoRepository,
            container.indicadorRepository
        ) as T
        modelClass.isAssignableFrom(SesionViewModel::class.java) ->
            SesionViewModel(container.catalogoRepository) as T
        else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}
