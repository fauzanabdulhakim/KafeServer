package com.fauzan.kafeserver.model

import com.google.firebase.database.PropertyName

/**
 * Entitas pengguna staf/admin server pada node `Server/{uid}`.
 * Anotasi PropertyName menjaga nama kunci JSON `active` tetap eksplisit di Firebase RTDB.
 */
data class ServerUserModel(
    var uid: String? = null,
    var name: String? = null,
    var phone: String? = null,
    @get:PropertyName("active")
    @set:PropertyName("active")
    var isActive: Boolean = false
)
