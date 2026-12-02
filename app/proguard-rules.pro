# ProGuard / R8 configuration for Dynamic Island

-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable

# Keep state models and data classes used across Compose and Services
-keep class com.harshit.dynamicisland.state.** { *; }
-keep class com.harshit.dynamicisland.engine.** { *; }

# Keep Service and BroadcastReceiver entry points
-keep class com.harshit.dynamicisland.service.** extends android.app.Service { *; }
-keep class com.harshit.dynamicisland.receiver.** extends android.content.BroadcastReceiver { *; }

# Keep Compose Lifecycle owners
-keep class com.harshit.dynamicisland.service.OverlayLifecycleOwner { *; }

# Suppress harmless warnings
-dontwarn java.lang.invoke.**
