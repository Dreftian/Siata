# Preserve annotations, generic signatures, and Kotlinx Serialization metadata
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Preserve all @Serializable models, custom serializers, enums, and nested request DTOs
-keep,includedescriptorclasses class com.siata.app.core.model.**$$serializer { *; }
-keepclassmembers class com.siata.app.core.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.siata.app.core.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclassmembers enum com.siata.app.core.model.** { *; }

-keep,includedescriptorclasses class com.siata.app.core.network.**$$serializer { *; }
-keepclassmembers class com.siata.app.core.network.** {
    *** Companion;
}
-keepclasseswithmembers class com.siata.app.core.network.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# OkHttp & Okio
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# Coroutines & DataStore
-dontwarn kotlinx.coroutines.**
-dontwarn sun.misc.Unsafe
