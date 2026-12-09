package com.atach.barbermanager

/**
 * Domain models for Atach barber availability and owner-only product orders.
 * These models define the app contract; persistence and authorization must be
 * enforced by Firebase Authentication, Firestore Security Rules and trusted backend code.
 */

enum class BarberPresence {
    IN_SHOP,
    AWAY,
    NOT_AT_SHOP
}

enum class AwayReason {
    LUNCH,
    DINNER,
    OTHER_ACTIVITY
}

data class BarberAvailability(
    val workingToday: Boolean,
    val presence: BarberPresence,
    val awayReason: AwayReason? = null,
    val customAwayReason: String? = null,
    val expectedReturnAtEpochMillis: Long? = null
) {
    init {
        require(presence == BarberPresence.AWAY || (awayReason == null && customAwayReason == null && expectedReturnAtEpochMillis == null)) {
            "Away details are only valid while the barber is away."
        }
        require(customAwayReason == null || customAwayReason.length <= 40) {
            "Custom away reason must be 40 characters or fewer."
        }
    }
}

enum class HairOilOrderStatus {
    NEW,
    CONTACTED,
    CONFIRMED,
    CANCELLED,
    FULFILLED
}

/**
 * Customer-facing order data deliberately contains no customer-name field.
 * Only the primary owner account (barber account 1) may read order documents.
 * Enforce this on the server with Firestore Security Rules; UI filtering is not security.
 */
data class HairOilOrder(
    val orderId: String,
    val phoneNumber: String,
    val status: HairOilOrderStatus = HairOilOrderStatus.NEW,
    val createdAtEpochMillis: Long = 0L
) {
    init {
        require(phoneNumber.isNotBlank() && phoneNumber.all(Char::isDigit)) {
            "Phone number must contain digits only."
        }
        require(phoneNumber.length in 8..15) {
            "Phone number length is invalid."
        }
    }
}

/**
 * Account numbers are display identifiers only. Never use this value as proof
 * of identity or authorization; resolve the signed-in Firebase UID and trusted role.
 */
object AtachAccountPolicy {
    const val BARBER_COUNT = 4
    const val PRIMARY_OWNER_ACCOUNT_NUMBER = 1
}
