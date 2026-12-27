# Preserve classes and methods resolved by native JNI registration.
-keepclasseswithmembers,includedescriptorclasses class * {
    native <methods>;
}
