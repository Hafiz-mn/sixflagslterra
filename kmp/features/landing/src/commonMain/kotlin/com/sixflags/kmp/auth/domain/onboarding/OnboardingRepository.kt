package com.sixflags.kmp.auth.domain.onboarding

import com.sixflags.kmp.auth.domain.onboarding.model.StepType
import com.sixflags.kmp.auth.domain.onboarding.model.ValuePropStep
import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.data.local.SettingsDao
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.VALUEPROP_AWARENESS_CAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.VALUEPROP_AWARENESS_DESCRIPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.VALUEPROP_AWARENESS_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.VALUEPROP_NAVIGATION_CAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.VALUEPROP_NAVIGATION_DESCRIPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.VALUEPROP_NAVIGATION_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.VALUEPROP_PERSONALIZATION_CAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.VALUEPROP_PERSONALIZATION_DESCRIPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.VALUEPROP_PERSONALIZATION_TITLE
import com.sixflags.kmp.core.utils.StringResolver

internal interface OnboardingRepository {
    fun hasOnboarded(): Boolean

    fun setOnboardingComplete()

    suspend fun getValuePropSteps(): RepositoryResult<List<ValuePropStep>>
}

internal class LocalOnboardingRepository(
    private val stringResolver: StringResolver,
    private val settingsDao: SettingsDao,
) : OnboardingRepository {

    override fun hasOnboarded(): Boolean = settingsDao.hasOnboarded

    override fun setOnboardingComplete() {
        settingsDao.hasOnboarded = true
    }

    override suspend fun getValuePropSteps(): RepositoryResult<List<ValuePropStep>> {
        val steps = listOf(
            ValuePropStep(
                type = StepType.NAVIGATION,
                caption = stringResolver.resolve(VALUEPROP_NAVIGATION_CAPTION),
                title = stringResolver.resolve(VALUEPROP_NAVIGATION_TITLE),
                description = stringResolver.resolve(VALUEPROP_NAVIGATION_DESCRIPTION),
            ),
            ValuePropStep(
                type = StepType.AWARENESS,
                caption = stringResolver.resolve(VALUEPROP_AWARENESS_CAPTION),
                title = stringResolver.resolve(VALUEPROP_AWARENESS_TITLE),
                description = stringResolver.resolve(VALUEPROP_AWARENESS_DESCRIPTION),
            ),
            ValuePropStep(
                type = StepType.PERSONALIZATION,
                caption = stringResolver.resolve(VALUEPROP_PERSONALIZATION_CAPTION),
                title = stringResolver.resolve(VALUEPROP_PERSONALIZATION_TITLE),
                description = stringResolver.resolve(
                    VALUEPROP_PERSONALIZATION_DESCRIPTION,
                ),
            ),
        )
        return RepositoryResult.success(steps)
    }
}
