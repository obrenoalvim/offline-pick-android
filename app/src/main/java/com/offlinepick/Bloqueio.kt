package com.offlinepick

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.VpnService
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit

private const val DESLIGAR = "com.offlinepick.DESLIGAR"
private const val CONFERIR = "com.offlinepick.CONFERIR"

private val Context.preferencias get() = getSharedPreferences("bloqueio", Context.MODE_PRIVATE)

var Context.bloqueados: Set<String>
    get() = preferencias.getStringSet("apps", null).orEmpty().toSet()
    set(valor) = preferencias.edit { putStringSet("apps", valor) }

class Bloqueio : VpnService() {
    private var tunel: ParcelFileDescriptor? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            DESLIGAR -> desligar()
            CONFERIR -> if (tunel != null) lerOpcoes() else stopSelf()
            else -> ligar()
        }
        return if (tunel == null) START_NOT_STICKY else START_STICKY
    }

    override fun onRevoke() = desligar()

    override fun onDestroy() {
        desligar()
        super.onDestroy()
    }

    private fun ligar() {
        val instalados = bloqueados.filter(::instalado)
        if (instalados.isEmpty()) return desligar()
        val novo = Builder()
            .setSession(getString(R.string.nome))
            .addAddress("10.111.0.1", 32)
            .addAddress("fd00:111::1", 128)
            .addRoute("0.0.0.0", 0)
            .addRoute("::", 0)
            .addDnsServer("10.111.0.2")
            .apply { instalados.forEach(::addAllowedApplication) }
            .establish() ?: return desligar()
        tunel?.close()
        tunel = novo
        ligado = true
        lerOpcoes()
        Log.i("OfflinePick", "ligado para ${instalados.size} apps, sempreAtiva=$sempreAtiva travada=$travada")
    }

    private fun lerOpcoes() {
        sempreAtiva = isAlwaysOn
        travada = isLockdownEnabled
    }

    private fun desligar() {
        if (tunel != null) Log.i("OfflinePick", "desligado")
        tunel?.close()
        tunel = null
        ligado = false
        stopSelf()
    }

    private fun instalado(pacote: String) = try {
        packageManager.getPackageInfo(pacote, 0)
        true
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }

    companion object {
        var ligado by mutableStateOf(false)
            private set
        var sempreAtiva by mutableStateOf(false)
            private set
        var travada by mutableStateOf(false)
            private set

        fun ligar(contexto: Context) {
            contexto.startService(Intent(contexto, Bloqueio::class.java))
        }

        fun conferir(contexto: Context) {
            if (ligado) contexto.startService(Intent(contexto, Bloqueio::class.java).setAction(CONFERIR))
        }

        fun desligar(contexto: Context) {
            contexto.startService(Intent(contexto, Bloqueio::class.java).setAction(DESLIGAR))
        }
    }
}
