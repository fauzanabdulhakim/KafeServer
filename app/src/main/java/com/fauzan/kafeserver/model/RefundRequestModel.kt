package com.fauzan.kafeserver.model

import com.google.firebase.database.PropertyName

/**
 * Model permintaan pengembalian dana (refund) bebas data kartu sensitif (patuh PCI DSS)
 * untuk operasional dapur dan admin merchant.
 * Anotasi PropertyName menjaga kunci JSON `done` konsisten dengan pembaruan di RefundFragment dan aplikasi Kafe.
 */
data class RefundRequestModel @JvmOverloads constructor(
    var orderNumber: String? = null,
    var name: String? = null,
    var phone: String? = null,
    var amount: Double = 0.0,
    var reason: String? = null,
    var transactionId: String? = null,
    var status: String = "PENDING",
    @get:PropertyName("done")
    @set:PropertyName("done")
    var isDone: Boolean = false,
    var requestDate: Long = System.currentTimeMillis()
)
