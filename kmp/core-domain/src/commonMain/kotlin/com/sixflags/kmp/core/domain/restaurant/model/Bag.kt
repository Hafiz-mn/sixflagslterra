package com.sixflags.kmp.core.domain.restaurant.model

data class Bag(
    val items: List<BagLineItem>,
    val addedCredits: List<BagDiningCredit>,
)
