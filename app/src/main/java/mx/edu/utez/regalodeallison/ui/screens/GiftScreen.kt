package mx.edu.utez.regalodeallison.ui.screens

import android.media.MediaPlayer
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.delay
import mx.edu.utez.regalodeallison.R
import mx.edu.utez.regalodeallison.sensors.rememberShakeDetector
import mx.edu.utez.regalodeallison.ui.components.CajaDeRegaloView
import mx.edu.utez.regalodeallison.ui.components.EtiquetaRegaloModal
import mx.edu.utez.regalodeallison.ui.components.SorpresaAbiertaView

@Composable
fun GiftAppScreen() {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var mostrarEtiqueta by remember { mutableStateOf(true) }
    var estaAgitando by remember { mutableStateOf(false) }
    var progresoMs by remember { mutableLongStateOf(0L) }
    var estaDecayendo by remember { mutableStateOf(false) }

    val tiempoObjetivoMs = 10_000L
    val regaloAbierto = progresoMs >= tiempoObjetivoMs

    val sonidoAgitando = remember {
        MediaPlayer.create(context, R.raw.sonido_agitando).apply {
            isLooping = true
        }
    }

    val sonidoApertura = remember {
        MediaPlayer.create(context, R.raw.sonido_apertura)
    }

    DisposableEffect(Unit) {
        onDispose {
            sonidoAgitando.release()
            sonidoApertura.release()
        }
    }

    rememberShakeDetector { shaking ->
        estaAgitando = if (!mostrarEtiqueta && !regaloAbierto) shaking else false
    }

    LaunchedEffect(estaAgitando, regaloAbierto, mostrarEtiqueta) {
        if (mostrarEtiqueta || regaloAbierto) {
            estaDecayendo = false
            return@LaunchedEffect
        }

        if (estaAgitando) {
            estaDecayendo = false
            if (!sonidoAgitando.isPlaying) {
                sonidoAgitando.start()
            }
            while (estaAgitando && progresoMs < tiempoObjetivoMs) {
                delay(100L)
                progresoMs = (progresoMs + 100L).coerceAtMost(tiempoObjetivoMs)
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        } else {
            if (sonidoAgitando.isPlaying) {
                sonidoAgitando.pause()
            }
            if (progresoMs > 0L) {
                delay(1_500L)
                estaDecayendo = true
                while (!estaAgitando && progresoMs > 0L) {
                    delay(100L)
                    progresoMs = (progresoMs - 50L).coerceAtLeast(0L)
                }
                estaDecayendo = false
            }
        }
    }

    LaunchedEffect(regaloAbierto) {
        if (regaloAbierto) {
            estaDecayendo = false
            if (sonidoAgitando.isPlaying) {
                sonidoAgitando.pause()
            }
            sonidoAgitando.seekTo(0)
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            sonidoApertura.seekTo(0)
            sonidoApertura.start()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (!regaloAbierto) {
            CajaDeRegaloView(
                progreso = (progresoMs.toFloat() / tiempoObjetivoMs).coerceIn(0f, 1f),
                estaAgitando = estaAgitando,
                estaDecayendo = estaDecayendo
            )
        } else {
            SorpresaAbiertaView(
                onReiniciar = {
                    if (sonidoApertura.isPlaying) {
                        sonidoApertura.pause()
                    }
                    sonidoApertura.seekTo(0)
                    sonidoAgitando.seekTo(0)
                    progresoMs = 0L
                    estaAgitando = false
                    estaDecayendo = false
                    mostrarEtiqueta = true
                }
            )
        }

        if (mostrarEtiqueta) {
            EtiquetaRegaloModal(
                de = "Allison",
                para = "Cop",
                onAceptar = { mostrarEtiqueta = false }
            )
        }
    }
}