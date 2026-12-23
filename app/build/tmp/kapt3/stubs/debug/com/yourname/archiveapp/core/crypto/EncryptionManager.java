package com.yourname.archiveapp.core.crypto;

import android.content.Context;
import com.yourname.archiveapp.core.data.local.ArchiveDao;
import dagger.hilt.android.qualifiers.ApplicationContext;
import kotlinx.coroutines.Dispatchers;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.inject.Inject;
import javax.inject.Singleton;

@javax.inject.Singleton()
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0007\n\u0002\u0010\u0012\n\u0002\b\u0006\b\u0007\u0018\u00002\u00020\u0001B\u0019\b\u0007\u0012\b\b\u0001\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\u0002\u0010\u0006J\u0016\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u000f2\u0006\u0010\u0011\u001a\u00020\u000fJ\u000e\u0010\u0012\u001a\u00020\u000f2\u0006\u0010\u0013\u001a\u00020\u000fJ\u0016\u0010\u0014\u001a\u00020\u000f2\u0006\u0010\u0015\u001a\u00020\u000f2\u0006\u0010\u0016\u001a\u00020\u0017J\u0016\u0010\u0018\u001a\u00020\u000f2\u0006\u0010\u0019\u001a\u00020\u000f2\u0006\u0010\u0016\u001a\u00020\u0017J\u0016\u0010\u001a\u001a\u00020\b2\u0006\u0010\u0016\u001a\u00020\u0017H\u0086@\u00a2\u0006\u0002\u0010\u001bJ\u0006\u0010\u001c\u001a\u00020\u0017R\u000e\u0010\u0007\u001a\u00020\bX\u0082D\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\bX\u0082D\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u001d"}, d2 = {"Lcom/yourname/archiveapp/core/crypto/EncryptionManager;", "", "context", "Landroid/content/Context;", "archiveDao", "Lcom/yourname/archiveapp/core/data/local/ArchiveDao;", "(Landroid/content/Context;Lcom/yourname/archiveapp/core/data/local/ArchiveDao;)V", "GCM_IV_LENGTH_BYTES", "", "GCM_TAG_LENGTH_BITS", "scope", "Lkotlinx/coroutines/CoroutineScope;", "secureRandom", "Ljava/security/SecureRandom;", "computeChainHash", "", "recordBody", "previousHash", "computeSha256", "content", "decrypt", "encryptedBase64", "masterKeyBytes", "", "encrypt", "plaintext", "encryptPendingRecords", "([BLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "generateMasterKey", "app_debug"})
public final class EncryptionManager {
    @org.jetbrains.annotations.NotNull()
    private final com.yourname.archiveapp.core.data.local.ArchiveDao archiveDao = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.CoroutineScope scope = null;
    @org.jetbrains.annotations.NotNull()
    private final java.security.SecureRandom secureRandom = null;
    private final int GCM_IV_LENGTH_BYTES = 12;
    private final int GCM_TAG_LENGTH_BITS = 128;
    
    @javax.inject.Inject()
    public EncryptionManager(@dagger.hilt.android.qualifiers.ApplicationContext()
    @org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    com.yourname.archiveapp.core.data.local.ArchiveDao archiveDao) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final byte[] generateMasterKey() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String encrypt(@org.jetbrains.annotations.NotNull()
    java.lang.String plaintext, @org.jetbrains.annotations.NotNull()
    byte[] masterKeyBytes) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String decrypt(@org.jetbrains.annotations.NotNull()
    java.lang.String encryptedBase64, @org.jetbrains.annotations.NotNull()
    byte[] masterKeyBytes) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String computeChainHash(@org.jetbrains.annotations.NotNull()
    java.lang.String recordBody, @org.jetbrains.annotations.NotNull()
    java.lang.String previousHash) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String computeSha256(@org.jetbrains.annotations.NotNull()
    java.lang.String content) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object encryptPendingRecords(@org.jetbrains.annotations.NotNull()
    byte[] masterKeyBytes, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Integer> $completion) {
        return null;
    }
}