package com.example.data.remote

import androidx.annotation.Keep
import com.example.data.local.MosqueEntity
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestoreMosque(
    @DocumentId val id: String = "",
    val name: String = "",
    val area: String = "",
    val address: String = "",
    val city: String = "Kahuta",
    val fajrTime: String = "",
    val zuhrTime: String = "",
    val asrTime: String = "",
    val maghribTime: String = "",
    val ishaTime: String = "",
    val jumuahTime: String = "",
    val active: Boolean = true,
    val version: Long = 1L,
    val updatedByUid: String = "",
    val updatedByEmail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toEntity(isSynced: Boolean = true): MosqueEntity = MosqueEntity(
        id = id,
        name = name,
        area = area,
        address = address,
        city = city,
        fajrTime = fajrTime,
        zuhrTime = zuhrTime,
        asrTime = asrTime,
        maghribTime = maghribTime,
        ishaTime = ishaTime,
        jumuahTime = jumuahTime,
        active = active,
        version = version,
        updatedAtMillis = (updatedAt ?: createdAt)?.toDate()?.time ?: System.currentTimeMillis(),
        updatedByEmail = updatedByEmail,
        isSynced = isSynced
    )
}

@Keep
@IgnoreExtraProperties
data class FirestoreAdminAssignment(
    @DocumentId val id: String = "",
    val email: String = "",
    val displayName: String = "",
    val assignedMosqueId: String = "",
    val assignedMosqueName: String = "",
    val active: Boolean = true,
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface AdminRole {
    data object SignedOut : AdminRole
    data class SuperAdmin(val uid: String, val email: String, val displayName: String) : AdminRole
    data class MosqueAdmin(
        val uid: String,
        val email: String,
        val displayName: String,
        val assignedMosqueId: String,
        val assignedMosqueName: String
    ) : AdminRole
    data class Unauthorized(val uid: String, val email: String, val reason: String) : AdminRole
}
