package com.lods.agent.infrastructure.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lods.agent.domain.model.provider.ProviderCredentialEnvelope;
import com.lods.agent.domain.model.provider.ProviderKeyAlgorithm;
import org.junit.jupiter.api.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.security.spec.MGF1ParameterSpec;
import java.time.Instant;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

class RsaProviderKeyDecryptorTest {

    @Test
    void decryptsKeyBoundToProviderAndRequest() throws Exception {
        RsaProviderKeyDecryptor decryptor = new RsaProviderKeyDecryptor(new ObjectMapper());
        PublicKey publicKey = KeyFactory.getInstance("RSA").generatePublic(
                new X509EncodedKeySpec(Base64.getDecoder().decode(decryptor.publicKeyBase64())));

        String requestId = "request-1";
        String issuedAt = Instant.now().toString();
        String payload = """
                {"apiKey":"sk-test","providerId":"42","requestId":"%s","issuedAt":"%s"}
                """.formatted(requestId, issuedAt);
        Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
        cipher.init(Cipher.ENCRYPT_MODE, publicKey, new OAEPParameterSpec(
                "SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT));
        String ciphertext = Base64.getEncoder().encodeToString(
                cipher.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        ProviderCredentialEnvelope envelope = new ProviderCredentialEnvelope(
                decryptor.keyId(), ProviderKeyAlgorithm.RSA_OAEP_SHA256, ciphertext, requestId, issuedAt);

        assertThat(decryptor.decrypt(envelope, 42L, requestId)).isEqualTo("sk-test");
    }
}
