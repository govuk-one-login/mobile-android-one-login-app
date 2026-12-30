package uk.gov.onelogin.features.featureflags.data

import uk.gov.android.featureflags.FeatureFlag

/**
 * Enables sending Android hardware key attestation evidence with the client attestation
 * request, and allows the request to proceed without a Play Integrity based App Check token.
 *
 * Driven by `featureFlags.keyAttestationEnabled` in the app info response, so it is only
 * turned on once the back end verifies hardware key attestation.
 */
enum class KeyAttestationFeatureFlag(override val id: String = "Key Attestation Enabled") :
    FeatureFlag {
    ENABLED,
}
