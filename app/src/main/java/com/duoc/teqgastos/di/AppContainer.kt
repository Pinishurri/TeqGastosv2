package com.duoc.teqgastos.di

import android.content.Context
import com.duoc.teqgastos.data.local.AppDatabase
import com.duoc.teqgastos.data.remote.RetrofitClient
import com.duoc.teqgastos.data.repository.CatalogoRepository
import com.duoc.teqgastos.data.repository.CatalogoRepositoryImpl
import com.duoc.teqgastos.data.repository.GastoRepository
import com.duoc.teqgastos.data.repository.GastoRepositoryImpl
import com.duoc.teqgastos.data.repository.IndicadorRepository
import com.duoc.teqgastos.data.repository.IndicadorRepositoryImpl
import com.duoc.teqgastos.util.ImagenUtil

/**
 * Inyeccion de dependencias "manual": aqui se arman los repositorios UNA vez
 * y se entregan a los ViewModels a traves de la Factory.
 */
class AppContainer(context: Context) {

    private val database: AppDatabase by lazy { AppDatabase.crear(context) }

    val gastoRepository: GastoRepository by lazy {
        GastoRepositoryImpl(
            RetrofitClient.gastoApi,
            database.gastoPendienteDao(),
            leerImagen = { uri -> ImagenUtil.leerComprimida(context, uri) }
        )
    }

    val catalogoRepository: CatalogoRepository by lazy {
        CatalogoRepositoryImpl(RetrofitClient.catalogoApi)
    }

    val indicadorRepository: IndicadorRepository by lazy {
        IndicadorRepositoryImpl(RetrofitClient.mindicadorApi)
    }
}
