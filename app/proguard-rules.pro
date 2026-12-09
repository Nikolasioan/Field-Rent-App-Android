# kotlinx.serialization: keep generated serializers of our DTOs and navigation routes
-keepattributes *Annotation*, InnerClasses, Signature, Exceptions
-keepclassmembers class com.sportspot.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.sportspot.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.sportspot.app.**$$serializer { *; }

# Retrofit service interfaces (generic signatures are needed at runtime)
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-if interface * { @retrofit2.http.* <methods>; }
-keep,allowobfuscation interface <1>

# Read at runtime by IntegrityInterceptor from the Retrofit method
-keep @interface com.sportspot.app.core.integrity.RequiresIntegrity

# Strip verbose logging in release
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
}
