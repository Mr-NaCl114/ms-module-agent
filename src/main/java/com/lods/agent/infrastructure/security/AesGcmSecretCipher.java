package com.lods.agent.infrastructure.security;

import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 全局 Provider 密钥的本地 AES-GCM 加解密。
 * 核心跳转：{@code ProviderService} -> AesGcmSecretCipher -> Agent 数据库密文列。
 */
@Component
public class AesGcmSecretCipher {

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private final SecureRandom secureRandom = new SecureRandom();

    public String encrypt(Long providerId, String plaintext) {
        try {
            byte[] iv = new byte[12];
            secureRandom.nextBytes(iv);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, key(), new GCMParameterSpec(128, iv));
            cipher.updateAAD(additionalData(providerId));
            byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            return "v1:" + Base64.getEncoder().encodeToString(iv)
                    + ":" + Base64.getEncoder().encodeToString(ciphertext);
        } catch (AgentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AgentException(AgentErrorCode.PROVIDER_SECRET_ENCRYPT_FAILED, ex);
        }
    }

    public String decrypt(Long providerId, String encoded) {
        if (encoded == null || encoded.isBlank()) {
            throw new AgentException(AgentErrorCode.PROVIDER_SECRET_MISSING);
        }
        try {
            String[] parts = encoded.split(":");
            if (parts.length != 3 || !"v1".equals(parts[0])) {
                throw new AgentException(AgentErrorCode.PROVIDER_SECRET_DECRYPT_FAILED);
            }
            byte[] iv = Base64.getDecoder().decode(parts[1]);
            byte[] ciphertext = Base64.getDecoder().decode(parts[2]);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, key(), new GCMParameterSpec(128, iv));
            cipher.updateAAD(additionalData(providerId));
            return new String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8);
        } catch (AgentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AgentException(AgentErrorCode.PROVIDER_SECRET_DECRYPT_FAILED, ex);
        }
    }

    private SecretKeySpec key() {
        byte[] raw;
        try {
            raw = Base64.getDecoder().decode(AgentCryptoMaterial.providerSecretMasterKeyBase64());
        } catch (IllegalArgumentException ex) {
            throw new AgentException(AgentErrorCode.PROVIDER_SECRET_KEY_INVALID, ex);
        }
        if (raw.length != 16) {
            java.util.Arrays.fill(raw, (byte) 0);
            throw new AgentException(AgentErrorCode.PROVIDER_SECRET_KEY_INVALID);
        }
        return new SecretKeySpec(raw, "AES");
    }

    private static byte[] additionalData(Long providerId) {
        return ("ms-agent-global-provider-v1:" + providerId).getBytes(StandardCharsets.UTF_8);
    }
}
