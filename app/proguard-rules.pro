# Hilt specific rules
-keep public class * extends android.app.Service
-keep public class * extends android.app.Application
-keep public class * extends android.app.Activity
-keep public class * extends android.view.View
-keep class androidx.hilt.lifecycle.ViewModelFactoryModules { *; }
-keep class * extends androidx.lifecycle.ViewModel

# Compose rules are usually handled by the compiler, but general ones help
-keepclassmembers class * extends androidx.compose.runtime.Composer { *; }
-keep class androidx.compose.runtime.Recomposer { *; }

# Kotlin Serialization
-keepattributes *Annotation*, EnclosingMethod, InnerClasses, Signature
-keepclassmembers class **@kotlinx.serialization.Serializable class * {
    *** Companion;
    *** $serializer;
}

# General
-dontwarn okio.**
-dontwarn javax.annotation.**
-keepattributes SourceFile,LineNumberTable
