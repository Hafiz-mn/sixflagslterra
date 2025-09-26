package com.sixflags.kmp.core.ui.service

import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GOOGLEWALLET_TIERLEVEL_MEMBERSHIP
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GOOGLEWALLET_TIERLEVEL_STANDARD
import com.sixflags.kmp.core.ui.service.model.AndroidWalletItem
import com.sixflags.kmp.core.ui.service.model.DeviceWalletItem
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.StringResolver
import java.util.Date

class AndroidDeviceWalletService(
    private val stringResolver: StringResolver,
    private val dateTimeProvider: DateTimeProvider,
) : DeviceWalletService {

    override suspend fun generateWalletData(folio: Folio): DeviceWalletItem {
        return AndroidWalletItem(getJsonAddPassToGooglePay(folio))
    }

    private fun getJsonAddPassToGooglePay(folio: Folio): String {
        val loyaltyClass = getLoyaltyClass(folio)
        val loyaltyObject = getLoyaltyObject(folio)
        return """
            {
              "iss": "six-flags-mobile-app@appspot.gserviceaccount.com",
              "aud": "google",
              "typ": "savetowallet",
              "iat": ${Date().time},
              "payload": {
                "loyaltyClasses": [$loyaltyClass],
                "loyaltyObjects": [$loyaltyObject]
              },
              "origins": ["https://www.sixflags.com"]
            }
        """.trimIndent()
    }

    // https://developers.google.com/pay/passes/rest/v1/loyaltyclass
    private fun getLoyaltyClass(folio: Folio): String {
        val tierLevelResource = when (folio.hasMembershipLoyalty) {
            true -> GOOGLEWALLET_TIERLEVEL_MEMBERSHIP
            else -> GOOGLEWALLET_TIERLEVEL_STANDARD
        }
        val tierLevel = stringResolver.resolve(tierLevelResource)
        val colorCode = folio.colorCode.ifEmpty { DEFAULT_COLOR_CODE }
        return """
            {
              "id": "${getClassId(folio.id)}",
              "issuerName": "Six Flags",
              "programLogo": {
                "sourceUri": {
                  "uri": "$GOOGLE_WALLET_APP_ICON_PATH"
                }
              },
              "programName": "${folio.name}",
              "reviewStatus": "underReview",
              "hexBackgroundColor": "$colorCode",
              "rewardsTierLabel": "$tierLevel",
              "rewardsTier": "${folio.rawPassLevel.uppercase()}",
              "classTemplateInfo": {
                  "listTemplateOverride":{
                      "firstRowOption": {
                          "fieldOption": {
                              "fields": [{
                                  "fieldPath": "class.issuerName"
                              }]
                          }
                      },
                      "secondRowOption": {
                          "fields": [{
                              "fieldPath": "object.accountName"
                          }]
                      }
                  }
              },
              "linksModuleData": {
                "uris": [
                  {
                    "uri": "https://www.sixflags.com",
                    "description": "Go to the app"
                  }
                ]
              }
            }
        """.trimIndent()
    }

    // https://developers.google.com/pay/passes/rest/v1/loyaltyobject
    private fun getLoyaltyObject(folio: Folio): String {
        return """
            {
              "classId": "${getClassId(folio.id)}",
              "id": "$GOOGLE_WALLET_ISSUER_ID.$GOOGLE_WALLET_IDENTIFIER-${folio.id.replace("-", "")}",
              "accountName": "${folio.ownerName}",
              "barcode": {
                "alternateText": "${folio.mediaNumber}",
                "type": "code128",
                "value": "${folio.mediaNumber}"
              },
              "textModulesData": ${getAddOnsModuleData(folio)},
              "state": "active"
            }
        """.trimIndent()
    }

    private fun getAddOnsModuleData(folio: Folio): String {
        val now = dateTimeProvider.now()
        val diningStatus = if (folio.hasActiveDiningPlan(now)) STATUS_ACTIVE else STATUS_INACTIVE
        val parkingStatus = if (folio.hasActiveParking(now)) STATUS_ACTIVE else STATUS_INACTIVE
        val flashPassStatus = if (folio.hasActiveFlashPass(now)) STATUS_ACTIVE else STATUS_INACTIVE
        return """
            [
                {
                   "header": "Dining",
                   "body": $diningStatus
                },
                {
                   "header": "Flash Pass",
                   "body": $flashPassStatus
                },
                {
                   "header": "Parking",
                   "body": $parkingStatus
                }
            ]
        """.trimIndent()
    }

    private fun getClassId(id: String) = "$GOOGLE_WALLET_ISSUER_ID.$GOOGLE_WALLET_IDENTIFIER.$id"
}

private const val STATUS_ACTIVE = "ACTIVE"
private const val STATUS_INACTIVE = "INACTIVE"
private const val GOOGLE_WALLET_APP_ICON_PATH =
    "https://static.sixflags.com/app/images/icons/Icon_Logo_29x29_300-01.png"
private const val GOOGLE_WALLET_ISSUER_ID = "3388000000021442801"
private const val GOOGLE_WALLET_IDENTIFIER = "SixFlagsLoyaltyPassFebruary2022"
private const val DEFAULT_COLOR_CODE = "#B9141A"
