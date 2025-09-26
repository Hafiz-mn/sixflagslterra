package com.sixflags.kmp.di

import com.sixflags.kmp.auth.presentation.onboarding.OnboardingViewModel
import com.sixflags.kmp.auth.presentation.splash.SplashLoadingViewModel
import com.sixflags.kmp.core.ui.presentation.IosSavedStateWrapper
import com.sixflags.kmp.core.ui.presentation.app.AppViewModel
import com.sixflags.kmp.dining.presentation.bag.BagViewModel
import com.sixflags.kmp.dining.presentation.confirmation.ConfirmFoodOrderViewModel
import com.sixflags.kmp.dining.presentation.diningpass.ApplyCreditViewModel
import com.sixflags.kmp.dining.presentation.diningpass.DiningPassViewModel
import com.sixflags.kmp.dining.presentation.menu.RestaurantMenuViewModel
import com.sixflags.kmp.dining.presentation.menuitem.CustomizeItemViewModel
import com.sixflags.kmp.dining.presentation.menuitem.MenuItemViewModel
import com.sixflags.kmp.dining.presentation.orderresult.FoodOrderResultViewModel
import com.sixflags.kmp.dining.presentation.orders.detail.FoodOrderDetailViewModel
import com.sixflags.kmp.dining.presentation.orders.list.FoodOrderListViewModel
import com.sixflags.kmp.dining.presentation.restaurants.RestaurantListViewModel
import com.sixflags.kmp.event.presentation.eventlist.EventListViewModel
import com.sixflags.kmp.gaming.presentation.confirmation.GamingConfirmationViewModel
import com.sixflags.kmp.gaming.presentation.schedule.TimeSlotSelectionViewModel
import com.sixflags.kmp.gaming.presentation.signup.GamingSignupViewModel
import com.sixflags.kmp.home.presentation.awayfrompark.AwayFromParkViewModel
import com.sixflags.kmp.home.presentation.parkhome.ParkHomeViewModel
import com.sixflags.kmp.home.presentation.selectpark.list.SelectParkListViewModel
import com.sixflags.kmp.home.presentation.selectpark.map.SelectParkMapViewModel
import com.sixflags.kmp.map.presentation.filters.FiltersViewModel
import com.sixflags.kmp.map.presentation.map.AttractionMapViewModel
import com.sixflags.kmp.map.presentation.map.MapViewModel
import com.sixflags.kmp.passes.presentation.buypass.detail.BuyPassDetailViewModel
import com.sixflags.kmp.passes.presentation.buypass.list.BuyPassViewModel
import com.sixflags.kmp.passes.presentation.coupons.CouponDetailsViewModel
import com.sixflags.kmp.passes.presentation.coupons.CouponsViewModel
import com.sixflags.kmp.passes.presentation.gaming.GamingPassDetailViewModel
import com.sixflags.kmp.passes.presentation.lookup.LookUpPassViewModel
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel
import com.sixflags.kmp.passes.presentation.mypasses.MyPassesViewModel
import com.sixflags.kmp.passes.presentation.mypasses.model.EditLicensePlateInputId
import com.sixflags.kmp.passes.presentation.orderdetails.OrderDetailsViewModel
import com.sixflags.kmp.passes.presentation.orders.OrdersViewModel
import com.sixflags.kmp.passes.presentation.passbenefits.PassBenefitsViewModel
import com.sixflags.kmp.passes.presentation.scan.ScanPassViewModel
import com.sixflags.kmp.passes.presentation.success.LookUpSuccessViewModel
import com.sixflags.kmp.passes.presentation.success.model.SuccessFlowType
import com.sixflags.kmp.retail.presentation.shopdetail.ShopDetailViewModel
import com.sixflags.kmp.retail.presentation.shoplist.ShopListViewModel
import com.sixflags.kmp.ride.presentation.ridedetail.RideDetailViewModel
import com.sixflags.kmp.ride.presentation.ridelist.RideListViewModel
import com.sixflags.kmp.show.presentation.showdetail.ShowDetailViewModel
import com.sixflags.kmp.show.presentation.showlist.ShowListViewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.parameter.parametersOf

object ViewModelProvider : KoinComponent {

    fun getAppViewModel(): AppViewModel = get {
        parametersOf(IosSavedStateWrapper())
    }

    fun getSplashLoadingViewModel(): SplashLoadingViewModel = get()
    fun getOnboardingViewModel(): OnboardingViewModel = get()
    fun getAwayFromParkViewModel(): AwayFromParkViewModel = get()
    fun getSelectParkListViewModel(): SelectParkListViewModel = get()
    fun getSelectParkMapViewModel(): SelectParkMapViewModel = get()
    fun getParkHomeViewModel(): ParkHomeViewModel = get()

    fun getScanPassViewModel(): ScanPassViewModel = get()
    fun getLookUpPassViewModel(): LookUpPassViewModel = get()
    fun getOrdersViewModel(email: String, phone: String): OrdersViewModel = get(
        parameters = { parametersOf(OrdersViewModel.Args(email, phone)) },
    )

    fun getOrderDetailsViewModel(orderNumber: String): OrderDetailsViewModel = get(
        parameters = { parametersOf(OrderDetailsViewModel.Args(orderNumber)) },
    )

    fun getBuyPassViewModel(parkId: Int?): BuyPassViewModel = get(
        parameters = { parametersOf(BuyPassViewModel.Args(parkId)) },
    )

    fun getBuyPassDetailsViewModel(
        selectedProductId: String,
        parkId: Int?,
    ): BuyPassDetailViewModel = get(
        parameters = { parametersOf(BuyPassDetailViewModel.Args(parkId, selectedProductId)) },
    )

    fun getMyPassesViewModel(
        folioId: String?,
        inputId: EditLicensePlateInputId?,
    ): MyPassesViewModel = get(
        parameters = { parametersOf(MyPassesViewModel.Args(folioId, inputId)) },
    )

    fun getPassBenefitsViewModel(folioId: String): PassBenefitsViewModel = get(
        parameters = { parametersOf(PassBenefitsViewModel.Args(folioId)) },
    )

    fun getCouponsViewModel(folioId: String, couponType: CouponTypeUiModel, mediaNumber: String, parkId: Int): CouponsViewModel =
        get(
            parameters = { parametersOf(CouponsViewModel.Args(folioId, couponType, mediaNumber, parkId)) },
        )

    fun getCouponDetailViweModel(
        couponCode: String,
        couponType: CouponTypeUiModel,
        mediaNumber: String,
    ): CouponDetailsViewModel =
        get(parameters = { parametersOf(CouponDetailsViewModel.Args(couponCode, couponType, mediaNumber)) })

    fun getLookUpSuccessViewModel(
        flowType: SuccessFlowType,
        successTitle: String,
        homeParkId: Int,
    ): LookUpSuccessViewModel =
        get(
            parameters = {
                parametersOf(LookUpSuccessViewModel.Args(flowType, successTitle, homeParkId))
            },
        )

    fun getMapViewModel(): MapViewModel = get()

    fun getAttractionMapViewModel(): AttractionMapViewModel = get()

    fun getFiltersViewModel(): FiltersViewModel = get()

    fun getRestaurantListViewModel(): RestaurantListViewModel = get()

    fun getRestaurantMenuViewModel(restaurantId: Int): RestaurantMenuViewModel = get(
        parameters = {
            parametersOf(RestaurantMenuViewModel.Args(restaurantId))
        },
    )

    fun getMenuItemViewModel(itemId: String, cartItemId: String?): MenuItemViewModel = get(
        parameters = {
            parametersOf(
                MenuItemViewModel.Args(
                    itemId = itemId,
                    bagLineId = cartItemId,
                ),
            )
        },
    )

    fun getCustomizeItemViewModel(itemId: String): CustomizeItemViewModel = get(
        parameters = {
            parametersOf(CustomizeItemViewModel.Args(itemId = itemId))
        },
    )

    fun getBagViewModel(restaurantId: Int): BagViewModel = get(
        parameters = {
            parametersOf(BagViewModel.Args(restaurantId))
        },
    )

    fun getEventListViewModel(): EventListViewModel = get()

    fun getShopListViewModel(): ShopListViewModel = get()

    fun getShopDetailViewModel(shopId: Int): ShopDetailViewModel = get(
        parameters = {
            parametersOf(ShopDetailViewModel.Args(shopId = shopId))
        },
    )

    fun getRideListViewModel(): RideListViewModel = get()

    fun getRideDetailViewModel(rideId: Int): RideDetailViewModel = get(
        parameters = {
            parametersOf(RideDetailViewModel.Args(rideId = rideId))
        },
    )

    fun getShowListViewModel(): ShowListViewModel = get()

    fun getShowDetailViewModel(showId: Int): ShowDetailViewModel = get(
        parameters = {
            parametersOf(ShowDetailViewModel.Args(showId = showId))
        },
    )

    fun getFoodOrderResultViewModel(restId: Int, orderId: String?): FoodOrderResultViewModel = get(
        parameters = {
            parametersOf(FoodOrderResultViewModel.Args(restId, orderId))
        },
    )

    fun getFoodOrderListViewModel(): FoodOrderListViewModel = get()

    fun getFoodOrderDetailViewModel(orderId: String): FoodOrderDetailViewModel = get {
        parametersOf(FoodOrderDetailViewModel.Args(orderId))
    }

    fun getDiningPassViewModel(): DiningPassViewModel = get()

    fun getApplyCreditViewModel(): ApplyCreditViewModel = get()

    fun getGamingSignupViewModel(): GamingSignupViewModel = get()

    fun getSlotSelectionViewModel(
        firstName: String,
        lastName: String,
        age: Int,
        email: String,
        phone: String,
        stationType: Int,
    ): TimeSlotSelectionViewModel = get {
        parametersOf(
            TimeSlotSelectionViewModel.Args(
                firstName,
                lastName,
                age,
                email,
                phone,
                stationType,
            ),
        )
    }

    fun getGamingConfirmationViewModel(bookingId: Long): GamingConfirmationViewModel = get(
        parameters = {
            parametersOf(GamingConfirmationViewModel.Args(id = bookingId))
        },
    )

    fun getGamingPassDetailViewModel(id: Long): GamingPassDetailViewModel = get(
        parameters = {
            parametersOf(GamingPassDetailViewModel.Args(id = id))
        },
    )

    fun getConfirmFoodOrderViewModel(restaurantId: Int): ConfirmFoodOrderViewModel = get(
        parameters = {
            parametersOf(ConfirmFoodOrderViewModel.Args(restaurantId = restaurantId))
        },
    )
}
