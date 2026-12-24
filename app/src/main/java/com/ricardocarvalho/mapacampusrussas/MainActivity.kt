package com.ricardocarvalho.mapacampusrussas

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import com.ricardocarvalho.mapacampusrussas.data.local.InitialCatalog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val initialCatalog: InitialCatalog by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { App() }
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
