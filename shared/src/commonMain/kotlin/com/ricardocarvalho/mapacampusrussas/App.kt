package com.ricardocarvalho.mapacampusrussas

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.ricardocarvalho.mapacampusrussas.ui.theme.MapaCampusRussasTheme

@Composable
fun App() {
    MapaCampusRussasTheme {
        Scaffold { padding ->
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("MapaCampusRussas", style = MaterialTheme.typography.headlineSmall)
            }
        }
    }
}
