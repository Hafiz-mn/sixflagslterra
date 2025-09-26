package com.sixflags.kmp.gaming.presentation.signup.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.FormInput
import com.sixflags.kmp.core.utils.UUID

@ImmutableModel
sealed class GamingSignupContent(open val id: String) {

    @ImmutableModel
    data class HeaderComponent(
        override val id: String = UUID.randomUUIDAsString(),
        val title: String,
        val date: String,
        val location: String,
        val locationStatus: LocationStatusUiModel,
    ) : GamingSignupContent(id = id)

    @ImmutableModel
    data class PassSelectionComponent(
        override val id: String = UUID.randomUUIDAsString(),
        val title: String,
        val passes: List<PassUiModel>,
    ) : GamingSignupContent(id = id)

    @ImmutableModel
    data class GameSelectionComponent(
        override val id: String = UUID.randomUUIDAsString(),
        val title: String,
        val games: List<GameUiModel>,
        val isError: Boolean,
    ) : GamingSignupContent(id = id)

    @ImmutableModel
    data class PlayerDetailsComponent(
        override val id: String = UUID.randomUUIDAsString(),
        val title: String,
        val detailsForm: List<FormInput<GamingSignupInputId>>,
    ) : GamingSignupContent(id = id)

    @ImmutableModel
    data class SweepstakesComponent(
        override val id: String = UUID.randomUUIDAsString(),
        val title: String,
        val acceptedSweepstakesTerms: Boolean,
        val hasEnteredSweepstakes: Boolean,
        val error: String?,
    ) : GamingSignupContent(id = id)
}
