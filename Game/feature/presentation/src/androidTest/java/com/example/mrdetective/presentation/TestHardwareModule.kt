package com.example.mrdetective.presentation

import androidx.camera.view.PreviewView
import androidx.lifecycle.LifecycleOwner
import com.example.mrdetective.domain.hardware.ClueCamera
import com.example.mrdetective.domain.hardware.ClueCameraState
import com.example.mrdetective.domain.hardware.MorseSignalPlayer
import dagger.Component
import dagger.Module
import dagger.Provides
import dagger.hilt.migration.DisableInstallInCheck

/** Предоставляет тестовые реализации камеры и вибрации. */
@Module
@DisableInstallInCheck
object TestHardwareModule {
    @Provides
    fun signalPlayer(): MorseSignalPlayer =
        object : MorseSignalPlayer {
            override fun isAvailable() = true

            override suspend fun play(pattern: String) = Unit
        }

    @Provides
    fun camera(): ClueCamera<Pair<LifecycleOwner, PreviewView>> =
        object : ClueCamera<Pair<LifecycleOwner, PreviewView>> {
            override fun attach(
                host: Pair<LifecycleOwner, PreviewView>,
                onState: (ClueCameraState) -> Unit,
            ): AutoCloseable = error("Предпросмотр камеры не должен запускаться без разрешения")

            override suspend fun takePhoto(): String = error("Съёмка не должна запускаться без разрешения")
        }
}

@Component(modules = [TestHardwareModule::class])
interface TestHardwareComponent {
    fun signalPlayer(): MorseSignalPlayer

    fun camera(): ClueCamera<Pair<LifecycleOwner, PreviewView>>
}
