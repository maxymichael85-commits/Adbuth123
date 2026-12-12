package com.example.data.ai

data class AiConciergeResponse(
    val content: String,
    val isPlaceholder: Boolean,
    val firebaseNotice: String
)

data class SafetyModerationVerdict(
    val flagged: Boolean,
    val reason: String,
    val requiresHumanReview: Boolean,
    val firebaseNotice: String
)

interface AiRepository {
    suspend fun generateRecommendations(
        interests: List<String>,
        city: String,
        accountMode: String
    ): AiConciergeResponse

    suspend fun askAssistant(
        prompt: String,
        accountMode: String,
        contextSummary: String
    ): AiConciergeResponse

    suspend fun screenMessageForSafety(messageText: String): SafetyModerationVerdict
}

class PlaceholderAiRepository : AiRepository {

    private val notice =
        "Sample AI preview: live Gemini responses require enabling Firebase AI Logic in AI Studio."

    override suspend fun generateRecommendations(
        interests: List<String>,
        city: String,
        accountMode: String
    ): AiConciergeResponse {
        val interestText = interests.take(3).joinToString(", ").ifBlank { "Coffee, Culture & Co-Working" }
        val response = if (accountMode == "PROVIDER") {
            "Sample Provider Growth Brief ($city):\n" +
                "• Peak demand windows: Thu–Sun 5:30 PM – 9:00 PM for Culture & Conversation.\n" +
                "• Tip: Adding 2h public-venue packages and keeping 'Available Now' active improves search visibility by ~22%.\n" +
                "• Commission comparison: Premium reduces platform fee from 18% to 10%."
        } else {
            "Sample Concierge Matches for $city ($interestText):\n" +
                "1. Meera Nair — Chamber music, gallery previews & NCPA public lounge sessions (4.97★).\n" +
                "2. Arjun Malhotra — Kala Ghoda Art Deco walks & specialty pour-over coffee (4.94★).\n" +
                "3. Mumbai Sunset Vinyl & Espresso Salon — 3 group seats remaining this Saturday."
        }
        return AiConciergeResponse(
            content = response,
            isPlaceholder = true,
            firebaseNotice = notice
        )
    }

    override suspend fun askAssistant(
        prompt: String,
        accountMode: String,
        contextSummary: String
    ): AiConciergeResponse {
        val q = prompt.lowercase()
        val reply = when {
            "commission" in q || "earn" in q || "payout" in q ->
                "Sample Concierge Answer: Free providers pay an admin-configured 18% platform commission, while Premium providers pay 10% with ₹0 UPI payout fees and ₹500 minimum withdrawal. Net earnings settle after two-way session completion confirmation."
            "cancel" in q || "refund" in q ->
                "Sample Concierge Answer: Early cancellations (>12h before session) receive a 100% refund. Later cancellations follow country policy (50% in India). Provider cancellations always refund 100%."
            "safe" in q || "sos" in q || "verify" in q || "kyc" in q ->
                "Sample Concierge Answer: Every adult (18+) must verify government ID & selfie liveness before booking. In-person sessions prioritize verified public meeting venues, 6-digit check-in PINs, and consent-based SOS trusted contact alerts."
            "subscription" in q || "premium" in q ->
                "Sample Concierge Answer: Premium includes a 7-day trial, ad-free Home discovery, 5% cashback (30-day expiry) for customers, and priority search visibility + lower 10% commission for providers."
            else ->
                "Sample Concierge Answer ($accountMode Mode): I can help you compare verified companions in $contextSummary, explain INR commission & cancellation rules, suggest safe public venues, or optimize your provider schedule."
        }
        return AiConciergeResponse(
            content = reply,
            isPlaceholder = true,
            firebaseNotice = notice
        )
    }

    override suspend fun screenMessageForSafety(messageText: String): SafetyModerationVerdict {
        val lower = messageText.lowercase()
        val suspicious = listOf("whatsapp", "telegram", "cash outside", "pay direct", "escort", "otp", "bank password")
            .firstOrNull { it in lower }
        return if (suspicious != null) {
            SafetyModerationVerdict(
                flagged = true,
                reason = "Flagged for human Trust & Safety review (off-platform contact/payment or restricted term: '$suspicious'). AI never issues bans automatically.",
                requiresHumanReview = true,
                firebaseNotice = notice
            )
        } else {
            SafetyModerationVerdict(
                flagged = false,
                reason = "Passed sample pre-send policy check.",
                requiresHumanReview = false,
                firebaseNotice = notice
            )
        }
    }
}
