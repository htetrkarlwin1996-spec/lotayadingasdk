package app.lotayadinga.coupon

sealed class GenerateGiftCodeResponse {
    data class Success(
        val existing: Boolean,
        val code: String,
        val rewardPoints: Int,
        val expiresAt: String?,
        val sourceApp: SourceApp,
        val redeemMessage: String,
    ) : GenerateGiftCodeResponse()

    data class Error(
        val message: String,
    ) : GenerateGiftCodeResponse()
}

data class SourceApp(
    val id: Int,
    val name: String,
)
