package plugin.orng.auth.jwt;

import java.io.*;
import java.security.interfaces.*;

import org.junit.jupiter.api.*;

import static org.assertj.core.api.AssertionsForClassTypes.*;

import plugin.orng.auth.config.*;

class JwtSigningKeyProviderTest {

    private static String loadKeyFromResource(String path) {
        try (InputStream is = JwtSigningKeyProviderTest.class.getClassLoader()
            .getResourceAsStream(path)) {

            if (is == null) {
                throw new IllegalStateException("Test key not found: " + path);
            }

            return new String(is.readAllBytes()).replaceAll("\\s+", "");
        } catch (Exception ex) {
            throw new RuntimeException("Failed to load test key", ex);
        }
    }

    @Test
    void shouldLoadPrivateKeyWhenValidRsaKeyProvided() {

        String privateKey = loadKeyFromResource("keys/private.pem");

        JwtSigningProperties properties = new JwtSigningProperties(
            privateKey,
            3600,
            7200,
            "test-issuer",
            "ROLE_DEFAULT");

        JwtSigningKeyProvider provider = new JwtSigningKeyProvider(properties);

        RSAPrivateKey key = provider.getPrivateKey();

        assertThat(key).isNotNull();
        assertThat(key.getAlgorithm()).isEqualTo("RSA");
    }

    @Test
    void shouldThrowExceptionWhenInvalidBase64Provided() {

        JwtSigningProperties properties = new JwtSigningProperties(
            "NOT_BASE64",
            3600,
            7200,
            "test-issuer",
            "ROLE_DEFAULT");

        assertThatThrownBy(() -> new JwtSigningKeyProvider(properties)).isInstanceOf(
            IllegalStateException.class).hasMessageContaining("Can`t generate RSA private key");
    }

    @Test
    void shouldThrowExceptionWhenBase64ButNotRsaKeyProvided() {

        String base64OfText = java.util.Base64.getEncoder().encodeToString("hello".getBytes());

        JwtSigningProperties properties = new JwtSigningProperties(
            base64OfText,
            3600,
            7200,
            "test-issuer",
            "ROLE_DEFAULT");

        assertThatThrownBy(() -> new JwtSigningKeyProvider(properties)).isInstanceOf(
            IllegalStateException.class).hasMessageContaining("Can`t generate RSA private key");
    }

}