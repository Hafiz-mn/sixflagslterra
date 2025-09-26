package com.sixflags.kmp.core.ui.deeplinks

import com.sixflags.kmp.core.domain.park.ParkRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class DeepLinkHandler : KoinComponent {
    private val coroutineScope: CoroutineScope by inject()
    private val parkRepository: ParkRepository by inject()

    fun setSelectedPark(parkId: Int) {
        coroutineScope.launch {
            parkRepository.setSelectedPark(parkId)
        }
    }
}
