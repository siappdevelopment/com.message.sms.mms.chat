# ====================================================================
# General Android & ProGuard Settings
# ====================================================================

# Preserve debugging information in stack traces (essential for Crashlytics)
-keepattributes SourceFile,LineNumberTable,Signature,InnerClasses,EnclosingMethod,*Annotation*

# Keep Javascript interfaces if WebView is used
-keepattributes JavascriptInterface
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# ====================================================================
# Project Custom Classes & Models
# ====================================================================

# Keep model classes intact (crucial for Retrofit/Gson parsing)
-keep class com.message.sms.mms.chat.models.** { *; }
-keepclassmembers class com.message.sms.mms.chat.models.** { *; }

# Keep service and interface classes
-keep class com.message.sms.mms.chat.services.** { *; }
-keep class com.message.sms.mms.chat.interfaces.** { *; }
-keep class com.message.sms.mms.chat.common.** { *; }

# ====================================================================
# Gson
# ====================================================================

-dontwarn sun.misc.Unsafe
-keep class com.google.gson.stream.** { *; }
-keep class com.google.gson.annotations.** { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# ====================================================================
# Shimmer (Facebook)
# ====================================================================

-keep class com.facebook.shimmer.** { *; }
-dontwarn com.facebook.shimmer.**

# ====================================================================
# Firebase (Analytics, Config, Crashlytics)
# ====================================================================

-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**


# ====================================================================
# Launcher / ads
# ====================================================================
-keep class com.message.sms.mms.chat.model.** { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keep class com.android.installreferrer.** { *; }
-dontwarn com.facebook.infer.annotation.Nullsafe$Mode
-dontwarn com.facebook.infer.annotation.Nullsafe
-dontwarn javax.activation.DataSource
-dontwarn javax.mail.internet.MimeMultipart
