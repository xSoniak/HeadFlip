# Keep kotlinx.serialization generated serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class app.headflip.domain.model.**$$serializer { *; }
-keepclassmembers class app.headflip.domain.model.** {
    *** Companion;
}
-keepclasseswithmembers class app.headflip.domain.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
