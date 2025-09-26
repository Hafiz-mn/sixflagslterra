package com.sixflags.kmp.core.domain.pass.model

import com.sixflags.kmp.core.domain.model.Folio
import com.soywiz.klock.DateTime

data class OrderDetails(
    val orderNumber: String,
    val orderDate: DateTime,
    val folios: List<Folio>,
)
