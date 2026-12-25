# Kotlin Serialization
-keepattributes *Annotation*, EnclosingMethod, InnerClasses, Signature
-keepclassmembers @kotlinx.serialization.Serializable class * {
    *** Companion;
    *** $serializer;
}

# General
-dontwarn okio.**
-dontwarn javax.annotation.**
-keepattributes SourceFile,LineNumberTable
