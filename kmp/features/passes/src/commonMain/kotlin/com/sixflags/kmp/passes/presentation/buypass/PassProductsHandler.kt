package com.sixflags.kmp.passes.presentation.buypass

import com.sixflags.kmp.core.domain.pass.model.PassProduct
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * An isolated component used to communicate a [PassProduct] list between view models.
 */
internal class PassProductsHandler {

    private val _productList = MutableStateFlow<List<PassProduct>>(emptyList())
    val productList = _productList.asStateFlow()

    suspend fun postProductList(products: List<PassProduct>) {
        _productList.emit(products)
    }

    suspend fun clearProducts() {
        _productList.emit(emptyList())
    }
}
