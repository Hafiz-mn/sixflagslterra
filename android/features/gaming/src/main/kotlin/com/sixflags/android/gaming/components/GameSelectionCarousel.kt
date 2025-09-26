package com.sixflags.android.gaming.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.RadioButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.ErrorText
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.theme.ColorBackground
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.GameImageHeight
import com.sixflags.android.core.ui.theme.Dimens.GameImageWidth
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.features.gaming.R
import com.sixflags.kmp.gaming.presentation.signup.model.GameTypeUiModel
import com.sixflags.kmp.gaming.presentation.signup.model.GameTypeUiModel.FIFA
import com.sixflags.kmp.gaming.presentation.signup.model.GameTypeUiModel.FORTNITE
import com.sixflags.kmp.gaming.presentation.signup.model.GameTypeUiModel.LEAGUE_OF_LEGENDS
import com.sixflags.kmp.gaming.presentation.signup.model.GameUiModel
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.GameSelectionComponent

@Composable
fun GameSelectionCarousel(
    modifier: Modifier = Modifier,
    uiModel: GameSelectionComponent,
    onGameSelected: (GameUiModel) -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(White)
            .padding(vertical = SpacingLarge)
            .animateContentSize(),
    ) {
        SixflagsText.S5(
            modifier = Modifier.padding(horizontal = SpacingLarge),
            text = uiModel.title,
        )
        if (uiModel.isError) {
            ErrorText(
                modifier = Modifier.padding(start = SpacingLarge),
                errorMessage = stringResource(id = R.string.Gaming_Error_SelectGame),
            )
        }
        VerticalSpacer(size = SpacingNormal)
        LazyRow(
            contentPadding = PaddingValues(horizontal = SpacingLarge),
        ) {
            itemsIndexed(uiModel.games) { index, gameUiModel ->
                GameCard(
                    uiModel = gameUiModel,
                    onSelected = { onGameSelected(gameUiModel) },
                )
                if (index < uiModel.games.lastIndex) {
                    HorizontalSpacer(SpacingXXXSmall)
                }
            }
        }
        VerticalSpacer(size = SpacingNormal)
    }
}

@Composable
private fun GameCard(
    modifier: Modifier = Modifier,
    uiModel: GameUiModel,
    onSelected: () -> Unit,
) {
    Card(
        modifier = modifier.width(GameImageWidth),
        elevation = Dimens.ElevationDefault,
        shape = RoundedCornerShape(RadiusLarge),
        backgroundColor = ColorBackground,
    ) {
        Column(
            horizontalAlignment = CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .height(GameImageHeight)
                    .fillMaxWidth(),
            ) {
                Image(
                    modifier = Modifier
                        .fillMaxSize(),
                    painter = painterResource(id = uiModel.type.asImageRes()),
                    contentDescription = null,
                )
            }
            RadioButton(
                selected = uiModel.isSelected,
                onClick = onSelected,
            )
            SixflagsText.Body(
                text = uiModel.name,
            )
            VerticalSpacer(size = SpacingXXXSmall)
            SixflagsText.BodySemiBold(
                text = uiModel.station,
                textColor = Tertiary,
            )
            VerticalSpacer(size = SpacingLarge)
        }
    }
}

@DrawableRes
private fun GameTypeUiModel.asImageRes(): Int = when (this) {
    // TODO: Replace with correct image assets
    FIFA -> R.drawable.img_fifa
    LEAGUE_OF_LEGENDS -> R.drawable.img_league_of_legends
    FORTNITE -> R.drawable.img_fortnite
}

@Preview
@Composable
fun GameSelectionCarousel_Preview() {
    val uiModel = GameSelectionComponent(
        title = "Select Game",
        isError = true,
        games = listOf(
            GameUiModel(
                type = LEAGUE_OF_LEGENDS,
                name = "League of Legends",
                station = "PC",
                minAge = 13,
                isSelected = true,

            ),
            GameUiModel(
                type = FORTNITE,
                name = "Fortnite",
                station = "PC",
                minAge = 13,
                isSelected = false,
            ),
            GameUiModel(
                type = FIFA,
                name = "FIFA 23",
                station = "Console",
                minAge = 13,
                isSelected = false,
            ),
        ),
    )
    GameSelectionCarousel(uiModel = uiModel, onGameSelected = {})
}
