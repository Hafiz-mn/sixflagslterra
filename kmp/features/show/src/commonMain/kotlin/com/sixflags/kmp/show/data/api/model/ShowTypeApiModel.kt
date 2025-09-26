package com.sixflags.kmp.show.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class ShowTypeApiModel {

    @SerialName("ShowTypeMeetandGreet")
    MEET_AND_GREET,

    @SerialName("ShowTypeEntertainment")
    ENTERTAINMENT,

    @SerialName("ShowTypeShows")
    SHOWS,
}
