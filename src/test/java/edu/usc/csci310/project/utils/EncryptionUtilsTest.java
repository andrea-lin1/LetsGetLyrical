package edu.usc.csci310.project.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EncryptionUtilsTest {

    @BeforeEach
    void setupKey() {
        EncryptionUtils.setKey("abcdefghijklmnop");
    }

    @Test
    void encryptAndDecrypt_success() throws Exception {
        EncryptionUtils encryptionUtils = new EncryptionUtils();
        String original = "HelloWorld123";

        String encrypted = EncryptionUtils.encrypt(original);
        String decrypted = EncryptionUtils.decrypt(encrypted);

        assertNotNull(encrypted);
        assertNotEquals(original, encrypted);
        assertEquals(original, decrypted);
    }
}
