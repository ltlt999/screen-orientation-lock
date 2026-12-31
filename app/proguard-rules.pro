-keep class com.orientlock.system.BootReceiver { *; }

-keep class * extends androidx.datastore.preferences.core.Preferences$Key { *; }

-dontwarn org.jetbrains.annotations.**
-dontwarn kotlinx.coroutines.**
