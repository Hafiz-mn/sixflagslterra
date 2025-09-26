package com.sixflags.kmp.core.ui.presentation.app

import com.sixflags.kmp.core.api.data.api.core.sanitiseCalendarUrl
import com.sixflags.kmp.core.api.data.api.core.sanitiseUrl

@Suppress("StringLiteralDuplication", "MagicNumber")
object ParkUrlProvider {
    const val LARONDE_PARK_ID = 29

    // Leaving as nullable given that these Park Hours URLs are hard coded. In the event of a URL
    // not being present for a specific park Id, a new build would be required. It would be
    // preferred that we handle this gracefully rather than a hard crash.
    fun getBlackFridaySalesUrl(parkId: Int): String? = parkBackFridaySaleMap[parkId]?.sanitiseUrl()

    fun getParkHoursUrl(parkId: Int, isFrench: Boolean): String? {
        val url = if (parkId == LARONDE_PARK_ID && isFrench) {
            "https://www.laronde.com/larondefr/plan-your-visit/park-hours"
        } else {
            parkHoursMap[parkId]
        }
        return url?.sanitiseCalendarUrl()
    }

    fun getPrivacyPolicyUrl(parkId: Int?, isFrench: Boolean): String =
        if (parkId == LARONDE_PARK_ID && isFrench) {
            "https://www.laronde.com/larondefr/privacy-policy".sanitiseUrl()
        } else {
            "https://www.sixflags.com/privacy-policy".sanitiseUrl()
        }

    fun getTermsUrl(parkId: Int?, isFrench: Boolean): String =
        if (parkId == LARONDE_PARK_ID && isFrench) {
            "https://www.laronde.com/larondefr/terms-of-use".sanitiseUrl()
        } else {
            "https://www.sixflags.com/terms-of-use".sanitiseUrl()
        }

    fun getParkMapIdMap(parkId: Int): String? = parkMapIdMap[parkId]
}

private val parkHoursMap = mapOf(
    1 to "https://www.sixflags.com/overtexas/plan-your-visit/park-hours",
    2 to "https://www.sixflags.com/overgeorgia/plan-your-visit/park-hours",
    3 to "https://www.sixflags.com/stlouis/plan-your-visit/park-hours",
    5 to "https://www.sixflags.com/greatadventure/plan-your-visit/park-hours",
    6 to "https://www.sixflags.com/magicmountain/plan-your-visit/park-hours",
    7 to "https://www.sixflags.com/greatamerica/plan-your-visit/park-hours",
    8 to "https://www.sixflags.com/fiestatexas/plan-your-visit/park-hours",
    10 to "https://www.sixflags.com/hurricaneharbortexas/plan-your-visit/park-hours",
    11 to "https://www.sixflags.com/hurricaneharborla/plan-your-visit/park-hours",
    13 to "https://www.sixflags.com/hurricaneharborchicago/plan-your-visit/park-hours",
    14 to "https://www.sixflags.com/america/plan-your-visit/park-hours",
    17 to "https://www.sixflags.com/discoverykingdom/plan-your-visit/park-hours",
    20 to "https://www.sixflags.com/newengland/plan-your-visit/park-hours",
    23 to "https://www.sixflags.com/hurricaneharbornj/plan-your-visit/park-hours",
    24 to "https://www.sixflags.com/greatescape/plan-your-visit/park-hours",
    25 to "https://www.sixflags.com/whitewater/plan-your-visit/park-hours",
    28 to "https://www.sixflags.com.mx/mexico/plan-your-visit/park-hours",
    29 to "https://www.sixflags.com/larondeen/plan-your-visit/park-hours",
    32 to "https://www.sixflags.com.mx/hurricaneharborox/plan-your-visit/park-hours",
    42 to "https://www.sixflags.com/hurricaneharborconcord/plan-your-visit/park-hours",
    43 to "https://www.sixflags.com/frontiercity/plan-your-visit/park-hours",
    44 to "https://www.sixflags.com/hurricaneharborokc/plan-your-visit/park-hours",
    45 to "https://www.sixflags.com/darienlake/plan-your-visit/park-hours",
    46 to "https://www.sixflags.com/phoenix/plan-your-visit/park-hours",
    47 to "https://www.sixflags.com/splashtown/plan-your-visit/park-hours",
    48 to "https://www.sixflags.com/hurricaneharborrockford/plan-your-visit/park-hours",
)

private val parkBackFridaySaleMap = mapOf(
    1 to "https://www.sixflags.com/overtexas/store/black-friday-sale",
    2 to "https://www.sixflags.com/overgeorgia/store/black-friday-sale",
    3 to "https://www.sixflags.com/stlouis/store/black-friday-sale",
    5 to "https://www.sixflags.com/greatadventure/store/black-friday-sale",
    6 to "https://www.sixflags.com/magicmountain/store/black-friday-sale",
    7 to "https://www.sixflags.com/greatamerica/store/black-friday-sale",
    8 to "https://www.sixflags.com/fiestatexas/store/black-friday-sale",
    10 to "https://www.sixflags.com/hurricaneharbortexas/store/black-friday-sale",
    11 to "https://www.sixflags.com/hurricaneharborla/store/black-friday-sale",
    13 to "https://www.sixflags.com/hurricaneharborchicago/store/black-friday-sale",
    14 to "https://www.sixflags.com/america/store/black-friday-sale",
    17 to "https://www.sixflags.com/discoverykingdom/store/black-friday-sale",
    20 to "https://www.sixflags.com/newengland/store/black-friday-sale",
    23 to "https://www.sixflags.com/hurricaneharbornj/store/black-friday-sale",
    24 to "https://www.sixflags.com/greatescape/store/black-friday-sale",
    25 to "https://www.sixflags.com/whitewater/store/black-friday-sale",
    28 to "https://www.sixflags.com.mx/mexico/store/tickets",
    29 to "https://www.sixflags.com/larondeen/store/black-friday-sale",
    32 to "https://www.sixflags.com.mx/hurricaneharborox/store/tickets",
    42 to "https://www.sixflags.com/hurricaneharborconcord/store/black-friday-sale",
    43 to "https://www.sixflags.com/frontiercity/store/black-friday-sale",
    44 to "https://www.sixflags.com/hurricaneharborokc/store/black-friday-sale",
    45 to "https://www.sixflags.com/darienlake/store/black-friday-sale",
    46 to "https://www.sixflags.com/phoenix/store/black-friday-sale",
    47 to "https://www.sixflags.com/splashtown/store/black-friday-sale",
    48 to "https://www.sixflags.com/hurricaneharborrockford/store/black-friday-sale",
)

private val parkMapIdMap = mapOf(
    1 to "2c4347c9-4b0c-4246-92b7-f9c3aea65175", // Six Flags Over Texas
    2 to "ab9acde7-5531-4bd4-9682-5abfa5ee082d", // Six Flags Over Georgia
    3 to "5bd832e4-7ccb-4532-b7d1-38f12b6e16f8", // Six Flags St. Louis
    5 to "dc377529-49c2-4a38-ae56-8e19787e8dfd", // Six Flags Great Adventure
    6 to "f1a16e58-473a-46d8-9d0c-dcf3e5a9fa9e", // Six Flags Magic Mountain
    7 to "f657400f-2f2a-4d19-bed8-a1590264e663", // Six Flags Great America
    8 to "c7aae5a3-4f4c-4787-8812-d350d3b3a358", // Six Flags Fiesta Texas
    10 to "2c4347c9-4b0c-4246-92b7-f9c3aea65175", // Six Flags Hurricane Harbor, Arlington
    11 to "f1a16e58-473a-46d8-9d0c-dcf3e5a9fa9e", // Six Flags Hurricane Harbor, Los Angeles
    13 to "f657400f-2f2a-4d19-bed8-a1590264e663", // Six Flags Hurricane Harbor, Chicago
    14 to "1a1f4ed7-5581-468c-9225-51fcb60569ca", // Six Flags America
    17 to "12440090-c19c-447e-af00-3e0fd1546fa8", // Six Flags Discovery Kingdom
    20 to "0ce58ade-c057-4944-93fa-a94139050733", // Six Flags New England
    23 to "dc377529-49c2-4a38-ae56-8e19787e8dfd", // Six Flags Hurricane Harbor, Jackson
    24 to "45191e5b-3ff3-4b6a-8578-c21a732229e2", // The Great Escape
    25 to "07c96f68-c057-4cc2-b58d-ad294082b579", // Six Flags White Water, Atlanta
    28 to "66f5d187-ab89-4c32-8867-ec632c253aa9", // Six Flags México
    29 to "a8c36ea0-f003-4f16-8059-d27440c76a9d", // La Ronde, Montreal
    32 to "b608cb93-532e-45b6-9d82-684d2fd7beb4", // Six Flags Hurricane Harbor, Oaxtepec
    42 to "87779c30-84d3-483a-846f-7c63a87c172c", // Six Flags Hurricane Harbor, Concord
    43 to "8c2d37c6-1cf2-4082-8a11-3b3108d12722", // Six Flags Frontier City
    44 to "2dd7439f-cfc2-4327-a9ff-1302d437d5c5", // Six Flags Hurricane Harbor, Oklahoma City
    45 to "68a21931-0195-42d2-8b6e-a9aa1843b244", // Six Flags Darien Lake
    46 to "e4379dc6-21ef-4ae4-bf97-e7124c06edcb", // Six Flags Hurricane Harbor, Phoenix
    47 to "78740402-3e4e-4f08-872d-8fa8fc83b020", // Six Flags Hurricane Harbor, SplashTown
    48 to "9e8b4686-0d17-40d3-a8fd-bf3b769dca35", // Six Flags Hurricane Harbor, Rockford
)
