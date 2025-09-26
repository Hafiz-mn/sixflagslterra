package com.sixflags.kmp.auth.fakes

import com.russhwolf.settings.Settings
import com.sixflags.kmp.auth.domain.onboarding.OnboardingRepository
import com.sixflags.kmp.auth.domain.onboarding.model.StepType
import com.sixflags.kmp.auth.domain.onboarding.model.ValuePropStep
import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.data.local.SettingsDao.Companion.KEY_ONBOARDING_COMPLETE
import com.sixflags.kmp.core.test.FakeRepository

internal class FakeOnboardingRepository(
    override val isError: Boolean,
    private val settings: Settings,
) : OnboardingRepository, FakeRepository {

    override fun hasOnboarded(): Boolean {
        return settings.getBooleanOrNull(KEY_ONBOARDING_COMPLETE) ?: false
    }

    override fun setOnboardingComplete() {
        settings.putBoolean(KEY_ONBOARDING_COMPLETE, true)
    }

    override suspend fun getValuePropSteps(): RepositoryResult<List<ValuePropStep>> {
        return repositoryResult {
            listOf(
                ValuePropStep(
                    type = StepType.NAVIGATION,
                    caption = "Caption",
                    title = "Title",
                    description = "Desc",
                ),
                ValuePropStep(
                    type = StepType.AWARENESS,
                    caption = "Caption",
                    title = "Title",
                    description = "Desc",
                ),
                ValuePropStep(
                    type = StepType.PERSONALIZATION,
                    caption = "Caption",
                    title = "Title",
                    description = "Desc",
                ),
            )
        }
    }
}
