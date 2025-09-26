package com.sixflags.kmp.passes.presentation.coupons

import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.domain.pass.model.Coupon
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.passes.presentation.coupons.model.CouponDetailAction
import com.sixflags.kmp.passes.presentation.coupons.model.CouponDetailState
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel

@ImmutableModel
class CouponDetailsViewModel internal constructor(
    args: Args,
    private val passRepository: PassRepository,
    private val uiMapper: CouponsUiMapper,
    private val parkRepository: ParkRepository,
) : SalientViewModel<CouponDetailState, CouponDetailAction>() {

    data class Args(
        val couponCode: String,
        val couponTypeUiModel: CouponTypeUiModel,
        val mediaNumber: String,
    )

    init {
        loadCoupon(args)
    }

    override fun initialState(): CouponDetailState = CouponDetailState.initState()

    override fun onViewAction(action: CouponDetailAction) = Unit

    private fun loadCoupon(args: Args) {
        updateState { state ->
            state.copy(
                inProgress = true,
                type = args.couponTypeUiModel,
                mediaNumber = args.mediaNumber,
            )
        }
        launchScope {
            passRepository.getCouponByCode(args.couponCode)
                .onSuccess { coupon -> onCouponRetrieved(coupon) }
        }
    }

    private suspend fun onCouponRetrieved(coupon: Coupon) {
        val parks = parkRepository.getParksByIds(coupon.validAtParkIds).result.orEmpty()
        val type = uiMapper.mapCouponType(coupon.type)
        updateState { state ->
            state.copy(
                inProgress = false,
                type = type,
                pillText = uiMapper.getTitleForCouponType(type),
                headerText = coupon.name,
                captionText = uiMapper.mapValidityText(coupon),
                titleText = coupon.description,
                bodyText = uiMapper.mapPassTerms(coupon.terms, parks),
            )
        }
    }
}
