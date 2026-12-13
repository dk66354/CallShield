# Call Shield — OPPO ColorOS 13.1

यह Android Studio source project है। यह `+91 9791` सहित कई custom prefixes को manage करके matching incoming calls को silently reject करने के लिए बनाया गया है।

## इसमें क्या है
- कई prefixes Add / Remove / Enable / Disable
- Global blocking ON/OFF
- `9791`, `+91 9791`, `919791` जैसे formats की matching
- Blocked calls की in-app history (अधिकतम 300 entries)
- Android Call Screening role request
- कोई इंटरनेट permission नहीं; data डिवाइस पर local रहता है

## Build करने का तरीका
1. Android Studio (Giraffe या नया) में इस folder को Open करें।
2. Gradle sync पूरा होने दें। JDK 17 इस्तेमाल करें।
3. Build > Build Bundle(s) / APK(s) > Build APK(s) चुनें।
4. APK आमतौर पर `app/build/outputs/apk/debug/app-debug.apk` में मिलेगा।
5. APK OPPO फोन में install करें, ऐप खोलें और **Enable / set as call screening app** दबाएँ।
6. Android के system prompt में Call Shield को अनुमति दें।

## OPPO ColorOS 13.1 पर
- Settings में Apps / Default apps / Caller ID & spam app या Call screening app जैसे विकल्प दिख सकते हैं; नाम region और firmware के अनुसार बदल सकता है।
- ऐप के अंदर role prompt सबसे अच्छा रास्ता है। यदि role prompt न आए, फोन की Settings में Default apps / Call screening देखें।
- Battery settings में ऐप को background restriction से बचाएँ, यदि ColorOS उसे restrict कर रहा हो।

## जरूरी सीमाएँ और सावधानियाँ
- यह source project है, prebuilt APK नहीं। इसे Android Studio में compile करना होगा।
- Min Android 10 (API 29); compile SDK 35; JDK 17.
- Android का CallScreeningService role जरूरी है। Role न मिलने पर ऐप calls block नहीं कर पाएगा।
- Hidden/private caller ID या unsupported call types पर prefix match संभव नहीं होगा।
- `setSkipCallLog(true)` और `setSkipNotification(true)` के कारण blocked call सामान्य call log/notification में नहीं दिखेगी; ऐप की अपनी history में दिखेगी।
- OPPO ColorOS 13.1 के हर firmware पर व्यवहार की गारंटी वास्तविक device testing के बाद ही दी जा सकती है।
- App emergency/outgoing calls को block नहीं करता।
- इस project में कोई INTERNET permission नहीं है; prefixes और history local SharedPreferences में रहती हैं।
