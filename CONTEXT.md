
# Salespro
(ব্যাসায়ের হিসাব রাখে )

## প্রযুক্তি
- Kotlin + Gradle (Kotlin DSL, version catalog: libs.*)
- UI: XML layout + ViewBinding (Compose নয়)
- লাইব্রেরি: AppCompat, Material, ConstraintLayout
- namespace / applicationId: com.example.salespro
- minSdk 26, targetSdk 36, compileSdk 36
- Java/Kotlin target: 17
- মূলত AndroidIDE (ফোন) দিয়ে বানানো

## কাঠামো
app/src/main/java/com/example/salespro/ : সোর্স কোড
app/src/main/res/layout/ : XML layout

## নিয়ম
- নতুন ব্রাঞ্চে কাজ, main-এ সরাসরি নয়
- ছোট ছোট পরিবর্তন
- ViewBinding ব্যবহার করো, findViewById নয়
- build.gradle.kts-এর configurations force(...) অংশ বিনা প্রয়োজনে বদলাবে না
- release.properties বা keystore কখনো কমিট করবে না

## বিল্ড
./gradlew assembleDebug

## পরের কাজ আরও কিছু ফিচার যুক্ত হবে
- ...