package com.lods.agent.infrastructure.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AesGcmSecretCipherTest {

    private final AesGcmSecretCipher cipher = new AesGcmSecretCipher();

    @Test
    void roundTripsProviderSecretWithProviderBinding() {
        String encrypted = cipher.encrypt(42L, "sk-test-provider-key");

        assertThat(cipher.decrypt(42L, encrypted)).isEqualTo("sk-test-provider-key");
        assertThatThrownBy(() -> cipher.decrypt(43L, encrypted))
                .isInstanceOf(RuntimeException.class);
    }
}
