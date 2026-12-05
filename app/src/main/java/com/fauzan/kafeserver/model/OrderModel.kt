package com.fauzan.kafeserver.model

import com.google.firebase.database.PropertyName

/**
 * Model pesanan pelanggan yang merepresentasikan detail transaksi dan status pemrosesan dapur.
 * Anotasi PropertyName menjaga kunci JSON `cod` tetap eksplisit dan kompatibel dengan aplikasi pelanggan Kafe.
 */
data class OrderModel(
    var key: String? = null,
    var userId: String? = null,
    var userName: String? = null,
    var userPhone: String? = null,
    var shippingAddress: String? = null,
    var comment: String? = null,
    var transactionId: String? = null,
    var lat: Double = 0.0,
    var lng: Double = 0.0,
    var totalPayment: Double = 0.0,
    var finalPayment: Double = 0.0,
    @get:PropertyName("cod")
    @set:PropertyName("cod")
    var isCod: Boolean = false,
    var discount: Int = 0,
    var cartItemList: MutableList<CartItem>? = null,
    var createDate: Long = 0L,
    var orderNumber: String? = null,
    var orderStatus: Int = 0
)
