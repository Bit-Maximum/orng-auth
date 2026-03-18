package plugin.orng.auth.utils;

import java.io.*;
import java.security.interfaces.*;

import org.junit.jupiter.api.*;

import static org.assertj.core.api.AssertionsForClassTypes.*;

import plugin.orng.auth.config.*;

class JwtVerificationKeyProviderTest {

    private static String loadKeyFromResource(String path) {
        try (InputStream is = JwtVerificationKeyProvider.class.getClassLoader()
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
    void shouldLoadPublicKeyWhenValidRsaKeyProvided() {

        String publicKey = loadKeyFromResource("keys/public.pem");

        JwtVerificationProperties properties = new JwtVerificationProperties(
            publicKey,
            "test-issuer"
        );

        JwtVerificationKeyProvider provider = new JwtVerificationKeyProvider(properties);

        RSAPublicKey key = provider.publicKey();

        assertThat(key).isNotNull();
        assertThat(key.getAlgorithm()).isEqualTo("RSA");
    }

    @Test
    void shouldThrowExceptionWhenInvalidBase64Provided() {

        JwtVerificationProperties properties = new JwtVerificationProperties(
            "publicKey",
            "test-issuer"
        );

        assertThatThrownBy(() -> new JwtVerificationKeyProvider(properties))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("Can`t generate RSA public key");
    }

    @Test
    void shouldThrowExceptionWhenBase64ButNotRsaKeyProvided() {

        String base64OfText = java.util.Base64.getEncoder()
            .encodeToString("hello".getBytes());

        JwtVerificationProperties properties = new JwtVerificationProperties(
            base64OfText,
            "test-issuer"
        );

        assertThatThrownBy(() -> new JwtVerificationKeyProvider(properties))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("Can`t generate RSA public key");
    }

}