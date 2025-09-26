package com.sixflags.kmp.core.ui.service

import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.ui.service.model.DeviceWalletItem

interface DeviceWalletService {

    suspend fun generateWalletData(folio: Folio): DeviceWalletItem?
}
