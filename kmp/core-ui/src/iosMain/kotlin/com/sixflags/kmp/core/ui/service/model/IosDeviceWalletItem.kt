package com.sixflags.kmp.core.ui.service.model

import platform.Foundation.NSData

data class IosDeviceWalletItem(
    val data: NSData,
) : DeviceWalletItem
