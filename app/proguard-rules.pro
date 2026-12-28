-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Kotlinx Serialization (fullMode R8)
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
-keep,includedescriptorclasses class com.northfield.lugtone.**$$serializer { *; }
-keepclassmembers class com.northfield.lugtone.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.lugtone.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database & Entities (R8 fullMode)
-keepclassmembers class * extends androidx.room.RoomDatabase {
    <init>(...);
}
-keep class com.northfield.lugtone.data.local.** { <init>(...); }

# Play Billing v8
-keep class com.android.billingclient.api.** { *; }

# Firebase AI Logic, Auth & Firestore
-keep class com.google.firebase.** { *; }
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
}

# Credential Manager & Google ID
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Glance AppWidget
-keep class androidx.glance.** { *; }
-keep class com.northfield.lugtone.widget.** { *; }
