package com.example.data

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private const val BOOTSTRAP_ADMIN_EMAIL = "mk68990867@gmail.com"
private val VALID_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]+$")

class EpdsRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    fun isBootstrapAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
    }

    suspend fun ensureUserProfile(
        uid: String,
        displayName: String,
        email: String
    ): Result<Unit> {
        val path = "users/$uid"
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid) { "Signed-in account changed." }
            val safeName = displayName.trim().ifBlank { email.substringBefore("@").ifBlank { "Creator" } }.take(80)
            val safeEmail = email.trim().take(120)
            require(safeEmail.length >= 3) { "A verified Google email is required." }

            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "firstVideoUsed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else if (existing.getString("displayName") != safeName && safeName.isNotBlank()) {
                docRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> =
        db.collection("users").document(uid)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else null
            }
            .catch { error ->
                val root = error.unwrapFirestoreError()
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(root, OperationType.GET, "users/$uid")
                }
                throw error
            }

    fun observeIsAdmin(uid: String): Flow<Boolean> =
        db.collection("admins").document(uid)
            .snapshots()
            .map { snapshot -> isBootstrapAdmin() || snapshot.exists() }
            .catch { error ->
                val root = error.unwrapFirestoreError()
                if (isBootstrapAdmin()) {
                    emit(true)
                } else {
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.GET, "admins/$uid")
                    }
                    emit(false)
                }
            }

    fun observeUserOrders(uid: String): Flow<List<EditingOrder>> =
        db.collection("orders")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(EditingOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val root = error.unwrapFirestoreError()
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(root, OperationType.LIST, "orders")
                }
                throw error
            }

    fun observeAllOrders(uid: String): Flow<List<EditingOrder>> =
        db.collection("orders")
            .snapshots()
            .map { snap ->
                snap.toObjects(EditingOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val root = error.unwrapFirestoreError()
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(root, OperationType.LIST, "orders")
                }
                throw error
            }

    suspend fun submitOrder(
        videoType: VideoType,
        priceTier: PriceTier,
        videoLink: String,
        details: String,
        paymentRef: String
    ): Result<String> {
        var path = "orders"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser ?: error("Please sign in with Google first.")
            val trimmedLink = videoLink.trim()
            val trimmedDetails = details.trim()
            val trimmedRef = paymentRef.trim().take(80)

            require(trimmedLink.length in 8..500 && (trimmedLink.startsWith("http://") || trimmedLink.startsWith("https://"))) {
                "Please enter a valid http:// or https:// video link."
            }
            require(trimmedDetails.length in 5..1500) {
                "Please add at least 5 characters describing your edit."
            }

            val userRef = db.collection("users").document(uid)
            val profileSnap = userRef.get().await()
            val alreadyUsedFree = profileSnap.getBoolean("firstVideoUsed") ?: false
            val displayName = (user.displayName ?: user.email?.substringBefore("@") ?: "Creator")
                .trim().ifBlank { "Creator" }.take(80)
            val email = (user.email ?: "").trim().take(120)
            require(email.length >= 3) { "Account email missing." }

            if (!profileSnap.exists()) {
                userRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to displayName,
                        "email" to email,
                        "firstVideoUsed" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            if (priceTier == PriceTier.FIRST_FREE && alreadyUsedFree) {
                return Result.failure(IllegalStateException("Your FREE 1st Video has already been redeemed. Please choose Short Video ($2) or Long Video ($6)."))
            }

            val orderRef = db.collection("orders").document()
            path = orderRef.path
            val paymentStatus = when {
                priceTier == PriceTier.FIRST_FREE -> PaymentStatus.FREE_CLAIM.name
                trimmedRef.isNotBlank() -> PaymentStatus.PAID_SUBMITTED.name
                else -> PaymentStatus.PENDING.name
            }

            val payload = mapOf(
                "userId" to uid,
                "clientName" to displayName,
                "clientEmail" to email,
                "videoType" to videoType.name,
                "priceTier" to priceTier.name,
                "amountUsd" to priceTier.amountUsd,
                "videoLink" to trimmedLink,
                "details" to trimmedDetails,
                "paymentMethod" to "GOOGLE_PAY",
                "paymentRef" to trimmedRef,
                "paymentStatus" to paymentStatus,
                "status" to OrderStatus.PENDING.name,
                "deliveryTime" to "",
                "teamRemarks" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            if (priceTier == PriceTier.FIRST_FREE) {
                db.runBatch { batch ->
                    batch.set(orderRef, payload)
                    batch.update(
                        userRef,
                        mapOf(
                            "firstVideoUsed" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }.await()
            } else {
                orderRef.set(payload).await()
            }

            Result.success(orderRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelOrder(orderId: String): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            require(orderId.isNotBlank()) { "Order ID missing." }
            db.collection("orders").document(orderId).update(
                mapOf(
                    "status" to OrderStatus.CANCELLED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOrderByAdmin(
        orderId: String,
        status: OrderStatus,
        paymentStatus: PaymentStatus,
        deliveryTime: String,
        teamRemarks: String
    ): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            require(orderId.isNotBlank()) { "Order ID missing." }
            db.collection("orders").document(orderId).update(
                mapOf(
                    "status" to status.name,
                    "paymentStatus" to paymentStatus.name,
                    "deliveryTime" to deliveryTime.trim().take(120),
                    "teamRemarks" to teamRemarks.trim().take(1000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeUserProSubscription(uid: String): Flow<ProSubscription?> =
        db.collection("pro_subscriptions").document(uid)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(ProSubscription::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else null
            }
            .catch { error ->
                val root = error.unwrapFirestoreError()
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(root, OperationType.GET, "pro_subscriptions/$uid")
                }
                throw error
            }

    fun observeAllProSubscriptions(uid: String): Flow<List<ProSubscription>> =
        db.collection("pro_subscriptions")
            .snapshots()
            .map { snap ->
                snap.toObjects(ProSubscription::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val root = error.unwrapFirestoreError()
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(root, OperationType.LIST, "pro_subscriptions")
                }
                throw error
            }

    suspend fun activateProPlan(
        planType: ProPlanType,
        paymentRef: String
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val path = "pro_subscriptions/$uid"
        return try {
            val user = auth.currentUser ?: error("Please sign in with Google first.")
            val displayName = (user.displayName ?: user.email?.substringBefore("@") ?: "Creator")
                .trim().ifBlank { "Creator" }.take(80)
            val email = (user.email ?: "").trim().take(120)
            require(email.length >= 3) { "Account email missing." }
            val refTrimmed = paymentRef.trim().take(80)

            val docRef = db.collection("pro_subscriptions").document(uid)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "planType" to planType.name,
                        "priceDisplay" to planType.priceDisplay,
                        "paymentRef" to refTrimmed,
                        "planStatus" to "ACTIVE",
                        "prioritySupport" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "userName" to displayName,
                        "userEmail" to email,
                        "planType" to planType.name,
                        "priceDisplay" to planType.priceDisplay,
                        "paymentMethod" to "GOOGLE_PAY",
                        "paymentRef" to refTrimmed,
                        "planStatus" to "ACTIVE",
                        "prioritySupport" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProStatusByAdmin(
        targetUserId: String,
        newStatus: String
    ): Result<Unit> {
        val path = "pro_subscriptions/$targetUserId"
        return try {
            requireUserId()
            require(newStatus in listOf("ACTIVE", "EXPIRED", "CANCELLED")) { "Invalid Pro status." }
            db.collection("pro_subscriptions").document(targetUserId).update(
                mapOf(
                    "planStatus" to newStatus,
                    "prioritySupport" to (newStatus == "ACTIVE"),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeProSupportConfig(uid: String): Flow<ProSupportConfig?> =
        db.collection("app_config").document("pro_support")
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(ProSupportConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else null
            }
            .catch { error ->
                val root = error.unwrapFirestoreError()
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(root, OperationType.GET, "app_config/pro_support")
                }
                emit(null)
            }

    suspend fun saveProSupportConfig(urgentEmail: String, slaNote: String): Result<Unit> {
        val path = "app_config/pro_support"
        return try {
            requireUserId()
            val cleanEmail = urgentEmail.trim().take(120)
            val cleanSla = slaNote.trim().take(200)
            require(cleanEmail.length >= 3 && cleanEmail.contains("@")) {
                "Enter a valid urgent support email address."
            }
            require(cleanSla.length >= 2) { "Enter an SLA response note." }
            db.collection("app_config").document("pro_support").set(
                mapOf(
                    "urgentEmail" to cleanEmail,
                    "slaNote" to cleanSla,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserMessages(uid: String): Flow<List<ContactMessage>> =
        db.collection("contact_messages")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(ContactMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val root = error.unwrapFirestoreError()
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(root, OperationType.LIST, "contact_messages")
                }
                throw error
            }

    fun observeAllMessages(uid: String): Flow<List<ContactMessage>> =
        db.collection("contact_messages")
            .snapshots()
            .map { snap ->
                snap.toObjects(ContactMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val root = error.unwrapFirestoreError()
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(root, OperationType.LIST, "contact_messages")
                }
                throw error
            }

    suspend fun submitContactMessage(
        subject: String,
        message: String,
        inquiryType: InquiryType
    ): Result<Unit> {
        var path = "contact_messages"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser ?: error("Please sign in with Google first.")
            val cleanSubject = subject.trim().take(120)
            val cleanMessage = message.trim().take(1500)
            require(cleanSubject.length >= 2) { "Please add a short subject." }
            require(cleanMessage.length >= 5) { "Please write at least 5 characters in your message." }
            val senderName = (user.displayName ?: user.email?.substringBefore("@") ?: "Creator")
                .trim().ifBlank { "Creator" }.take(80)
            val senderEmail = (user.email ?: "").trim().take(120)
            require(senderEmail.length >= 3) { "Account email missing." }

            val docRef = db.collection("contact_messages").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "senderName" to senderName,
                    "senderEmail" to senderEmail,
                    "subject" to cleanSubject,
                    "message" to cleanMessage,
                    "inquiryType" to inquiryType.name,
                    "msgStatus" to MessageStatus.NEW.name,
                    "adminNote" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMessageByAdmin(
        messageId: String,
        status: MessageStatus,
        adminNote: String
    ): Result<Unit> {
        val path = "contact_messages/$messageId"
        return try {
            requireUserId()
            db.collection("contact_messages").document(messageId).update(
                mapOf(
                    "msgStatus" to status.name,
                    "adminNote" to adminNote.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeAdmins(uid: String): Flow<List<AdminMember>> =
        db.collection("admins")
            .snapshots()
            .map { snap ->
                snap.toObjects(AdminMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val root = error.unwrapFirestoreError()
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(root, OperationType.LIST, "admins")
                }
                throw error
            }

    suspend fun addAdminMember(targetUid: String, label: String): Result<Unit> {
        val cleanUid = targetUid.trim()
        val path = "admins/$cleanUid"
        return try {
            val actorUid = requireUserId()
            require(cleanUid.length in 1..128 && VALID_ID_REGEX.matches(cleanUid)) {
                "Enter a valid Firebase UID (letters, numbers, _ or -)."
            }
            val cleanLabel = label.trim().take(80)
            require(cleanLabel.isNotBlank()) { "Add a team member label (e.g. Lead Editor)." }
            db.collection("admins").document(cleanUid).set(
                mapOf(
                    "adminUid" to cleanUid,
                    "label" to cleanLabel,
                    "addedBy" to actorUid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeAdminMember(targetUid: String): Result<Unit> {
        val path = "admins/$targetUid"
        return try {
            requireUserId()
            db.collection("admins").document(targetUid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
