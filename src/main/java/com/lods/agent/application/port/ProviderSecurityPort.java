package com.lods.agent.application.port;

import com.lods.agent.application.model.provider.ProviderCredential;

public interface ProviderSecurityPort {
    String normalizeEndpoint(String baseUrl);

    String decryptUserKey(ProviderCredential credential, Long providerId, String idempotencyKey);

    String encryptStoredKey(Long providerId, String plainKey);

    String decryptStoredKey(Long providerId, String ciphertext);

    String hint(String plainKey);
}
