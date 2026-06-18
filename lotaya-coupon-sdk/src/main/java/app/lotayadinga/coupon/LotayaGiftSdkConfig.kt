package app.lotayadinga.coupon

data class LotayaGiftSdkConfig(
    val appKey: String,
    val packageName: String? = null,
    val baseUrl: String = "https://api.lotayadinga.app/api",
    val timeoutMs: Long = 15_000,
)
