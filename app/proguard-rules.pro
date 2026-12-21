# ProGuard/R8 Rules for Personal Communication Archive App
# ========================================================

# -----------------------------------------------------------------------------
# Keep Application Class
# -----------------------------------------------------------------------------
-keep class com.yourname.archiveapp.ArchiveApplication {
    public protected *;
}

# -----------------------------------------------------------------------------
# Hilt/Dagger - Keep generated components and modules
# -----------------------------------------------------------------------------
-keep class dagger.hilt.** { *; }
-keep class com.google.dagger.hilt.** { *; }
-keep @interface dagger.hilt.** { *; }
-keep @interface com.google.dagger.hilt.** { *; }
-dontwarn dagger.hilt.**
-dontwarn com.google.dagger.hilt.**

# Keep Hilt generated classes
-keep class * extends dagger.hilt.android.HiltAndroidApp
-keep class * extends dagger.hilt.android.HiltActivity
-keep class * extends dagger.hilt.android.HiltFragment
-keep class * extends dagger.hilt.android.HiltViewModel
-keep class * extends dagger.hilt.android.HiltService
-keep class * extends dagger.hilt.android.HiltBroadcastReceiver

# Keep Hilt EntryPoints
-keep @dagger.hilt.EntryPoint interface * { *; }

# -----------------------------------------------------------------------------
# Room Database - Keep entities, DAOs, and generated implementations
# -----------------------------------------------------------------------------
-keep class com.yourname.archiveapp.core.model.** { *; }
-keep class com.yourname.archiveapp.core.data.local.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keep @androidx.room.Database class * { *; }
-keep @androidx.room.TypeConverters class * { *; }

# Room generated classes
-keep class * extends androidx.room.RoomOpenHelper { *; }
-keep class * implements androidx.room.RoomDatabase.Callback { *; }
-dontwarn androidx.room.**

# -----------------------------------------------------------------------------
# DataStore - Keep preferences keys and serializers
# -----------------------------------------------------------------------------
-keep class com.yourname.archiveapp.core.data.preferences.** { *; }
-keep class androidx.datastore.preferences.core.** { *; }
-dontwarn androidx.datastore.**

# -----------------------------------------------------------------------------
# Biometric Prompt - Keep callback interfaces
# -----------------------------------------------------------------------------
-keep class androidx.biometric.** { *; }
-dontwarn androidx.biometric.**

# -----------------------------------------------------------------------------
# Google Play Services Location
# -----------------------------------------------------------------------------
-keep class com.google.android.gms.location.** { *; }
-dontwarn com.google.android.gms.location.**

# -----------------------------------------------------------------------------
# Coroutines - Keep suspend functions and coroutines internals
# -----------------------------------------------------------------------------
-keep class kotlinx.coroutines.** { *; }
-dontwarn kotlinx.coroutines.**

# -----------------------------------------------------------------------------
# Compose - Keep @Composable functions and runtime
# -----------------------------------------------------------------------------
-keep class androidx.compose.** { *; }
-keep class androidx.compose.runtime.** { *; }
-dontwarn androidx.compose.**

# -----------------------------------------------------------------------------
# Google Tink (Crypto) - Keep crypto primitives
# -----------------------------------------------------------------------------
-keep class com.google.crypto.tink.** { *; }
-dontwarn com.google.crypto.tink.**

# -----------------------------------------------------------------------------
# Kotlinx Serialization (if used for JSON)
# -----------------------------------------------------------------------------
-keep class kotlinx.serialization.** { *; }
-dontwarn kotlinx.serialization.**

# -----------------------------------------------------------------------------
# Keep Model Classes (Data classes used for JSON serialization)
# -----------------------------------------------------------------------------
-keep class com.yourname.archiveapp.core.model.ArchiveRecord { *; }
-keep class com.yourname.archiveapp.feature.sync.** { *; }
-keep class com.yourname.archiveapp.feature.security.** { *; }
-keep class com.yourname.archiveapp.feature.capture.** { *; }
-keep class com.yourname.archiveapp.feature.viewer.** { *; }

# -----------------------------------------------------------------------------
# Keep Enum Values (for Room type converters, etc.)
# -----------------------------------------------------------------------------
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# -----------------------------------------------------------------------------
# Keep Parcelable/Serializable (for Intents, Bundles)
# -----------------------------------------------------------------------------
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}
-keep class * implements java.io.Serializable { *; }

# -----------------------------------------------------------------------------
# Keep Annotation Processors Generated Code
# -----------------------------------------------------------------------------
-keep @interface * { *; }
-keep @interface android.** { *; }
-keep @interface androidx.** { *; }
-keep @interface com.google.** { *; }
-keep @interface kotlinx.** { *; }

# -----------------------------------------------------------------------------
# Optimization Rules (R8 Full Mode)
# -----------------------------------------------------------------------------
# Allow optimization of non-public classes/methods
-optimizationpasses 5
-allowaccessmodification
-optimizations !code/simplification/arithmetic,!field/*,!class/merging/*

# -----------------------------------------------------------------------------
# Suppress Warnings for Known Safe Patterns
# -----------------------------------------------------------------------------
-dontwarn kotlin.**
-dontwarn kotlinx.**
-dontwarn androidx.**
-dontwarn com.google.android.gms.**
-dontwarn com.google.dagger.**
-dontwarn com.google.crypto.tink.**

# -----------------------------------------------------------------------------
# Keep Line Numbers for Crash Reporting
# -----------------------------------------------------------------------------
-keepattributes SourceFile,LineNumberTable

# -----------------------------------------------------------------------------
# Keep Signature for Reflection (if used)
# -----------------------------------------------------------------------------
-keepattributes Signature

# -----------------------------------------------------------------------------
# Keep EnclosingMethod for Lambdas
# -----------------------------------------------------------------------------
-keepattributes EnclosingMethod

# -----------------------------------------------------------------------------
# Keep Exceptions for Crash Stack Traces
# -----------------------------------------------------------------------------
-keepattributes Exceptions

# -----------------------------------------------------------------------------
# Specific Rules for Security Features
# -----------------------------------------------------------------------------

# PanicLockdownManager - Keep AudioManager and Location calls
-keep class com.yourname.archiveapp.feature.security.PanicLockdownManager { *; }
-keep class android.media.AudioManager { *; }
-keep class com.google.android.gms.location.FusedLocationProviderClient { *; }

# VaultController - Keep PackageManager for app hiding
-keep class com.yourname.archiveapp.feature.security.VaultController { *; }
-keep class android.content.pm.PackageManager { *; }

# AccountAuditor - Keep AccountManager
-keep class com.yourname.archiveapp.feature.security.AccountAuditor { *; }
-keep class android.accounts.AccountManager { *; }
-keep class android.accounts.Account { *; }
-keep class android.accounts.OnAccountsUpdateListener { *; }

# NotificationArchiverService - Keep NotificationListenerService
-keep class com.yourname.archiveapp.feature.capture.NotificationArchiverService { *; }
-keep class android.service.notification.NotificationListenerService { *; }
-keep class android.service.notification.StatusBarNotification { *; }

# SyncWorker - Keep WorkManager
-keep class com.yourname.archiveapp.feature.sync.SyncWorker { *; }
-keep class androidx.work.** { *; }
-dontwarn androidx.work.**

# CallSmsObserver - Keep ContentObserver
-keep class com.yourname.archiveapp.feature.capture.CallSmsObserver { *; }
-keep class android.database.ContentObserver { *; }
-keep class android.provider.CallLog { *; }
-keep class android.provider.Telephony { *; }

# BiometricPromptManager - Keep BiometricPrompt
-keep class com.yourname.archiveapp.core.util.BiometricPromptManager { *; }
-keep class androidx.biometric.BiometricPrompt { *; }
-keep class androidx.biometric.BiometricManager { *; }

# ChatViewerScreen - Keep Compose UI
-keep class com.yourname.archiveapp.feature.viewer.ChatViewerScreen { *; }