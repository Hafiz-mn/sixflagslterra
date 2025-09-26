package com.sixflags.android.map.screens

import android.util.Log
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.sixflags.android.core.ui.components.SixFlagsWebView
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.kmp.map.presentation.map.AttractionMapViewModel
import com.sixflags.kmp.map.presentation.map.model.AttractionMapState

/**
 * Created by SixFlags on 27 August, 2025.
 * Copyright ©2025 SixFlags. All rights reserved.
 */

@Composable
fun AttractionMapScreen(
    viewModel: AttractionMapViewModel,
    navigateBack: () -> Unit,
) {
    setStatusBarColors(isDarkIcons = true)
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    AttractionMapContent(state, navigateBack)
}

@Composable
fun AttractionMapContent(
    state: AttractionMapState,
    navigateBack: () -> Unit,
) {
    LaunchedEffect(state.mapUrl) {
        Log.d("MapUrl", "mapUrl: ${state.mapUrl}")
    }
    SixFlagsWebView(
        modifier = Modifier.fillMaxSize(),
        url = state.mapUrl,
        isFullScreen = true,
        navigateBack = navigateBack,
    )
}
