package com.duoc.teqgastos

import android.net.ConnectivityManager
import android.net.Network
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.duoc.teqgastos.di.AppContainer
import com.duoc.teqgastos.di.ViewModelFactory
import com.duoc.teqgastos.navigation.TeqGastosApp
import com.duoc.teqgastos.ui.theme.TeqGastosTheme
import com.duoc.teqgastos.ui.viewmodel.GastoViewModel
import com.duoc.teqgastos.ui.viewmodel.SesionViewModel

class MainActivity : ComponentActivity() {

    private val factory by lazy { ViewModelFactory(AppContainer(applicationContext)) }

    private val sesionViewModel: SesionViewModel by viewModels { factory }
    private val gastoViewModel: GastoViewModel by viewModels { factory }

    private lateinit var connectivityManager: ConnectivityManager

    // RF1.4: cuando el telefono vuelve a tener red, se mandan los gastos que quedaron guardados
    private val callbackRed = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            // este metodo se llama en otro hilo, por eso lo paso al hilo principal
            runOnUiThread { gastoViewModel.sincronizarAutomatico() }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        connectivityManager = getSystemService(ConnectivityManager::class.java)
        connectivityManager.registerDefaultNetworkCallback(callbackRed)

        setContent {
            TeqGastosTheme {
                TeqGastosApp(sesionViewModel = sesionViewModel, gastoViewModel = gastoViewModel)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        connectivityManager.unregisterNetworkCallback(callbackRed)
    }
}
