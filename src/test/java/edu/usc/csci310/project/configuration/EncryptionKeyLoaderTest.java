package edu.usc.csci310.project.configuration;

import edu.usc.csci310.project.utils.EncryptionUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EncryptionKeyLoaderTest {

    @Test
    void init_setsEncryptionKey() throws Exception {
        EncryptionKeyLoader loader = new EncryptionKeyLoader();
        loader.encryptionKey = "abcdefghijklmnop";

        loader.init();

        String original = "someUser";
        String encrypted = EncryptionUtils.encrypt(original);
        String decrypted = EncryptionUtils.decrypt(encrypted);

        assertEquals(original, decrypted);
    }
}
