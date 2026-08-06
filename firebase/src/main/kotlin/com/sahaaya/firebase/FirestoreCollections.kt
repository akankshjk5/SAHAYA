package com.sahaaya.firebase

/**
 * Every collection and field name Sahaaya reads or writes, in one place.
 *
 * String literals for paths are banned elsewhere in the codebase: a typo in a
 * Firestore path does not fail to compile, it silently reads an empty document,
 * which in a care app means an alert that never arrives. Anything referenced
 * here is documented in docs/FIREBASE.md.
 */
object FirestoreCollections {

    /** `users/{uid}` - identity and role. Readable by the owner and by any
     *  caregiver actively paired with them. */
    const val USERS = "users"

    /** `patients/{uid}` - clinical detail for a patient account. */
    const val PATIENTS = "patients"

    /** `caregivers/{uid}` - caregiver-specific detail. */
    const val CAREGIVERS = "caregivers"

    /** `pairings/{patientId}_{caregiverId}` - the consent record. */
    const val PAIRINGS = "pairings"

    /** `pairingCodes/{code}` - short-lived redemption codes. */
    const val PAIRING_CODES = "pairingCodes"

    /** `patients/{uid}/emergencyContacts/{contactId}` */
    const val EMERGENCY_CONTACTS = "emergencyContacts"

    /**
     * Reserved for Phase 3: `patients/{uid}/events/{eventId}` holds fall,
     * geofence and inactivity events. Declared now so the collection name is
     * fixed before the security rules are written against it.
     */
    const val PATIENT_EVENTS = "events"
}

/** Field names on `users/{uid}`. */
object UserFields {
    const val UID = "uid"
    const val EMAIL = "email"
    const val DISPLAY_NAME = "displayName"
    const val ROLE = "role"
    const val PHONE_NUMBER = "phoneNumber"
    const val PHOTO_URL = "photoUrl"
    const val FCM_TOKENS = "fcmTokens"
    const val CREATED_AT = "createdAt"
    const val UPDATED_AT = "updatedAt"
}

/** Field names on `patients/{uid}`. */
object PatientFields {
    const val UID = "uid"
    const val DATE_OF_BIRTH = "dateOfBirth"
    const val GENDER = "gender"
    const val BLOOD_GROUP = "bloodGroup"
    const val ADDRESS = "address"
    const val DIAGNOSIS_STAGE = "diagnosisStage"
    const val DIAGNOSED_ON = "diagnosedOn"
    const val MEDICAL_NOTES = "medicalNotes"
    const val ALLERGIES = "allergies"
    const val PRIMARY_CAREGIVER_ID = "primaryCaregiverId"
    const val UPDATED_AT = "updatedAt"
}

/** Field names on `caregivers/{uid}`. */
object CaregiverFields {
    const val UID = "uid"
    const val RELATIONSHIP = "relationshipToPatient"
    const val ADDRESS = "address"
    const val AVAILABLE_FOR_ALERTS = "isAvailableForAlerts"
    const val UPDATED_AT = "updatedAt"
}

/** Field names on `pairings/{id}`. */
object PairingFields {
    const val ID = "id"
    const val PATIENT_ID = "patientId"
    const val CAREGIVER_ID = "caregiverId"
    const val PATIENT_NAME = "patientName"
    const val CAREGIVER_NAME = "caregiverName"
    const val STATUS = "status"
    const val CREATED_AT = "createdAt"
    const val REVOKED_AT = "revokedAt"
}

/** Field names on `pairingCodes/{code}`. */
object PairingCodeFields {
    const val CODE = "code"
    const val PATIENT_ID = "patientId"
    const val PATIENT_NAME = "patientName"
    const val CREATED_AT = "createdAt"
    const val EXPIRES_AT = "expiresAt"
    const val REDEEMED_BY = "redeemedByCaregiverId"
}

/** Field names on an emergency contact document. */
object EmergencyContactFields {
    const val ID = "id"
    const val NAME = "name"
    const val PHONE_NUMBER = "phoneNumber"
    const val RELATIONSHIP = "relationship"
    const val PRIORITY = "priority"
    const val IS_PRIMARY = "isPrimary"
}
