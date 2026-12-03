### App Integrity

As part of the login process [Firebase App Check](https://firebase.google.com/docs/app-check/android/play-integrity-provider) is used in conjunction with some backend 
functions to make sure we are dealing with a legitimate version of the app.

So, to run the production or integration variant of the app, you'll need to install a release build
from Google Play.

To build and debug locally, you'll need to use the build or staging variant of the app with a [debug App Check token]:

1. Get debug App Check tokens for the build and staging environments.
   
   These are debug secrets and will need to be acquired via the relevant internal channels (see
   [how to get a debug App Check token (internal)]).

2. Add the tokens to your local `~/.gradle/gradle.properties`

```properties
# ~/.gradle/gradle.properties

debugBuildAppCheckToken=<your app check token for the build environment>
debugStagingAppCheckToken=<your app check token for the staging environment>
```

Note that the app should build if there is an empty or 'dummy' string in the `gradle.properties` file.

[debug App Check token]: https://firebase.google.com/docs/app-check/android/debug-provider
[how to get a debug App Check token (internal)]: https://govukverify.atlassian.net/wiki/x/EYB4FQE
### Hardware key attestation (GrapheneOS and other non-Google-certified operating systems)

Firebase App Check relies on Play Integrity, which requires Google Play services and rejects
operating systems that are not Google certified, such as [GrapheneOS], even when they are
running with a locked bootloader and verified boot. To support those users, the app follows the
[GrapheneOS attestation compatibility guide] and can additionally send Android
[hardware key attestation] evidence with the client attestation request.

This is controlled by the `keyAttestationEnabled` feature flag in the app info response
(`KeyAttestationFeatureFlag.ENABLED`, defaults to off). When it is on:

- Before calling the client attestation endpoint, the app generates a short-lived EC P-256 key in
  StrongBox (or the TEE when StrongBox is unavailable) with an attestation challenge equal to the
  [RFC 7638] SHA-256 JWK thumbprint of the proof-of-possession public key in the request body.
- The resulting certificate chain is sent in the `X-Android-Key-Attestation` header as comma
  separated Base64 DER certificates, leaf first, alongside the existing `X-Firebase-AppCheck`
  header.
- If an App Check token cannot be obtained (for example because Google Play services are not
  installed), the request is still sent, with hardware key attestation evidence only. If neither
  is available the request is not sent and an `APP_CHECK_FAILED` error is returned, as before.

#### Back end requirements

The back end must accept either form of evidence. To verify `X-Android-Key-Attestation`, it
should follow the [GrapheneOS attestation compatibility guide]:

1. Validate the certificate chain signatures up to a Google hardware attestation root and check
   every certificate against Google's [attestation revocation list] (fetched periodically).
2. Check that `attestationChallenge` equals the JWK thumbprint of the key in the request body.
3. Check `attestationSecurityLevel`/`keymasterSecurityLevel` are `TrustedEnvironment` or
   `StrongBox`.
4. Check `attestationApplicationId` contains the package `uk.gov.onelogin` and the expected
   signing certificate digest(s) (and, optionally, a minimum version code).
5. Check `rootOfTrust.deviceLocked` is true and `verifiedBootState` is:
   - `Verified` (the stock, Google-certified OS), or
   - `SelfSigned` **and** the lowercase hex `verifiedBootKey` is in the allow list of verified
     boot keys published at <https://grapheneos.org/attestation.json>.
6. Keep that allow list up to date: download `attestation.json` and `attestation.json.sig`
   regularly, verify the signature with
   `ssh-keygen -Y verify -f allowed_signers -I contact@grapheneos.org -n "attestation keys" -s attestation.json.sig < attestation.json`
   using <https://grapheneos.org/allowed_signers>, reject any list whose `timestamp` is older than
   the last accepted one, and follow key rotation via `allowed_signers.sig`.
7. Optionally enforce a minimum `osPatchLevel`/`vendorPatchLevel`; these are accurate on
   GrapheneOS.

Only enable `keyAttestationEnabled` in an environment once its back end performs these checks.

[GrapheneOS]: https://grapheneos.org/
[GrapheneOS attestation compatibility guide]: https://grapheneos.org/articles/attestation-compatibility-guide
[hardware key attestation]: https://developer.android.com/privacy-and-security/security-key-attestation
[attestation revocation list]: https://android.googleapis.com/attestation/status
[RFC 7638]: https://www.rfc-editor.org/rfc/rfc7638
