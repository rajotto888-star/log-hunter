package com.yourname.archiveapp.feature.security;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Telephony;
import android.telephony.SmsMessage;
import android.util.Log;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0007\u0018\u0000 \u00162\u00020\u0001:\u0001\u0016B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0002J\u0018\u0010\t\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\n\u001a\u00020\bH\u0002J\u0010\u0010\u000b\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\bH\u0002J\u0018\u0010\r\u001a\u00020\u000e2\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J\u0018\u0010\u0011\u001a\u00020\u000e2\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0012\u001a\u00020\u0013H\u0002J\u0018\u0010\u0014\u001a\u00020\u000e2\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0015\u001a\u00020\bH\u0002\u00a8\u0006\u0017"}, d2 = {"Lcom/yourname/archiveapp/feature/security/PanicSmsReceiver;", "Landroid/content/BroadcastReceiver;", "()V", "isSenderAllowed", "", "context", "Landroid/content/Context;", "sender", "", "isValidPassphrase", "passphrase", "normalizePhoneNumber", "number", "onReceive", "", "intent", "Landroid/content/Intent;", "processMessage", "message", "Landroid/telephony/SmsMessage;", "triggerPanic", "reason", "Companion", "app_debug"})
public final class PanicSmsReceiver extends android.content.BroadcastReceiver {
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String TAG = "PanicSmsReceiver";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String PANIC_PREFIX = "PANIC:";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String PREFS_NAME = "security_prefs";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_PANIC_PASSPHRASE = "panic_passphrase";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_ALLOWED_SENDERS = "allowed_senders";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_PENDING_PANIC = "pending_panic_trigger";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_PANIC_REASON = "panic_trigger_reason";
    @org.jetbrains.annotations.NotNull()
    public static final com.yourname.archiveapp.feature.security.PanicSmsReceiver.Companion Companion = null;
    
    public PanicSmsReceiver() {
        super();
    }
    
    @java.lang.Override()
    public void onReceive(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    android.content.Intent intent) {
    }
    
    private final void processMessage(android.content.Context context, android.telephony.SmsMessage message) {
    }
    
    private final boolean isSenderAllowed(android.content.Context context, java.lang.String sender) {
        return false;
    }
    
    private final boolean isValidPassphrase(android.content.Context context, java.lang.String passphrase) {
        return false;
    }
    
    private final java.lang.String normalizePhoneNumber(java.lang.String number) {
        return null;
    }
    
    private final void triggerPanic(android.content.Context context, java.lang.String reason) {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0007\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\b\u0006\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u0016\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0004J\u0014\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u00040\u00112\u0006\u0010\r\u001a\u00020\u000eJ\u0010\u0010\u0012\u001a\u00020\u00042\u0006\u0010\u0013\u001a\u00020\u0004H\u0002J\u0016\u0010\u0014\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0004J\u0016\u0010\u0015\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u0016\u001a\u00020\u0004R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0017"}, d2 = {"Lcom/yourname/archiveapp/feature/security/PanicSmsReceiver$Companion;", "", "()V", "KEY_ALLOWED_SENDERS", "", "KEY_PANIC_PASSPHRASE", "KEY_PANIC_REASON", "KEY_PENDING_PANIC", "PANIC_PREFIX", "PREFS_NAME", "TAG", "addAllowedSender", "", "context", "Landroid/content/Context;", "phoneNumber", "getAllowedSenders", "", "normalizeStatic", "number", "removeAllowedSender", "setPanicPassphrase", "passphrase", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        public final void setPanicPassphrase(@org.jetbrains.annotations.NotNull()
        android.content.Context context, @org.jetbrains.annotations.NotNull()
        java.lang.String passphrase) {
        }
        
        public final void addAllowedSender(@org.jetbrains.annotations.NotNull()
        android.content.Context context, @org.jetbrains.annotations.NotNull()
        java.lang.String phoneNumber) {
        }
        
        public final void removeAllowedSender(@org.jetbrains.annotations.NotNull()
        android.content.Context context, @org.jetbrains.annotations.NotNull()
        java.lang.String phoneNumber) {
        }
        
        @org.jetbrains.annotations.NotNull()
        public final java.util.List<java.lang.String> getAllowedSenders(@org.jetbrains.annotations.NotNull()
        android.content.Context context) {
            return null;
        }
        
        private final java.lang.String normalizeStatic(java.lang.String number) {
            return null;
        }
    }
}