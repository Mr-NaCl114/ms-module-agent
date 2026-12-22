package com.lods.agent.infrastructure.security;

import com.lods.agent.application.port.ProviderSecurityPort;
import com.lods.agent.application.model.provider.ProviderCredential;
import com.lods.agent.infrastructure.assembler.AgentInfrastructureAssembler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Provider 密钥和端点校验的 application Port 适配器。
 */
@Component
@RequiredArgsConstructor
public class ProviderSecurityAdapter implements ProviderSecurityPort {
    private final ProviderEndpointPolicy endpointPolicy;
    private final AesGcmSecretCipher secretCipher;
    private final RsaProviderKeyDecryptor keyDecryptor;
    private final AgentInfrastructureAssembler assembler;

    @Override
    public String normalizeEndpoint(String baseUrl) {
        return endpointPolicy.validateAndNormalize(baseUrl);
    }

    @Override
    public String decryptUserKey(ProviderCredential credential, Long providerId, String idempotencyKey) {
        return keyDecryptor.decrypt(
                assembler.toDomain(credential), providerId, idempotencyKey);
    }

    @Override
    public String encryptStoredKey(Long providerId, String plainKey) {
        return secretCipher.encrypt(providerId, plainKey);
    }

    @Override
    public String decryptStoredKey(Long providerId, String ciphertext) {
        return secretCipher.decrypt(providerId, ciphertext);
    }

    @Override
    public String hint(String plainKey) {
        return plainKey.length() < 8 ? "****" : "****" + plainKey.substring(plainKey.length() - 4);
    }
}
