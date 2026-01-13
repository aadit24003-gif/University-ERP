package com.universityerp;

import org.mindrot.jbcrypt.BCrypt;

public class HashGen {
    public static void main(String[] args) {
        // This generates a secure hash for "password123"
        String hash = BCrypt.hashpw("password123", BCrypt.gensalt());
        System.out.println("COPY THIS HASH: " + hash);
    }
}