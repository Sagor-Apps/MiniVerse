# Preserve line numbers for clean stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.miniverse.games.**$$serializer { *; }
-keepclassmembers class com.miniverse.games.** {
    *** Companion;
}
-keepclasseswithmembers class com.miniverse.games.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Navigation Compose @Serializable routes
-keep @kotlinx.serialization.Serializable class com.miniverse.games.core.navigation.** { *; }
