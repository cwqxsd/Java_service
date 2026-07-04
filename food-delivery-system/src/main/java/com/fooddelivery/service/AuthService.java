package com.fooddelivery.service;

import com.fooddelivery.model.User;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {
    private Map<String, User> users;
    private Map<String, String> saltMap;

    public AuthService() {
        this.users = new HashMap<>();
        this.saltMap = new HashMap<>();
    }

    private String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

        private String hashPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(Base64.getDecoder().decode(salt));
            byte[] hashedPassword = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashedPassword) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean register(String username, String password, String phone, String address) {
        if (users.containsKey(username)) return false;
        if (password.length() < 6) return false;
        String salt = generateSalt();
        String hash = hashPassword(password, salt);
        users.put(username, new User(username, hash, phone, address));
        saltMap.put(username, salt);
        return true;
    }

    public User login(String username, String password) {
        User user = users.get(username);
        if (user == null) return null;
        String salt = saltMap.get(username);
        String hash = hashPassword(password, salt);
        if (user.getPasswordHash().equals(hash)) return user;
        return null;
    }

    public void logout() {}
    @Deprecated public User getCurrentUser() { return null; }
    @Deprecated public boolean isLoggedIn() { return false; }
}