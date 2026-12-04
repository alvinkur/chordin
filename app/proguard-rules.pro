# MediaPipe Tasks Vision memuat kelas native dan graph lewat JNI/reflection.
-keep class com.google.mediapipe.** { *; }
-dontwarn com.google.mediapipe.**

# Protobuf-lite dipakai MediaPipe untuk membaca konfigurasi graph.
-keep class com.google.protobuf.** { *; }
-dontwarn com.google.protobuf.**
