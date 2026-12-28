# Keep Kotlinx Serialization models & serializers for R8 full mode
-keepattributes *Annotation*,InnerClasses,Signature
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
    @kotlinx.serialization.SerialName <fields>;
}
-keep,includedescriptorclasses class com.northfield.cornerbell.domain.model.**$$serializer { *; }
-keepclassmembers class com.northfield.cornerbell.domain.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.cornerbell.domain.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep Room Database & generated implementations + constructors
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao interface *
-keepclassmembers class * extends androidx.room.RoomDatabase {
    public <init>(...);
}
-keepclassmembers class com.northfield.cornerbell.data.local.** {
    public <init>(...);
}

# Keep ViewModel constructors (including AndroidViewModel)
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    public <init>(...);
}
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(...);
}

# Keep Google Play Billing v8 & Firebase / Credential Manager classes
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.api.**
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Keep Glance AppWidget & TileService / ForegroundService entrypoints
-keep class com.northfield.cornerbell.widget.** { *; }
-keep class com.northfield.cornerbell.service.** { *; }
-keep class com.northfield.cornerbell.tile.** { *; }
