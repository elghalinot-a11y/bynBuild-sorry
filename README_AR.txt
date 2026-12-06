PinkVerse AI - Java Starter 0.1.0

هذا مشروع بداية Android بلغة Java.
الموجود حالياً:
- إنشاء الشخصيات وتعديلها وحذفها.
- شرط العمر 18 سنة أو أكثر للشخصية.
- حفظ الشخصيات والرسائل محلياً باستعمال SQLite.
- محادثة Gemini عبر REST.
- حفظ مفتاح Gemini في SharedPreferences.

طريقة الفتح:
1) افتح مجلد PinkVerseAI_Java_Starter في Android Studio.
2) انتظر Gradle Sync.
3) شغل التطبيق على هاتف Android 7.0 أو أحدث.

مهم:
- هذا إصدار تأسيسي وليس النسخة النهائية بكل الميزات المطلوبة.
- Gemini API يحتاج اتصال إنترنت ومفتاح API صالح.
- هذا المثال يخزن المفتاح محلياً في مساحة التطبيق الخاصة، لكنه لا يجعله محمياً من الاستخراج على جهاز مخترق أو عند مشاركة APK. لا تضع مفتاحك في GitHub ولا تشارك ملف APK مع الآخرين.
- راجع حدود الاستخدام وشروط Gemini في Google AI Studio.
- كود Gemini يستعمل REST generateContent للتوافق والبساطة؛ يمكن ترحيله لاحقاً إلى Firebase AI Logic أو Interactions API.
