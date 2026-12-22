package com.lods.agent.infrastructure.security;

/**
 * Agent 本地测试加密材料，仅允许安全适配器引用。
 * 核心跳转：Provider 密钥加解密 -> {@link AesGcmSecretCipher}/{@link RsaProviderKeyDecryptor}。
 */
final class AgentCryptoMaterial {

    private static final String KEY_ID = "mathstreak-agent-test-v1";
    private static final String RSA_PRIVATE_KEY_BASE64 = "MIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAQDAxFpJd7Yftxb5TEKH0tVdoh26A1Usv0q2kcNNmu2kmMQQZESHUIULhfbZGbGlhhqP1fK+EgOuIA1xmWnsn+ojQNlKRjRleCiwLB4lpAUvcdm2sQj7kLRCR31yGqxoeE3cV6Hx2RRe9NTBZLENzck4A5MZB+d0njHNFk8F3AoxDUKOhKPwibKknD4ZQ9d87pn7UJrtQSHaOWarV+k8XBdvG72osTMJUJwL+DW0x8LEk28qa+NbvZBClMI6eE+4ZqmtrRGTCV4pSp3uEHqErNRYEM5M1OnMbR5N+VwY8+kIbaZ+kUagJ+UqV6beDmHNutg/ptgpAzRgEkVsvqY9fm4NAgMBAAECggEAEPBwOqqBX5IYO7n+0q6tPzgiwpjOYEtDBn4Smnw1y9P8zq/w8a8aseOIyJUgbjo1lVQoq5krp557b/MaQsferFBjh8pZil0fvjNyRr5+EihACHTQJEMYBAcCOAeuBNQli2pL+dOonZuIIqJ1iI//0aNGxtlR9oZ8O9htA0fNwXeQrgtAfZubAhLyaDNdgS8Dzcqk3B3tkpeixQTNMQUg+Rxo8NJeIhF/nbDQGx1ndBj67itkwhv7+ASqFXvN0WbhuogwoSNIN56st3sXbXiTRMBy8m2Aa8W2wwp6BuPP1/cRvLK4AzNsfLSz5OEt+L6275qdxD1eskCh03+q86ekRQKBgQDOKaLKEa6pZIh9LfmFz6kW5/Vj//P2zOK7t81Be6+6Ul2q3R5R7IhpI//f0qiQSeSmNa5G2T/zoKX0c5pTHBh0ZNTaPO+H6F8YJJAgFOgSiRsVkdUh1Vd2W4Ig+Jfc+cwWsn6/qKNIuHaeG/oWnJ8hsBrq1VYznO4XFWD1Q0LmSwKBgQDvXbp8tH0JcT5F3nQpYPfxjD8MIVHk1slWmLNR1aP2asiP1C8Ks0TbU7P6IyH475KZ3+DSGMAb2sJNezbsELHR06C7kSMn9gXeJq5/qZnIjPYAb/Gm7M9l24/xf1EI6TTM7eFU33MzIcSO44xo+mbOmF42uUmQ+1vU5dAuGJEmBwKBgHrHRRG+khyDqN2UIcRVNchUgEn7xtk2j9lnzy+ub6sxHmOBqGr1yQ+ExwAPPyAfQbLSyWWcQH/hLrR0nHXeh5nZ6wHFxIlWFDwWmlbg3I0dZinkXd/2ZE4ylT75jcemZKsnxmByGDxYzxu+YaRRxluTu5QbVWkLjqfkrYejdRYdAoGAYY4bsTOGOlDzBlrRkQO6SbHVCEaUL+XyDN8TRmkB+C4xK51Yxs2lZJZKpcmn0OMjJp9962K2+SNBSX7MNY3gSxorSgavA1xbq9ysBc/Do17/69Gz9UpShLrlgZFYH3+cS2EwEv024EIE8A+BbE+RkuW6kCcX+oTXOn+nRwIwNgUCgYBhDZtWMmfQ5FCk/NY76U4SlSqnnSPByKvX2Dqp4rjtJGQooWt5qTZk4e1z49+JnF6RAizbflGdbCfY+vvFHJoExl7e2nNzqdxAlDs0qFSH01RHENmfDmna/uBQv6VDL+3VZGskGza4PkftC/djOtTom9uj3cjCr4SNTOjrHONtHA==";
    private static final String PROVIDER_SECRET_MASTER_KEY_BASE64 = "7lpQgxpI0r/K0RlxfHbnDQ==";

    private AgentCryptoMaterial() {
    }

    static String keyId() {
        return KEY_ID;
    }

    static String rsaPrivateKeyBase64() {
        return RSA_PRIVATE_KEY_BASE64;
    }

    static String providerSecretMasterKeyBase64() {
        return PROVIDER_SECRET_MASTER_KEY_BASE64;
    }
}
