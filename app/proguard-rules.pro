# Add project specific ProGuard rules here.

# Kotlin metadata & coroutines
-keepattributes *Annotation*,InnerClasses,Signature,Exceptions,EnclosingMethod
-keep class kotlin.Metadata { *; }
-dontwarn kotlinx.coroutines.**
-dontwarn kotlinx.atomicfu.**

# Kotlinx Serialization (@Serializable DTOs & serializers)
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
    @kotlinx.serialization.SerialName <fields>;
}
-keepclasseswithmembers class * {
    public static *** serializer();
}
-keep,includedescriptorclasses class com.astra.app.data.remote.**$$serializer { *; }
-keep class com.astra.app.data.remote.UserLivePlaybackRow { *; }
-keepclassmembers class com.astra.app.data.remote.** {
    *** Companion;
}
-keep,includedescriptorclasses class com.astra.app.data.local.**$$serializer { *; }
-keep @kotlinx.serialization.Serializable class com.astra.app.** { *; }
-keepclassmembers @kotlinx.serialization.Serializable class com.astra.app.** { *; }

# Android Credential Manager & Google Identity
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.**

# Supabase-kt & Ktor OkHttp WebSocket Engine
-keep class io.github.jan.supabase.** { *; }
-keep class io.github.jan.supabase.realtime.** { *; }
-keep class io.ktor.** { *; }
-keep class io.ktor.client.engine.okhttp.** { *; }
-keep class * implements io.ktor.client.HttpClientEngineContainer { *; }
-keep class * implements io.ktor.client.engine.HttpClientEngineFactory { *; }
-dontwarn io.ktor.**
-dontwarn io.github.jan.supabase.**
-dontwarn org.slf4j.**

# Retrofit & OkHttp
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep interface com.astra.app.data.remote.* { *; }
-dontwarn okhttp3.internal.platform.**
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn retrofit2.**

# Room entities, DAOs & generated implementations
-keep class com.astra.app.data.local.AstraDatabase { *; }
-keep class * extends androidx.room.RoomDatabase
-keep class com.astra.app.data.local.entity.** { *; }
-keep class com.astra.app.data.model.** { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keep class * extends androidx.room.migration.Migration

# WorkManager, AppWidgets, Services & Receivers declared in AndroidManifest.xml
-keep public class * extends androidx.work.Worker
-keep public class * extends androidx.work.CoroutineWorker
-keep public class * extends android.appwidget.AppWidgetProvider
-keep public class * extends android.service.notification.NotificationListenerService
-keep public class * extends android.content.BroadcastReceiver

# CameraX & ML Kit Barcode Scanning
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**
-dontwarn com.google.android.gms.**
-dontwarn javax.annotation.**

# Android Health Connect SDK
-keep class androidx.health.connect.** { *; }
-dontwarn androidx.health.connect.**

# Strip debug, verbose, and info logs in Release builds (preserve warnings/errors)
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
