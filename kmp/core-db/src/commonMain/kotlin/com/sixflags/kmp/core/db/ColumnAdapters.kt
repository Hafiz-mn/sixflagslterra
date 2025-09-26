package com.sixflags.kmp.core.db

import app.cash.sqldelight.adapter.primitive.IntColumnAdapter

/**
 * A custom Adapter to map a List<String> to String for the `modifierIds` property on a [BagItemDbModel]
 */
val bagItemAdapter = BagItemDbModel.Adapter(
    modifiersAdapter = MenuItemModifierListAdapter,
)

val orderItemAdapter = FoodOrderItemDbModel.Adapter(
    modifiersAdapter = StringListAdapter,
)

val folioAdapter = FolioDbModel.Adapter(
    parkIdsAdapter = IntListAdapter,
    homeParkIdAdapter = IntColumnAdapter,
)

val folioRedeemableAdapter = FolioRedeemableDbModel.Adapter(
    validRangeAdapter = DateTimeRangeColumnAdapter,
)

val gamingReservationAdapter = GamingReservationDbModel.Adapter(
    ageAdapter = IntColumnAdapter,
    stationTypeAdapter = IntColumnAdapter,
)
