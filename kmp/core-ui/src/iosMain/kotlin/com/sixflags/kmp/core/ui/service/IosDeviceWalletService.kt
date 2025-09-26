package com.sixflags.kmp.core.ui.service

import com.sixflags.kmp.core.api.data.api.core.Endpoints
import com.sixflags.kmp.core.api.data.api.core.execute
import com.sixflags.kmp.core.api.data.api.core.get
import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.core.api.data.api.core.model.ApiResult.Failure
import com.sixflags.kmp.core.api.data.api.core.model.ApiResult.Success
import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.ui.service.model.DeviceWalletItem
import com.sixflags.kmp.core.ui.service.model.IosDeviceWalletItem
import com.sixflags.kmp.core.utils.DispatcherProvider
import io.ktor.client.HttpClient
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.allocArrayOf
import kotlinx.cinterop.memScoped
import kotlinx.coroutines.withContext
import platform.Foundation.NSData
import platform.Foundation.create

class IosDeviceWalletService(
    private val client: HttpClient,
    private val dispatcherProvider: DispatcherProvider,
) : DeviceWalletService {

    override suspend fun generateWalletData(folio: Folio): DeviceWalletItem? {
        val isDayPass = folio.name.contains("day", ignoreCase = true) ||
            folio.name.contains("daily", ignoreCase = true)
        val endpoint = Endpoints.appleWalletUrl(
            folioId = folio.id,
            mediaNumber = folio.mediaNumber,
            parkId = folio.homeParkId,
            isDayPass = isDayPass,
        )
        return withContext(dispatcherProvider.io()) {
            when (val apiResult = getAppleWalletPassData(endpoint)) {
                is Success -> apiResult.data.mapToNsData().let(::IosDeviceWalletItem)
                is Failure -> null
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
    private fun ByteArray.mapToNsData(): NSData = memScoped {
        NSData.create(
            bytes = allocArrayOf(this@mapToNsData),
            length = this@mapToNsData.size.toULong(),
        )
    }

    private suspend fun getAppleWalletPassData(endpoint: String): ApiResult<ByteArray> {
        return client.execute {
            get(endpoint = endpoint)
        }
    }
}
