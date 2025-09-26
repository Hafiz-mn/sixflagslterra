package com.sixflags.kmp.passes.presentation.coupons

import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.domain.pass.model.CouponPreview
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.passes.presentation.coupons.model.CouponsAction
import com.sixflags.kmp.passes.presentation.coupons.model.CouponsState
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel

@ImmutableModel
class CouponsViewModel internal constructor(
    private val args: Args,
    private val passRepository: PassRepository,
    private val errorHandler: ErrorHandler,
    private val uiMapper: CouponsUiMapper,
) : SalientViewModel<CouponsState, CouponsAction>() {

    data class Args(
        val folioId: String,
        val couponType: CouponTypeUiModel,
        val mediaNumber: String,
        val parkId: Int?,
    )

    override fun initialState(): CouponsState = CouponsState.initState()

    override fun onViewAction(action: CouponsAction) {
        when (action) {
            is CouponsAction.Refresh -> loadCoupons(
                folioId = args.folioId,
                couponType = args.couponType,
                mediaNumber = args.mediaNumber,
                parkId = args.parkId,
            )
        }
    }

    init {
        loadCoupons(folioId = args.folioId, couponType = args.couponType, mediaNumber = args.mediaNumber, parkId = args.parkId)
    }

    private fun loadCoupons(folioId: String, couponType: CouponTypeUiModel, mediaNumber: String, parkId: Int?) {
        setHeaderState(couponType = couponType)

        updateState { state ->
            state.copy(
                inProgress = true,
            )
        }
        launchScope {
            passRepository.getCouponsByType(
                folioId = folioId,
                type = uiMapper.mapCouponTypeUiModel(args.couponType),
                mediaNumber = args.mediaNumber,
            ).onSuccess { coupons ->
                onCouponsRetrieved(coupons, mediaNumber, parkId)
            }.onError(::handleError)
        }
    }

    private fun setHeaderState(couponType: CouponTypeUiModel) {
        updateState { state ->
            state.copy(
                titleText = uiMapper.getTitleForCouponType(couponType),
                couponType = couponType,
            )
        }
    }

    private fun onCouponsRetrieved(couponPreviews: List<CouponPreview>, mediaNumber: String, parkSelectedId: Int?) {
        val couponList = couponPreviews.filter { it.validAt.contains(parkSelectedId) }.map {
            uiMapper.mapCoupon(it)
        }
        updateState { state ->
            state.copy(
                inProgress = false,
                coupons = couponList,
                mediaNumber = mediaNumber,
            )
        }
    }

    private fun handleError(error: RepositoryError) {
        updateState { state ->
            state.copy(
                inProgress = false,
                errorMessage = errorHandler.getErrorMessage(error),
            )
        }
    }
}
