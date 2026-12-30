package com.example.projectpam.view.screen.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.projectpam.R
import com.example.projectpam.view.components.ClassMuLogoMark
import com.example.projectpam.view.theme.MaroonPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Layar Pembuka Beranimasi ClassMU (Revisi V2):
 * Logo kustom muncul dengan spring lembut + gelombang cincin merah halus (echo megafon),
 * diikuti nama ClassMU & subjudul sebelum masuk mulus ke layar tujuan.
 */
@Composable
fun ClassMuSplashOverlay(
    isAppReady: Boolean,
    onAnimationFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val logoScale = remember { Animatable(0.76f) }
    val logoAlpha = remember { Animatable(0f) }
    val ringScale = remember { Animatable(0.86f) }
    val ringAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(24f) }
    val minBeatCompleted = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(260, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            delay(80L)
            ringAlpha.snapTo(0.28f)
            launch {
                ringScale.animateTo(
                    targetValue = 1.62f,
                    animationSpec = tween(720, easing = FastOutSlowInEasing)
                )
            }
            launch {
                ringAlpha.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(720, easing = FastOutSlowInEasing)
                )
            }
        }
        launch {
            delay(160L)
            launch {
                textAlpha.animateTo(1f, animationSpec = tween(320, easing = FastOutSlowInEasing))
            }
            launch {
                textOffsetY.animateTo(0f, animationSpec = tween(340, easing = FastOutSlowInEasing))
            }
        }
        delay(950L)
        minBeatCompleted.snapTo(1f)
    }

    LaunchedEffect(isAppReady, minBeatCompleted.value) {
        if (isAppReady && minBeatCompleted.value >= 1f) {
            onAnimationFinished()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .graphicsLayer {
                            scaleX = ringScale.value
                            scaleY = ringScale.value
                            alpha = ringAlpha.value
                        }
                        .border(width = 2.dp, color = MaroonPrimary, shape = CircleShape)
                )

                ClassMuLogoMark(
                    size = 96.dp,
                    cornerRadius = 26.dp,
                    framed = true,
                    shadowElevation = 4.dp,
                    modifier = Modifier.graphicsLayer {
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                        alpha = logoAlpha.value
                    }
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.graphicsLayer {
                    alpha = textAlpha.value
                    translationY = textOffsetY.value
                }
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.splash_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text(
            text = stringResource(R.string.brand_portal_eyebrow),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp)
                .graphicsLayer { alpha = textAlpha.value }
        )
    }
}
