package com.offlinepick

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.VpnService
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val ICONE_PX = 120

private class App(val pacote: String, val nome: String, val icone: ImageBitmap)

private fun Context.appsComInternet(): List<App> {
    val inicio = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val primeiro = bloqueados
    return packageManager.queryIntentActivities(inicio, 0)
        .map { it.activityInfo.applicationInfo }
        .distinctBy { it.packageName }
        .filter { packageManager.checkPermission(Manifest.permission.INTERNET, it.packageName) == PackageManager.PERMISSION_GRANTED }
        .map { App(it.packageName, it.loadLabel(packageManager).toString(), it.loadIcon(packageManager).toBitmap(ICONE_PX, ICONE_PX).asImageBitmap()) }
        .sortedWith(compareBy({ it.pacote !in primeiro }, { it.nome.lowercase() }))
}

class TelaPrincipal : ComponentActivity() {
    private var apps by mutableStateOf(emptyList<App>())
    private var marcados by mutableStateOf(emptySet<String>())
    private var busca by mutableStateOf("")
    private val pedirVpn = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == RESULT_OK) Bloqueio.ligar(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        marcados = bloqueados
        lifecycleScope.launch { apps = withContext(Dispatchers.IO) { appsComInternet() } }
        setContent {
            val cores = if (isSystemInDarkTheme()) dynamicDarkColorScheme(this) else dynamicLightColorScheme(this)
            MaterialTheme(colorScheme = cores) { Tela() }
        }
    }

    override fun onStart() {
        super.onStart()
        Bloqueio.conferir(this)
    }

    private fun ligar() {
        val pedido = VpnService.prepare(this)
        if (pedido == null) Bloqueio.ligar(this) else pedirVpn.launch(pedido)
    }

    private fun marcar(pacote: String, marcado: Boolean) {
        marcados = if (marcado) marcados + pacote else marcados - pacote
        bloqueados = marcados
        if (marcado || Bloqueio.ligado) ligar()
    }

    @Composable
    private fun Tela() {
        val visiveis = apps.filter { it.nome.contains(busca.trim(), ignoreCase = true) }
        Surface(Modifier.fillMaxSize()) {
            LazyColumn(Modifier.safeDrawingPadding()) {
                item { Cabecalho() }
                items(visiveis, key = { it.pacote }) { Linha(it) }
            }
        }
    }

    @Composable
    private fun Cabecalho() {
        val ligado = Bloqueio.ligado
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                Modifier.fillMaxWidth().toggleable(ligado, enabled = marcados.isNotEmpty(), role = Role.Switch) {
                    if (it) ligar() else Bloqueio.desligar(this@TelaPrincipal)
                },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(if (ligado) R.string.ligado else R.string.desligado),
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Switch(checked = ligado, onCheckedChange = null, enabled = marcados.isNotEmpty())
            }
            Text(stringResource(R.string.escolha), style = MaterialTheme.typography.bodyLarge)
            Reinicio()
            OutlinedTextField(
                value = busca,
                onValueChange = { busca = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.buscar)) },
                singleLine = true,
            )
        }
    }

    @Composable
    private fun Reinicio() {
        val travada = Bloqueio.ligado && Bloqueio.travada
        val pronto = Bloqueio.ligado && Bloqueio.sempreAtiva && !travada
        val texto = when {
            travada -> R.string.trava
            pronto -> R.string.reinicio_pronto
            else -> R.string.explica_reinicio
        }
        Surface(
            color = if (travada) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = MaterialTheme.shapes.large,
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { startActivity(Intent(Settings.ACTION_VPN_SETTINGS)) }
                    .padding(16.dp),
            ) {
                Text(stringResource(R.string.reinicio), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(texto), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }

    @Composable
    private fun Linha(app: App) {
        val marcado = app.pacote in marcados
        Surface(color = if (marcado) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .toggleable(marcado, role = Role.Switch) { marcar(app.pacote, it) }
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(app.icone, contentDescription = null, Modifier.size(40.dp))
                Text(app.nome, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                Switch(checked = marcado, onCheckedChange = null)
            }
        }
    }
}
