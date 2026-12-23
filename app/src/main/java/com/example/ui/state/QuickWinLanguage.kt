package com.example.ui.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.QuickWinLocalStore

enum class QuickWinAppLanguage(val code: String, val label: String) {
    ENGLISH("en", "English"),
    HINDI("hi", "हिन्दी"),
    GUJARATI("gu", "ગુજરાતી")
}

/** App-owned language preference. External ads, video players and websites are never passed through this translator. */
object QuickWinLanguage {
    var current by mutableStateOf(QuickWinAppLanguage.ENGLISH)
        private set

    fun initialize() {
        val saved = QuickWinLocalStore.preferences()?.getString("app_language", "en") ?: "en"
        current = QuickWinAppLanguage.values().firstOrNull { it.code == saved } ?: QuickWinAppLanguage.ENGLISH
    }

    fun select(language: QuickWinAppLanguage) {
        current = language
        QuickWinLocalStore.preferences()?.edit()?.putString("app_language", language.code)?.apply()
    }

    fun text(english: String): String {
        if (current == QuickWinAppLanguage.ENGLISH) return english
        val translated = when (current) {
            QuickWinAppLanguage.HINDI -> hindi[english]
            QuickWinAppLanguage.GUJARATI -> gujarati[english]
            QuickWinAppLanguage.ENGLISH -> null
        }
        return translated ?: english
    }

    private val hindi = mapOf(
        "Home Screen" to "होम स्क्रीन", "Withdrawal Request" to "निकासी अनुरोध",
        "Transaction History" to "लेन-देन इतिहास", "Terms and Conditions" to "नियम और शर्तें",
        "Terms & Conditions" to "नियम और शर्तें", "Contact Us" to "संपर्क करें",
        "Wallet" to "वॉलेट", "Transfer / Withdrawal" to "ट्रांसफर / निकासी",
        "Language" to "भाषा", "Quick Access" to "त्वरित पहुँच", "7-Task Challenge" to "7-टास्क चुनौती", "Complete all 7 tasks and submit to earn $0.07." to "सभी 7 टास्क पूरे करें और $0.07 कमाने के लिए सबमिट करें।", "Withdrawal" to "निकासी", "Hello" to "नमस्ते", "Sign Out (Demo)" to "साइन आउट",
        "Hello" to "नमस्ते", "Your Effort Has a Value." to "आपकी मेहनत का मूल्य है।",
        "Ready to complete your 7-task QUICK WIN cycle?" to "अपना 7-टास्क QUICK WIN चक्र पूरा करने के लिए तैयार हैं?",
        "WALLET BALANCE" to "वॉलेट बैलेंस", "AVAILABLE BALANCE" to "उपलब्ध बैलेंस",
        "NEW USER" to "नया उपयोगकर्ता", "Available Balance" to "उपलब्ध बैलेंस",
        "Withdrawal Details" to "निकासी विवरण", "Quick Select ($)" to "त्वरित चयन ($)",
        "Minimum" to "न्यूनतम", "Maximum" to "अधिकतम", "Final Submit" to "अंतिम सबमिट",
        "FINAL STEP" to "अंतिम चरण", "All 7 Tasks Completed! Review your details and claim your reward." to "सभी 7 टास्क पूरे! विवरण जाँचें और अपना रिवॉर्ड प्राप्त करें।",
        "Final Details" to "अंतिम विवरण", "Your Name" to "आपका नाम",
        "Mobile Number or Email" to "मोबाइल नंबर या ईमेल", "Message (Optional)" to "संदेश (वैकल्पिक)",
        "Submit & Claim Reward" to "सबमिट करें और रिवॉर्ड प्राप्त करें",
        "Please wait..." to "कृपया प्रतीक्षा करें...", "Transfer Successful" to "ट्रांसफर सफल",
        "Continue to Task 1" to "टास्क 1 पर जाएँ", "Congratulations!" to "बधाई हो!",
        "has been added to Pending Rewards." to "पेंडिंग रिवॉर्ड में जोड़ दिया गया है।",
        "Continue" to "जारी रखें", "Task" to "टास्क", "of" to "में से",
        "Watch this video inside QUICK WIN" to "यह वीडियो QUICK WIN में देखें",
        "Video Status: Completed" to "वीडियो स्थिति: पूरा हुआ",
        "Complete the required ads in order" to "ज़रूरी विज्ञापन क्रम से पूरे करें"
    )

    private val gujarati = mapOf(
        "Home Screen" to "હોમ સ્ક્રીન", "Withdrawal Request" to "ઉપાડની વિનંતી",
        "Transaction History" to "ટ્રાન્ઝેક્શન ઇતિહાસ", "Terms and Conditions" to "નિયમો અને શરતો",
        "Terms & Conditions" to "નિયમો અને શરતો", "Contact Us" to "અમારો સંપર્ક કરો",
        "Wallet" to "વોલેટ", "Transfer / Withdrawal" to "ટ્રાન્સફર / ઉપાડ",
        "Language" to "ભાષા", "Quick Access" to "ઝડપી ઍક્સેસ", "7-Task Challenge" to "7-ટાસ્ક ચેલેન્જ", "Complete all 7 tasks and submit to earn $0.07." to "બધા 7 ટાસ્ક પૂર્ણ કરો અને $0.07 મેળવવા સબમિટ કરો.", "Withdrawal" to "ઉપાડ", "Hello" to "નમસ્તે", "Sign Out (Demo)" to "સાઇન આઉટ",
        "Your Effort Has a Value." to "તમારી મહેનતનું મૂલ્ય છે.",
        "Ready to complete your 7-task QUICK WIN cycle?" to "તમારું 7-ટાસ્ક QUICK WIN ચક્ર પૂર્ણ કરવા તૈયાર છો?",
        "WALLET BALANCE" to "વોલેટ બેલેન્સ", "AVAILABLE BALANCE" to "ઉપલબ્ધ બેલેન્સ",
        "NEW USER" to "નવા વપરાશકર્તા", "Available Balance" to "ઉપલબ્ધ બેલેન્સ",
        "Withdrawal Details" to "ઉપાડની વિગતો", "Quick Select ($)" to "ઝડપી પસંદગી ($)",
        "Minimum" to "લઘુત્તમ", "Maximum" to "મહત્તમ", "Final Submit" to "અંતિમ સબમિટ",
        "FINAL STEP" to "અંતિમ પગલું", "All 7 Tasks Completed! Review your details and claim your reward." to "બધા 7 ટાસ્ક પૂર્ણ! વિગતો તપાસો અને તમારું રિવોર્ડ મેળવો.",
        "Final Details" to "અંતિમ વિગતો", "Your Name" to "તમારું નામ",
        "Mobile Number or Email" to "મોબાઇલ નંબર અથવા ઇમેઇલ", "Message (Optional)" to "સંદેશ (વૈકલ્પિક)",
        "Submit & Claim Reward" to "સબમિટ કરો અને રિવોર્ડ મેળવો",
        "Please wait..." to "કૃપા કરીને રાહ જુઓ...", "Transfer Successful" to "ટ્રાન્સફર સફળ",
        "Continue to Task 1" to "ટાસ્ક 1 પર જાઓ", "Congratulations!" to "અભિનંદન!",
        "has been added to Pending Rewards." to "પેન્ડિંગ રિવોર્ડમાં ઉમેરવામાં આવ્યું છે.",
        "Continue" to "આગળ વધો", "Task" to "ટાસ્ક", "of" to "માંથી",
        "Watch this video inside QUICK WIN" to "આ વીડિયો QUICK WIN માં જુઓ",
        "Video Status: Completed" to "વીડિયોની સ્થિતિ: પૂર્ણ",
        "Complete the required ads in order" to "જરૂરી જાહેરાતો ક્રમમાં પૂર્ણ કરો"
    )
}
