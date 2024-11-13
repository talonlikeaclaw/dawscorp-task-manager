package taskmanagement;

import javax.crypto.*;
import javax.crypto.spec.PBEKeySpec;
import java.security.*;
import java.security.spec.InvalidKeySpecException;

public class PasswordManager {
  private static final int SALT_LENGTH = 16;
  private static final int HASH_LENGTH = 64;
  private static final int ITERATIONS = 100000;

  public byte[] generateSalt() {
    SecureRandom sr;
    try {
      sr = SecureRandom.getInstance("SHA1PRNG");
      byte[] salt = new byte[SALT_LENGTH];
      sr.nextBytes(salt);
      return salt;
    } catch (NoSuchAlgorithmException e) {
      throw new RuntimeException("Invalid alorithm for SecureRandom", e);
    }
  }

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
