package com.neurodietolog.calories

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.neurodietolog.calories.ui.MainScaffold
import com.neurodietolog.calories.ui.screens.AgreementScreen
import com.neurodietolog.calories.ui.screens.OnboardingScreen
import com.neurodietolog.calories.ui.theme.NeuroDietologTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val vm: AppViewModel = viewModel()
            val state by vm.state.collectAsState()

            NeuroDietologTheme(
                themeMode = state.settings.themeMode,
                dynamicColor = state.settings.dynamicColor
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val stage = when {
                        !state.settings.agreementAccepted -> Stage.AGREEMENT
                        !state.settings.onboardingDone -> Stage.ONBOARDING
                        else -> Stage.MAIN
                    }
                    AnimatedContent(
                        targetState = stage,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "stage"
                    ) { s ->
                        when (s) {
                            Stage.AGREEMENT -> AgreementScreen(onAccept = vm::acceptAgreement)
                            Stage.ONBOARDING -> OnboardingScreen(vm = vm)
                            Stage.MAIN -> MainScaffold(vm = vm)
                        }
                    }
                }
            }
        }
    }

    private enum class Stage { AGREEMENT, ONBOARDING, MAIN }
}
