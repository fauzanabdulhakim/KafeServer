package com.fauzan.kafeserver.model

import com.google.firebase.database.PropertyName

/**
 * Model item menu makanan beserta opsi ukuran, tambahan (addon), penilaian, dan status stok.
 * Anotasi PropertyName menjaga kunci JSON `available` tetap eksplisit dan kompatibel dengan aplikasi pelanggan Kafe.
 */
data class FoodModel(
    var key: String? = null,
    var name: String? = null,
    var image: String? = null,
    var id: String? = null,
    var description: String? = null,
    var price: Long? = 0L,
    var addon: MutableList<AddonModel>? = null,
    var size: MutableList<SizeModel>? = null,
    var ratingValue: Double? = 0.0,
    var ratingCount: Long? = 0L,
    var userSelectedAddon: MutableList<AddonModel>? = null,
    var userSelectedSize: SizeModel? = null,
    var positionInList: Int = -1,
    @get:PropertyName("available")
    @set:PropertyName("available")
    var isAvailable: Boolean = true
)
