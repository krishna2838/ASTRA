# Add project specific ProGuard rules here.

# Kotlin metadata & coroutines
-keepattributes *Annotation*,InnerClasses,Signature,Exceptions
-keep class kotlin.Metadata { *; }
-dontwarn kotlinx.coroutines.**

# Kotlinx Serialization (@Serializable DTOs & serializers)
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault
-keepclassmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.astra.app.data.remote.**$$serializer { *; }
-keep,includedescriptorclasses class com.astra.app.data.local.**$$serializer { *; }
-keep @kotlinx.serialization.Serializable class com.astra.app.** { *; }
-keepclassmembers @kotlinx.serialization.Serializable class com.astra.app.** { *; }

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
