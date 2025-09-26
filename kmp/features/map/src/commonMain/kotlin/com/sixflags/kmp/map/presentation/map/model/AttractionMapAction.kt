package com.sixflags.kmp.map.presentation.map.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

/**
 * Created by SixFlags on 27 August, 2025.
 * Copyright ©2025 SixFlags. All rights reserved.
 */
sealed class AttractionMapAction : ViewAction {
    /** Invoked to stop way finding and return to default map view */
    data object NoAction : AttractionMapAction()
}
