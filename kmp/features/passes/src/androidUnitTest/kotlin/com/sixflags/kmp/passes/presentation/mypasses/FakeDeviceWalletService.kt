package com.sixflags.kmp.passes.presentation.mypasses

import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.ui.service.DeviceWalletService
import com.sixflags.kmp.core.ui.service.model.DeviceWalletItem

class FakeDeviceWalletService(
    var isError: Boolean,
) : DeviceWalletService {

    override suspend fun generateWalletData(folio: Folio): DeviceWalletItem? {
        return if (isError) null else object : DeviceWalletItem {}
    }
}
