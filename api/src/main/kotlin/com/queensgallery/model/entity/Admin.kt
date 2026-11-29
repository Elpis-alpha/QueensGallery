package com.queensgallery.model.entity

/** The owner. How she signs in lives in [AdminAuth]; her signed-in devices in [AdminSession]. */
data class Admin(
    var adminId: Int? = null,
    var adminEmail: String? = null,
    var adminFirstName: String? = null,
    var adminLastName: String? = null,
    var adminStatus: String? = null,
    var adminCreatedAt: String? = null,
    var adminUpdatedAt: String? = null,
)
