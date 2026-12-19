# Keep JSON models used through Moshi reflection and kotlinx.serialization.
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*,AnnotationDefault
-keep class com.example.data.model.** { *; }
-keep class com.example.data.remote.** { *; }
-keep class com.example.data.local.** { *; }
-keep class com.example.data.preferences.** { *; }
-keep @kotlinx.serialization.Serializable class * { *; }
-keepclassmembers class **$$serializer { *; }
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keepclassmembers class * {
    @com.squareup.moshi.Json <fields>;
}
-keep,allowobfuscation @interface com.squareup.moshi.JsonQualifier
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-dontwarn javax.annotation.**
