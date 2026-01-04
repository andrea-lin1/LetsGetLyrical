package edu.usc.csci310.project.configuration;

import edu.usc.csci310.project.utils.EncryptionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class EncryptionKeyLoader {

    @Value("${encryption.key}")
    String encryptionKey;

    @PostConstruct
    public void init() {
        EncryptionUtils.setKey(encryptionKey);
        System.out.println("Encryption key set successfully.");
    }
}
