package com.sixflags.kmp.passes.presentation.buypass

import com.sixflags.kmp.core.api.data.api.core.addTrackingParams
import com.sixflags.kmp.core.api.data.api.core.containsWholeWord
import com.sixflags.kmp.core.api.data.api.core.sanitiseUrl
import com.sixflags.kmp.core.domain.pass.model.PassProduct
import com.sixflags.kmp.core.domain.pass.model.ProductPricing
import com.sixflags.kmp.core.domain.pass.model.ProductPricing.Monthly
import com.sixflags.kmp.core.domain.pass.model.ProductPricing.OneOff
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BUYPASSDETAIL_GROUPBEYONDHUNDRED_TEXT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BUYPASSDETAIL_GROUPUPTOHUNDRED_TEXT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BUYPASSDETAIL_STUDENTGROUPS_TEXT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BUYPASSDETAIL_TICKETPROGRAM_TEXT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BUYPASS_ALLACTIVEMEMBERSHIP_INCLUDES
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BUYPASS_ALLPARKSPASSPORT_ELIGIBLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BUYPASS_MONTHLYPAYMENTS_CAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BUYPASS_MONTHLY_CAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BUYPASS_ONLINESTARTING_CAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BUYPASS_STARTINGAT_CAPTION
import com.sixflags.kmp.core.ui.model.PassColorUiModel.GROUP
import com.sixflags.kmp.core.ui.utils.CurrencyFormatter
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.passes.extensions.toPassColorUiModel
import com.sixflags.kmp.passes.presentation.buypass.detail.GROUP_PASS_ID
import com.sixflags.kmp.passes.presentation.buypass.detail.model.GroupPassOptionUiModel
import com.sixflags.kmp.passes.presentation.buypass.model.PassCaptionText
import com.sixflags.kmp.passes.presentation.buypass.model.PassProductUiModel
import com.sixflags.kmp.passes.presentation.buypass.model.ProductBenefitUiModel
import com.sixflags.kmp.passes.presentation.buypass.model.Style.BOLD
import com.sixflags.kmp.passes.presentation.buypass.model.Style.NORMAL

internal class BuyPassUiMapper(
    private val stringResolver: StringResolver,
) {
    fun mapProducts(
        parkId: Int,
        passProducts: List<PassProduct>,
        qmSID: String,
        qmUID: String,
        isBenefitsScreen: Boolean,
    ): List<PassProductUiModel> {
        return passProducts.filter {
            val title = it.title.uppercase()
            if (isBenefitsScreen) {
                title.containsWholeWord(PASS_TYPE_VALIDATOR) ||
                    title.containsWholeWord(PASS_TYPE_VALIDATOR_FR) ||
                    title.containsWholeWord(DAILY_GROUP_TICKET_TYPE_VALIDATOR) ||
                    title.containsWholeWord(DAILY_GROUP_TICKET_TYPE_VALIDATOR_FR) ||
                    title.containsWholeWord(MEMBERSHIP_TYPE_VALIDATOR) ||
                    it.id == GROUP_PASS_ID
            } else {
                title.containsWholeWord(PASS_TYPE_VALIDATOR) ||
                    title.containsWholeWord(PASS_TYPE_VALIDATOR_FR) ||
                    title.containsWholeWord(DAILY_GROUP_TICKET_TYPE_VALIDATOR) ||
                    title.containsWholeWord(DAILY_GROUP_TICKET_TYPE_VALIDATOR_FR) ||
                    it.id == GROUP_PASS_ID
            }
        }.map {
            mapPassProduct(parkId = parkId, passProduct = it, qmSID = qmSID, qmUID = qmUID)
        }
    }

    fun mapMembershipProducts(
        parkId: Int,
        passProducts: List<PassProduct>,
        qmSID: String,
        qmUID: String,
    ): List<PassProductUiModel> {
        return passProducts.filter {
            it.title.uppercase().containsWholeWord(MEMBERSHIP_TYPE_VALIDATOR)
        }.map {
            mapPassProduct(parkId, it, qmSID, qmUID)
        }
    }

    private fun mapPassProduct(
        parkId: Int,
        passProduct: PassProduct,
        qmSID: String,
        qmUID: String,
    ): PassProductUiModel {
        if (passProduct.accessoId == GROUP_PASS_ID) {
            return createGroupPass(
                parkId = parkId,
                passProduct = passProduct,
                qmSID = qmSID,
                qmUID = qmUID,
            )
        } else {
            return PassProductUiModel(
                parkId = parkId,
                id = passProduct.id,
                accessoId = passProduct.accessoId,
                title = passProduct.title,
                priceCaptionTexts = mapPricingCaptionText(passProduct.pricing),
                description = passProduct.description,
                prePriceCaption = mapPrePriceCaption(passProduct.pricing),
                priceText = CurrencyFormatter.format(passProduct.pricing.totalPrice),
                includeMonthSuffix = passProduct.pricing is Monthly,
                postPriceCaption = mapPostPriceCaption(passProduct.pricing),
                passColor = passProduct.passLevel.toPassColorUiModel(),
                benefits = passProduct.benefits.map {
                    ProductBenefitUiModel(it.text, it.isIncluded)
                },
                purchaseUrl = addTrackingParams(passProduct.purchaseUrl, qmSID, qmUID),
                isAllParksPassport = passProduct.isAllParkPassport,
                footerText = mapFooter(passProduct),
            )
        }
    }

    private fun mapFooter(passProduct: PassProduct): String? {
        return if (passProduct.isAllParkPassport) {
            stringResolver.resolve(BUYPASS_ALLPARKSPASSPORT_ELIGIBLE).uppercase()
        } else if (passProduct.title.uppercase()
                .contains(LEGACY_TYPE_VALIDATOR, ignoreCase = true)
        ) {
            stringResolver.resolve(BUYPASS_ALLACTIVEMEMBERSHIP_INCLUDES)
        } else {
            null
        }
    }

    private fun createGroupPass(
        parkId: Int,
        passProduct: PassProduct,
        qmSID: String,
        qmUID: String,
    ): PassProductUiModel {
        return PassProductUiModel(
            id = passProduct.id,
            parkId = parkId,
            accessoId = passProduct.accessoId,
            title = passProduct.title,
            priceCaptionTexts = emptyList(),
            description = passProduct.description,
            prePriceCaption = null,
            priceText = "",
            includeMonthSuffix = false,
            postPriceCaption = null,
            passColor = GROUP,
            benefits = passProduct.benefits.map {
                ProductBenefitUiModel(it.text, it.isIncluded)
            },
            purchaseUrl = addTrackingParams(passProduct.purchaseUrl.sanitiseUrl(), qmSID, qmUID),
            isAllParksPassport = false,
            footerText = "",
        )
    }

    fun filterMembershipOrPasses(
        products: List<PassProduct>,
        selectedProductId: String,
    ): List<PassProduct> {
        val isMembership = products.find { it.id == selectedProductId }?.title?.uppercase()
            ?.containsWholeWord(MEMBERSHIP_TYPE_VALIDATOR) == true

        return products.filter { product ->
            val productTitle = product.title.uppercase()
            val containsMembership = productTitle.containsWholeWord(MEMBERSHIP_TYPE_VALIDATOR)
            val containsPassOrGroupTicket =
                productTitle.containsWholeWord(PASS_TYPE_VALIDATOR) ||
                    productTitle.containsWholeWord(PASS_TYPE_VALIDATOR_FR) ||
                    productTitle.containsWholeWord(DAILY_GROUP_TICKET_TYPE_VALIDATOR) ||
                    productTitle.containsWholeWord(DAILY_GROUP_TICKET_TYPE_VALIDATOR_FR) ||
                    product.id == GROUP_PASS_ID

            if (isMembership) containsMembership else containsPassOrGroupTicket
        }
    }

    private fun mapPricingCaptionText(pricing: ProductPricing): List<PassCaptionText> {
        return when (pricing) {
            is OneOff -> {
                listOf(
                    PassCaptionText(
                        text = stringResolver.resolve(BUYPASS_STARTINGAT_CAPTION),
                        style = NORMAL,
                    ),
                    PassCaptionText(
                        text = CurrencyFormatter.format(pricing.totalPrice),
                        style = BOLD,
                    ),
                )
            }

            else -> {
                pricing as Monthly
                val monthlyPrice = CurrencyFormatter.format(pricing.monthlyPrice)
                listOf(
                    PassCaptionText(
                        text = CurrencyFormatter.format(pricing.totalPrice),
                        style = BOLD,
                    ),
                    PassCaptionText(
                        text = stringResolver.resolve(
                            id = BUYPASS_MONTHLY_CAPTION,
                            args = arrayOf(monthlyPrice),
                        ),
                        style = NORMAL,
                    ),
                )
            }
        }
    }

    private fun mapPrePriceCaption(pricing: ProductPricing): String? {
        return if (pricing is OneOff) stringResolver.resolve(BUYPASS_ONLINESTARTING_CAPTION) else null
    }

    private fun mapPostPriceCaption(pricing: ProductPricing): String? {
        return when (pricing) {
            is Monthly -> {
                val downPayment = CurrencyFormatter.format(pricing.downPayment)
                val totalPrice = CurrencyFormatter.format(pricing.totalPrice)
                stringResolver.resolve(
                    id = BUYPASS_MONTHLYPAYMENTS_CAPTION,
                    args = arrayOf(downPayment, totalPrice),
                )
            }

            else -> null
        }
    }

    fun createGroupPassOptions(
        groupPassPurchaseUrl: String,
        groupPassInquiryUrl: String,
        qmSID: String,
        qmUID: String,
    ): List<GroupPassOptionUiModel> {
        return buildList {
            add(
                GroupPassOptionUiModel(
                    title = stringResolver.resolve(
                        BUYPASSDETAIL_GROUPUPTOHUNDRED_TEXT,
                    ),
                    url = addTrackingParams(groupPassPurchaseUrl, qmSID, qmUID),
                ),
            )
            add(
                GroupPassOptionUiModel(
                    title = stringResolver.resolve(BUYPASSDETAIL_GROUPBEYONDHUNDRED_TEXT),
                    url = addTrackingParams(groupPassInquiryUrl, qmSID, qmUID),
                ),
            )
            add(
                GroupPassOptionUiModel(
                    title = stringResolver.resolve(BUYPASSDETAIL_TICKETPROGRAM_TEXT),
                    url = addTrackingParams(groupPassInquiryUrl, qmSID, qmUID),
                ),
            )
            add(
                GroupPassOptionUiModel(
                    title = stringResolver.resolve(BUYPASSDETAIL_STUDENTGROUPS_TEXT),
                    url = addTrackingParams(groupPassInquiryUrl, qmSID, qmUID),
                ),
            )
        }
    }
}

const val PASS_TYPE_VALIDATOR = "PASS"
const val PASS_TYPE_VALIDATOR_FR = "PASSE"
const val DAILY_GROUP_TICKET_TYPE_VALIDATOR = "TICKET"
const val DAILY_GROUP_TICKET_TYPE_VALIDATOR_FR = "BILLET"
const val MEMBERSHIP_TYPE_VALIDATOR = "MEMBERSHIP"
const val LEGACY_TYPE_VALIDATOR = "LEGACY"
