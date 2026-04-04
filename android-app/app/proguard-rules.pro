# Keep Retrofit interfaces and model names for reflection-based converters
-keep class retrofit2.** { *; }
-keep class okhttp3.** { *; }
-keepattributes Signature
-keepattributes RuntimeVisibleAnnotations

# Keep data models used by Gson
-keep class com.facultyms.mobile.data.remote.dto.** { *; }

# Keep encrypted shared preference internals
-keep class androidx.security.crypto.** { *; }
-dontwarn org.conscrypt.**
