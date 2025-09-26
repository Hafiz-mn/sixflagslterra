package com.sixflags.kmp.passes.presentation.success

import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.LOOKUPSUCCESS_SUBTITLE_HASBEENADDED
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.LOOKUPSUCCESS_SUBTITLE_HAVEBEENADDED
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.RootDestination.ParkHome
import com.sixflags.kmp.core.ui.model.RootDestinationChange
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.utils.EventBus
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.passes.presentation.success.model.LookUpSuccessAction
import com.sixflags.kmp.passes.presentation.success.model.LookUpSuccessState
import com.sixflags.kmp.passes.presentation.success.model.SuccessFlowType
import com.sixflags.kmp.passes.presentation.success.model.SuccessFlowType.MULTI_PASS
import com.sixflags.kmp.passes.presentation.success.model.SuccessFlowType.SINGLE_PASS

@ImmutableModel
class LookUpSuccessViewModel internal constructor(
    private val args: Args,
    private val eventBus: EventBus,
    private val stringResolver: StringResolver,
    private val parkRepository: ParkRepository,
) : SalientViewModel<LookUpSuccessState, LookUpSuccessAction>() {

    data class Args(
        val flowType: SuccessFlowType,
        val successTitle: String,
        val homeParkId: Int,
    )

    init {
        val subtitleText = when (args.flowType) {
            SINGLE_PASS -> getString(LOOKUPSUCCESS_SUBTITLE_HASBEENADDED)
            MULTI_PASS -> getString(LOOKUPSUCCESS_SUBTITLE_HAVEBEENADDED)
        }
        updateState { state ->
            state.copy(
                titleText = args.successTitle,
                subtitleText = subtitleText,
            )
        }
    }

    override fun initialState(): LookUpSuccessState = LookUpSuccessState.initState()

    override fun onViewAction(action: LookUpSuccessAction) {
        when (action) {
            /* ContinueToPark */
            else -> continueToPark()
        }
    }

    private fun continueToPark() {
        launchScope {
            parkRepository.setSelectedPark(args.homeParkId)
            eventBus.sendEvent(
                RootDestinationChange(destination = ParkHome(args.homeParkId)),
            )
        }
    }

    private fun getString(id: String): String = stringResolver.resolve(id)
}
