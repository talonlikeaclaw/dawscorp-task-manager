/*
 * Project Name: Dawscorp Task Management System
 * Authors: Alessandro Chiby - 2343171
 *          Talon Dunbar - 2131651
 * Course: Database II
 * Date: 11-18-2024
 */

package taskmanagement;

import javax.crypto.*;
import javax.crypto.spec.PBEKeySpec;
import java.security.*;
import java.security.spec.InvalidKeySpecException;

public class PasswordManager {
    private static final int SALT_LENGTH = 16;
    private static final int HASH_LENGTH = 64;
    private static final int ITERATIONS = 3;

    /**
     * Generates a random salt using a secure random number generator
     * 
     * @return a byte array representing the generated salt
     * @throws RuntimeException
     */
    public byte[] generateSalt() {
        SecureRandom sr;
        try {
            sr = SecureRandom.getInstance("SHA1PRNG");
            byte[] salt = new byte[SALT_LENGTH];
            sr.nextBytes(salt);
            return salt;
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Invalid algorithm for SecureRandom", e);
        }
    }

    /**
     * Hashes a password using PBKDF2 with the provided salt
     * 
     * @param password the password to hash as a char array
     * @param salt     a byte array representing the salt to be used in the hashing
     * @return a byte array representing the hashed password
     * @throws RuntimeException
     */
    public byte[] hashPassword(char[] passsword, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(passsword, salt, ITERATIONS, HASH_LENGTH * 8);
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
            return skf.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }


}
