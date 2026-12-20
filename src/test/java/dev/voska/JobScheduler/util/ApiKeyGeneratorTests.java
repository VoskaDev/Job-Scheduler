package dev.voska.JobScheduler.util;

import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class ApiKeyGeneratorTests {

    @Test
    void generates32BytesEncodedAsUnpaddedBase64Url() {
        String key = ApiKeyGenerator.generateApiKey();

        assertEquals(43, key.length());
        assertTrue(key.matches("[A-Za-z0-9_-]+"));
        assertEquals(32, Base64.getUrlDecoder().decode(key).length);
    }

    @Test
    void successiveKeysAreDifferent() {
        assertNotEquals(ApiKeyGenerator.generateApiKey(), ApiKeyGenerator.generateApiKey());
    }

    @Test
    void hashesKeyUsingKnownSha256Vector() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                ApiKeyGenerator.hashApiKey("abc"));
    }
}
