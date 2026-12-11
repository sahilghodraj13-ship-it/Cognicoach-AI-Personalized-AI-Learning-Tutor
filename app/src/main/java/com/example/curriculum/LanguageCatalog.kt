package com.example.curriculum

data class LanguageOption(
    val code: String,       // BCP-47 tag e.g. "mr-IN", "hi-IN", "en-IN", "es-ES"
    val name: String,       // Display name e.g. "Marathi (मराठी)"
    val regionLabel: String // e.g. "Maharashtra, India"
)

object LanguageCatalog {
    val options: List<LanguageOption> = listOf(
        LanguageOption("en-IN", "English (India)", "India"),
        LanguageOption("mr-IN", "Marathi (मराठी)", "Maharashtra, India"),
        LanguageOption("hi-IN", "Hindi (हिन्दी)", "India"),
        LanguageOption("gu-IN", "Gujarati (ગુજરાતી)", "Gujarat, India"),
        LanguageOption("ta-IN", "Tamil (தமிழ்)", "Tamil Nadu, India"),
        LanguageOption("te-IN", "Telugu (తెలుగు)", "Telangana & AP, India"),
        LanguageOption("kn-IN", "Kannada (ಕನ್ನಡ)", "Karnataka, India"),
        LanguageOption("bn-IN", "Bengali (বাংলা)", "West Bengal, India"),
        LanguageOption("ml-IN", "Malayalam (മലയാളം)", "Kerala, India"),
        LanguageOption("pa-IN", "Punjabi (ਪੰਜਾਬੀ)", "Punjab, India"),
        LanguageOption("en-US", "English (US / Global)", "International"),
        LanguageOption("es-ES", "Spanish (Español)", "Spain / Latin America"),
        LanguageOption("fr-FR", "French (Français)", "France / Global"),
        LanguageOption("de-DE", "German (Deutsch)", "Germany"),
        LanguageOption("ar-SA", "Arabic (العربية)", "Middle East / North Africa"),
        LanguageOption("ja-JP", "Japanese (日本語)", "Japan")
    )

    fun byCode(code: String): LanguageOption {
        return options.firstOrNull { it.code.equals(code, ignoreCase = true) }
            ?: LanguageOption(code.ifBlank { "en-IN" }, code.ifBlank { "English (India)" }, "Global")
    }
}
