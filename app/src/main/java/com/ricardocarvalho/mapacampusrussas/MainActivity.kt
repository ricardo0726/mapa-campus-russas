package com.ricardocarvalho.mapacampusrussas

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.ricardocarvalho.mapacampusrussas.data.local.InitialCatalog
import com.ricardocarvalho.mapacampusrussas.sync.CatalogSyncScheduler
import com.ricardocarvalho.mapacampusrussas.sync.NetworkMonitor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val initialCatalog: InitialCatalog by inject()
    private val network: NetworkMonitor by inject()
    private val scheduler: CatalogSyncScheduler by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { App() }
        if (BuildConfig.SUPABASE_URL.isNotBlank()) {
            scheduler.schedulePeriodic()
            lifecycleScope.launch {
                repeatOnLifecycle(Lifecycle.State.STARTED) {
                    network.online.collect { online ->
                        if (online) scheduler.requestCheck()
                    }
                }
            }
        }
        lifecycleScope.launch {
            try {
                initialCatalog.ensureLoaded()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                Log.e("MapaCampusRussas", "Falha ao preparar o catálogo local", failure)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppPreview() = App()
