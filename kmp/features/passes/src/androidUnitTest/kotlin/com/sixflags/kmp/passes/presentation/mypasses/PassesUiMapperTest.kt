package com.sixflags.kmp.passes.presentation.mypasses

import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeGamingRepository
import com.sixflags.kmp.core.test.fakes.FakePassRepository
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.passes.presentation.PassesUiMapper
import io.kotest.inspectors.shouldForAll
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotBeEmpty
import org.junit.Test
import org.koin.test.get

internal class PassesUiMapperTest : BaseTest<PassesUiMapper>() {

    override lateinit var underTest: PassesUiMapper

    @Test
    fun `given a set of passes when mapped correct `() {
        // Given
        val fakeFolios = FakePassRepository.fakeFolios
        createMapper()

        // When
        val result = underTest.mapFolios(fakeFolios, "118c58bd-9a08-4370-ba42-7a5d1fdca952")

        // Then
        result.size shouldBe fakeFolios.size
        result.first().hasSpeedyAssociated.shouldBeTrue()
        result.first().speedyRedeemableId.shouldNotBeEmpty()

        // Fix: Check UT Logic with Marry
//        result.first().dataForms.shouldForAll {
//            if (it.validationEnabled) {
//                it.error.shouldNotBeEmpty()
//            } else {
//                it.error.shouldBeNull()
//            }
//        }
    }

    @Test
    fun `given a set of passes with no speedy data when mapped correct `() {
        // Given
        val fakeFolios = FakePassRepository.fakeFolios
        createMapper()

        // When
        val result = underTest.mapFolios(fakeFolios, "118c58bd-9a08-4370-ba42-7a5d1fdca952")

        // Then
        result.size shouldBe fakeFolios.size
        result[2].hasSpeedyAssociated.shouldBeFalse()
        result[2].speedyRedeemableId.shouldBeNull()
        result[2].dataForms.shouldForAll {
            if (it.validationEnabled) {
                it.error.shouldNotBeEmpty()
            } else {
                it.error.shouldBeNull()
            }
        }
    }

    @Test
    fun `given a set of gaming passes when mapped correct `() {
        // Given
        val fakeReservation = FakeGamingRepository.fakeGamingReservations.first()
        createMapper()

        // When
        val result = underTest.mapGamingReservation(fakeReservation)

        // Then
        result.ownerName.shouldNotBeEmpty()
    }

    private fun createMapper(
        dateTimeProvider: DateTimeProvider = get(),
        localeProvider: LocaleProvider = get(),
    ) {
        underTest = PassesUiMapper(
            stringResolver = get(),
            dateTimeProvider = dateTimeProvider,
            localeProvider = localeProvider,
        )
    }
}
