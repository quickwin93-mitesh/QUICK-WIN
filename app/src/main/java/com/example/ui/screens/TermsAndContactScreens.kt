
package com.example.ui.screens

import com.example.ui.state.QuickWinLanguage

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Subject
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.data.model.ContactInquiry
import com.example.data.model.TermsLanguage
import com.example.data.model.UserProfile
import com.example.ui.components.DemoPrototypeBanner
import com.example.ui.components.EmeraldPrimaryButton
import com.example.ui.components.NavyTextField
import com.example.ui.components.QuickWinBackTopBar
import com.example.ui.state.UiActionFeedback
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateLight

private data class TermsSection(
    val heading: String,
    val body: String
)

@Composable
fun TermsAndConditionsScreen(
    onBackClick: () -> Unit
) {
    var selectedLanguage by rememberSaveable {
        mutableStateOf(TermsLanguage.ENGLISH)
    }

    val englishSections = remember {
        listOf(
            TermsSection(
                heading = "1. UI Prototype & Demo Disclaimer",
                body = "QUICK WIN is strictly a mobile application UI prototype created for visual and workflow demonstration. All coins, balances, task rewards, and withdrawal entries are simulated demo data with zero real-world monetary value."
            ),
            TermsSection(
                heading = "2. No Real Payments or Cash Rewards",
                body = "This prototype does not process real UPI payouts, bank transfers, advertisements, or cash-redeemable rewards. Submitting a withdrawal request only creates a demo entry in your in-session Transaction History."
            ),
            TermsSection(
                heading = "3. Account Information & Security",
                body = "Registration and login forms operate in temporary session memory only. No live database is connected and real passwords are never stored. Please do not enter sensitive financial PINs or real banking credentials."
            ),
            TermsSection(
                heading = "4. Sequential Tasks (Task 1 to Task 7)",
                body = "New users start with a $0.00 Available Balance. Each completed task adds $0.01 to Pending Rewards. After all 7 tasks and one successful Submit, $0.07 moves to Available Balance."
            ),
            TermsSection(
                heading = "5. Demo Withdrawal Request Limits",
                body = "Withdrawal requests are limited to $20.00–$100.00, with a maximum of one request per calendar day. Requests require manual review. This testing build does not process live payouts."
            )
        )
    }

    val hindiSections = remember {
        listOf(
            TermsSection(
                heading = "1. यूआई प्रोटोटाइप और डेमो अस्वीकरण",
                body = "QUICK WIN केवल डिज़ाइन और कार्यप्रणाली दिखाने के लिए बनाया गया एक मोबाइल ऐप UI प्रोटोटाइप है। ऐप में दिखाए गए सभी कॉइन, वॉलेट बैलेंस, टास्क और ट्रांज़ैक्शन केवल डेमो डेटा हैं और इनका कोई वास्तविक नकद मूल्य नहीं है।"
            ),
            TermsSection(
                heading = "2. कोई वास्तविक भुगतान या नकद इनाम नहीं",
                body = "यह प्रोटोटाइप वास्तविक UPI भुगतान, बैंक ट्रांसफर, विज्ञापन या नकद इनाम प्रदान नहीं करता है। निकासी अनुरोध (Withdrawal Request) सबमिट करने पर केवल सेशन के भीतर एक डेमो एंट्री दर्ज होती है।"
            ),
            TermsSection(
                heading = "3. खाता जानकारी और सुरक्षा",
                body = "रजिस्ट्रेशन और लॉगिन फ़ॉर्म केवल अस्थायी सेशन मेमोरी में काम करते हैं। कोई लाइव डेटाबेस जुड़ा नहीं है और वास्तविक पासवर्ड सहेजे नहीं जाते हैं। कृपया अपना असली बैंक पिन या संवेदनशील पासवर्ड दर्ज न करें।"
            ),
            TermsSection(
                heading = "4. क्रमिक टास्क (Task 1 से Task 7)",
                body = "नए उपयोगकर्ता $0.00 Available Balance से शुरुआत करते हैं। हर पूरा टास्क $0.01 Pending Rewards में जोड़ता है। सभी 7 टास्क और Submit पूरा होने पर $0.07 Available Balance में जाता है।"
            ),
            TermsSection(
                heading = "5. डेमो निकासी अनुरोध सीमा",
                body = "निकासी अनुरोध $20.00 से $100.00 तक हो सकता है और प्रति कैलेंडर दिन केवल एक अनुरोध किया जा सकता है। इस परीक्षण संस्करण में वास्तविक भुगतान नहीं होता है।"
            )
        )
    }

    val gujaratiSections = remember {
        listOf(
            TermsSection(
                heading = "1. એપ્લિકેશન પ્રોટોટાઇપ અને ડેમો અંગેની જાણ",
                body = "QUICK WIN હાલમાં એક મોબાઇલ એપ્લિકેશનનું UI પ્રોટોટાઇપ છે, જે એપ્લિકેશનની ડિઝાઇન અને કાર્ય કરવાની પ્રક્રિયા બતાવવા માટે બનાવવામાં આવ્યું છે. આ વર્ઝનમાં દેખાતા બધા Coins, Wallet Balance, Task Rewards અને Withdrawal Entries માત્ર ડેમો ડેટા છે અને તેનું કોઈ વાસ્તવિક નાણાકીય મૂલ્ય નથી."
            ),
            TermsSection(
                heading = "2. વાસ્તવિક ચુકવણી અથવા રોકડ ઇનામ નથી",
                body = "આ પ્રોટોટાઇપમાં વાસ્તવિક UPI ચુકવણી, બેંક ટ્રાન્સફર, જાહેરાતો અથવા રોકડમાં બદલી શકાય તેવા ઇનામ આપવામાં આવતા નથી. Withdrawal Request સબમિટ કરવાથી ફક્ત વર્તમાન સેશનની Transaction History માં ડેમો એન્ટ્રી બને છે."
            ),
            TermsSection(
                heading = "3. ખાતાની માહિતી અને સુરક્ષા",
                body = "રજિસ્ટ્રેશન અને લોગિન ફોર્મ હાલમાં ફક્ત અસ્થાયી સેશન મેમરીમાં કામ કરે છે. કોઈ લાઇવ ડેટાબેઝ જોડાયેલો નથી અને વાસ્તવિક પાસવર્ડ સંગ્રહાતા નથી. કૃપા કરીને તમારો વાસ્તવિક બેંકિંગ PIN, OTP અથવા ગુપ્ત નાણાકીય માહિતી દાખલ કરશો નહીં."
            ),
            TermsSection(
                heading = "4. ક્રમબદ્ધ Tasks (Task 1 થી Task 7)",
                body = "નવા વપરાશકર્તાનું Available Balance $0.00 થી શરૂ થાય છે. દરેક પૂર્ણ Task માટે $0.01 Pending Rewards માં ઉમેરાય છે. બધા 7 Tasks અને Submit સફળ થયા પછી $0.07 Available Balance માં જાય છે."
            ),
            TermsSection(
                heading = "5. ડેમો Withdrawal Request ની મર્યાદા",
                body = "Withdrawal Request $20.00 થી $100.00 સુધી કરી શકાય છે અને એક કેલેન્ડર દિવસમાં માત્ર એક જ Request માન્ય છે. આ ટેસ્ટિંગ વર્ઝનમાં વાસ્તવિક ચુકવણી થતી નથી."
            )
        )
    }

    val activeSections = when (selectedLanguage) {
        TermsLanguage.ENGLISH -> englishSections
        TermsLanguage.HINDI -> hindiSections
        TermsLanguage.GUJARATI -> gujaratiSections
    }

    Scaffold(
        containerColor = NavyDeep,
        topBar = {
            QuickWinBackTopBar(
                title = "Terms & Conditions",
                onBackClick = onBackClick,
                badgeText = "3 LANGUAGES"
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(NavyDeep, NavySurface)
                    )
                )
                .padding(innerPadding)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .widthIn(max = 600.dp)
                    .align(Alignment.TopCenter)
            ) {
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = null,
                                tint = EmeraldGlow,
                                modifier = Modifier.size(20.dp)
                            )

                            Text(
                                text = "Select Language / भाषा चुनें / ભાષા પસંદ કરો",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TermsLanguageButton(
                                label = "English",
                                selected = selectedLanguage == TermsLanguage.ENGLISH,
                                onClick = {
                                    selectedLanguage = TermsLanguage.ENGLISH
                                },
                                testTag = "terms_lang_english",
                                modifier = Modifier.weight(1f)
                            )

                            TermsLanguageButton(
                                label = "हिन्दी",
                                selected = selectedLanguage == TermsLanguage.HINDI,
                                onClick = {
                                    selectedLanguage = TermsLanguage.HINDI
                                },
                                testTag = "terms_lang_hindi",
                                modifier = Modifier.weight(1f)
                            )

                            TermsLanguageButton(
                                label = "ગુજરાતી",
                                selected = selectedLanguage == TermsLanguage.GUJARATI,
                                onClick = {
                                    selectedLanguage = TermsLanguage.GUJARATI
                                },
                                testTag = "terms_lang_gujarati",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                activeSections.forEach { section ->
                    Surface(
                        color = NavyCard,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, NavyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = section.heading,
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldGlow,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = section.body,
                                style = MaterialTheme.typography.bodyLarge,
                                color = SlateLight
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun TermsLanguageButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.2.dp,
            if (selected) EmeraldPrimary else NavyBorder
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) EmeraldContainer else NavySurface,
            contentColor = if (selected) EmeraldGlow else SlateLight
        ),
        modifier = modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
fun ContactUsScreen(
    user: UserProfile?,
    feedback: UiActionFeedback,
    onSubmitInquiry: (ContactInquiry) -> Unit,
    onClearFeedback: () -> Unit,
    onBackClick: () -> Unit
) {
    var name by rememberSaveable {
        mutableStateOf(user?.fullName.orEmpty())
    }
    var contactInfo by rememberSaveable {
        mutableStateOf(user?.mobileNumber.orEmpty())
    }
    var subject by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var contactError by remember { mutableStateOf<String?>(null) }
    var subjectError by remember { mutableStateOf<String?>(null) }
    var messageError by remember { mutableStateOf<String?>(null) }

    fun submitContact() {
        nameError =
            if (name.trim().length < 2) "Enter your name" else null

        contactError =
            if (contactInfo.trim().length < 5) {
                "Enter mobile number or email"
            } else null

        subjectError =
            if (subject.trim().length < 3) "Enter a subject" else null

        messageError =
            if (message.trim().length < 8) {
                "Enter a short message (min 8 chars)"
            } else null

        if (
            listOf(
                nameError,
                contactError,
                subjectError,
                messageError
            ).all { it == null }
        ) {
            onSubmitInquiry(
                ContactInquiry(
                    name = name.trim(),
                    contactInfo = contactInfo.trim(),
                    subject = subject.trim(),
                    message = message.trim()
                )
            )

            subject = ""
            message = ""
        }
    }

    if (feedback is UiActionFeedback.Success) {
        AlertDialog(
            onDismissRequest = onClearFeedback,
            containerColor = NavyCard,
            titleContentColor = PureWhite,
            textContentColor = SlateLight,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = EmeraldGlow,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = {
                Text(QuickWinLanguage.text("Message Sent"),
                    style = MaterialTheme.typography.headlineMedium
                )
            },
            text = {
                Text(
                    feedback.message,
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onClearFeedback,
                    modifier = Modifier.testTag("contact_success_ok_button")
                ) {
                    Text(QuickWinLanguage.text("OK"),
                        color = EmeraldGlow,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }

    Scaffold(
        containerColor = NavyDeep,
        topBar = {
            QuickWinBackTopBar(
                title = QuickWinLanguage.text("Contact Us"),
                onBackClick = onBackClick,
                badgeText = "HELP DESK"
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(NavyDeep, NavySurface)
                    )
                )
                .padding(innerPadding)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .widthIn(max = 600.dp)
                    .align(Alignment.TopCenter)
            ) {
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Text(
                            text = QuickWinLanguage.text("QUICK WIN Help Desk"),
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )

                        ContactDetailRow(
                            icon = Icons.Rounded.Email,
                            label = QuickWinLanguage.text("Support Email"),
                            value = "quickwin93@gmail.com"
                        )

                        ContactDetailRow(
                            icon = Icons.Rounded.Phone,
                            label = QuickWinLanguage.text("Support Helpline"),
                            value = "+91 9601012984"
                        )

                        ContactDetailRow(
                            icon = Icons.Rounded.Schedule,
                            label = QuickWinLanguage.text("Support Hours"),
                            value = "Monday – Saturday, 10:00 AM – 6:00 PM IST"
                        )

                        ContactDetailRow(
                            icon = Icons.Rounded.LocationOn,
                            label = QuickWinLanguage.text("Office"),
                            value = "AHMEDABAD"
                        )
                    }
                }

                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Text(
                            text = QuickWinLanguage.text("Send Us a Message"),
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )

                        NavyTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                nameError = null
                            },
                            label = QuickWinLanguage.text("Your Name"),
                            placeholder = QuickWinLanguage.text("Enter your full name"),
                            leadingIcon = Icons.Rounded.Person,
                            errorText = nameError,
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Next
                            ),
                            testTag = "contact_name_input"
                        )

                        NavyTextField(
                            value = contactInfo,
                            onValueChange = {
                                contactInfo = it
                                contactError = null
                            },
                            label = QuickWinLanguage.text("Mobile or Email"),
                            placeholder = QuickWinLanguage.text("Phone number or email address"),
                            leadingIcon = Icons.Rounded.Phone,
                            errorText = contactError,
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Next
                            ),
                            testTag = "contact_info_input"
                        )

                        NavyTextField(
                            value = subject,
                            onValueChange = {
                                subject = it
                                subjectError = null
                            },
                            label = QuickWinLanguage.text("Subject"),
                            placeholder = QuickWinLanguage.text("e.g. Wallet Question"),
                            leadingIcon = Icons.Rounded.Subject,
                            errorText = subjectError,
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Next
                            ),
                            testTag = "contact_subject_input"
                        )

                        NavyTextField(
                            value = message,
                            onValueChange = {
                                message = it
                                messageError = null
                            },
                            label = QuickWinLanguage.text("Message"),
                            placeholder = QuickWinLanguage.text("Write your message here..."),
                            leadingIcon = Icons.Rounded.Message,
                            errorText = messageError,
                            singleLine = false,
                            maxLines = 4,
                            testTag = "contact_message_input"
                        )

                        EmeraldPrimaryButton(
                            text = QuickWinLanguage.text("Send Message"),
                            onClick = ::submitContact,
                            icon = Icons.Rounded.Send,
                            testTag = "contact_submit_button"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun ContactDetailRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .background(
                    EmeraldContainer,
                    RoundedCornerShape(10.dp)
                )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = EmeraldGlow,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SlateLight
            )

            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = PureWhite,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
