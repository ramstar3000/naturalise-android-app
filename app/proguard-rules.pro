# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keep,includedescriptorclasses class dev.naturalise.quiz.**$$serializer { *; }
-keepclassmembers class dev.naturalise.quiz.** {
    *** Companion;
}
-keepclasseswithmembers class dev.naturalise.quiz.** {
    kotlinx.serialization.KSerializer serializer(...);
}
