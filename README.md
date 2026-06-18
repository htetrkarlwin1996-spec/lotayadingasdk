# Lotaya Dinga Coupon Android SDK

Native Android SDK for generating Lotaya Dinga redeemable gift codes from partner apps.

## Install

For local development, include the module from this repository or build an AAR:

```sh
./gradlew :lotaya-coupon-sdk:assembleRelease
```

The AAR will be generated under:

```text
lotaya-coupon-sdk/build/outputs/aar/
```

## Usage

```kotlin
val sdk = LotayaGiftSdk(
    LotayaGiftSdkConfig(
        appKey = "YOUR_PARTNER_APP_KEY",
        packageName = "io.telemusic.app",
    )
)

sdk.generateCode(
    GenerateGiftCodeParams(
        sourceUserId = "partner_user_123",
        sourceDeviceId = "device_abc_123",
        sourceEmail = "user@example.com",
    )
) { result ->
    when (result) {
        is GenerateGiftCodeResponse.Success -> {
            println("Gift Code: ${result.code}")
            println("Reward Points: ${result.rewardPoints}")
        }
        is GenerateGiftCodeResponse.Error -> {
            println("Error: ${result.message}")
        }
    }
}
```

If you update UI from the callback, switch back to the Android main thread first.

## Security Notes

- The partner app key is a client credential, not a private backend secret.
- The backend must enforce package validation, rate limits, daily limits, one-time redeem, key revoke/rotation, and audit logging.
- Do not include admin keys, private backend secrets, or service-role credentials in Android apps.
