package com.lods.agent.infrastructure.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.domain.model.provider.ProviderCredentialEnvelope;
import com.lods.agent.domain.model.provider.ProviderKeyAlgorithm;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

@Component
@RequiredArgsConstructor
public class RsaProviderKeyDecryptor {

    private static final Duration MAX_CLOCK_SKEW = Duration.ofMinutes(5);
    private final ObjectMapper objectMapper;

    public String keyId() {
        return AgentCryptoMaterial.keyId();
    }

    String publicKeyBase64() {
        RSAPrivateCrtKey privateKey = privateKey();
        try {
            var publicKey = KeyFactory.getInstance("RSA").generatePublic(
                    new RSAPublicKeySpec(privateKey.getModulus(), privateKey.getPublicExponent()));
            return Base64.getEncoder().encodeToString(publicKey.getEncoded());
        } catch (Exception ex) {
            throw new AgentException(AgentErrorCode.FIELD_ENCRYPTION_KEY_INVALID, ex);
        }
    }

    public String decrypt(ProviderCredentialEnvelope envelope, long providerId, String idempotencyKey) {
        if (envelope == null) {
            throw new AgentException(AgentErrorCode.PROVIDER_KEY_REQUIRED);
        }
        if (envelope.getAlgorithm() != ProviderKeyAlgorithm.RSA_OAEP_SHA256) {
            throw new AgentException(AgentErrorCode.PROVIDER_KEY_ALGORITHM_INVALID);
        }
        if (!keyId().equals(envelope.getKeyId())) {
            throw new AgentException(AgentErrorCode.PROVIDER_KEY_ID_INVALID);
        }
        if (idempotencyKey == null || !idempotencyKey.equals(envelope.getRequestId())) {
            throw new AgentException(AgentErrorCode.PROVIDER_KEY_REQUEST_MISMATCH);
        }
        try {
            Instant issuedAt = Instant.parse(envelope.getIssuedAt());
            Duration skew = Duration.between(issuedAt, Instant.now()).abs();
            if (skew.compareTo(MAX_CLOCK_SKEW) > 0) {
                throw new AgentException(AgentErrorCode.PROVIDER_KEY_EXPIRED);
            }
            Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
            cipher.init(Cipher.DECRYPT_MODE, privateKey(), new OAEPParameterSpec(
                    "SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT));
            byte[] plaintext = cipher.doFinal(Base64.getDecoder().decode(envelope.getCiphertext()));
            KeyPayload payload = objectMapper.readValue(plaintext, KeyPayload.class);
            if (!String.valueOf(providerId).equals(payload.getProviderId())
                    || !idempotencyKey.equals(payload.getRequestId())
                    || !envelope.getIssuedAt().equals(payload.getIssuedAt())) {
                throw new AgentException(AgentErrorCode.PROVIDER_KEY_BINDING_INVALID);
            }
            if (payload.getApiKey() == null || payload.getApiKey().isBlank()) {
                throw new AgentException(AgentErrorCode.PROVIDER_KEY_REQUIRED);
            }
            java.util.Arrays.fill(plaintext, (byte) 0);
            return payload.getApiKey();
        } catch (AgentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AgentException(AgentErrorCode.PROVIDER_KEY_DECRYPT_FAILED, ex);
        }
    }

    private RSAPrivateCrtKey privateKey() {
        try {
            byte[] raw = Base64.getDecoder().decode(AgentCryptoMaterial.rsaPrivateKeyBase64());
            PrivateKey key = KeyFactory.getInstance("RSA")
                    .generatePrivate(new PKCS8EncodedKeySpec(raw));
            if (!(key instanceof RSAPrivateCrtKey rsa) || rsa.getModulus().bitLength() < 2048) {
                throw new AgentException(AgentErrorCode.FIELD_ENCRYPTION_KEY_INVALID);
            }
            java.util.Arrays.fill(raw, (byte) 0);
            return rsa;
        } catch (AgentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AgentException(AgentErrorCode.FIELD_ENCRYPTION_KEY_INVALID, ex);
        }
    }

    @Getter
    @Setter
    @NoArgsConstructor
    private static final class KeyPayload {
        private String apiKey;
        private String providerId;
        private String requestId;
        private String issuedAt;
    }
}
