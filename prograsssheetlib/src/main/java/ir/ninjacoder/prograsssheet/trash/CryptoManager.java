package ir.ninjacoder.prograsssheet.trash;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import ir.ninjacoder.prograsssheet.fileinfo.CoroutineManager;

public class CryptoManager {

  private static final String ALGORITHM = "AES/GCM/NoPadding";
  private static final int TAG_LENGTH = 128;
  private static final int IV_SIZE = 12;
  private static final int SALT_SIZE = 16;
  private static final int KEY_SIZE = 256;
  private static final int ITERATIONS = 10000;

  private static final String SECRET_PASS = "GhostIDE_Trash_SecureKey_2024!@#";

  public interface CryptoCallback {
    void onSuccess(File encryptedFile);

    void onError(Exception e);
  }

  public interface DecryptCallback {
    void onSuccess(File decryptedFile);

    void onError(Exception e);
  }

  public static void encryptFile(File sourceFile, File destFile, CryptoCallback callback) {
    CoroutineManager.runOnIO(
        () -> {
          try {
            SecureRandom random = new SecureRandom();
            byte[] iv = new byte[IV_SIZE];
            random.nextBytes(iv);
            byte[] salt = new byte[SALT_SIZE];
            random.nextBytes(salt);

            SecretKey key = getKeyFromPassword(SECRET_PASS, salt);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH, iv);
            cipher.init(Cipher.ENCRYPT_MODE, key, spec);

            byte[] fileBytes = readFileBytes(sourceFile);
            byte[] encryptedBytes = cipher.doFinal(fileBytes);

            FileOutputStream fos = new FileOutputStream(destFile);
            fos.write(salt);
            fos.write(iv);
            fos.write(encryptedBytes);
            fos.close();

            return destFile;
          } catch (Exception e) {
            throw new Exception("Encryption failed: " + e.getMessage());
          }
        },
        new CoroutineManager.CoroutineCallback<File>() {
          @Override
          public void onSuccess(File result) {
            if (callback != null) callback.onSuccess(result);
          }

          @Override
          public void onError(Exception e) {
            if (callback != null) callback.onError(e);
          }
        });
  }

  public static void decryptFile(File sourceFile, File destFile, DecryptCallback callback) {
    CoroutineManager.runOnIO(
        () -> {
          try {
            byte[] encryptedData = readFileBytes(sourceFile);

            byte[] salt = new byte[SALT_SIZE];
            byte[] iv = new byte[IV_SIZE];
            byte[] cipherText = new byte[encryptedData.length - SALT_SIZE - IV_SIZE];

            System.arraycopy(encryptedData, 0, salt, 0, SALT_SIZE);
            System.arraycopy(encryptedData, SALT_SIZE, iv, 0, IV_SIZE);
            System.arraycopy(encryptedData, SALT_SIZE + IV_SIZE, cipherText, 0, cipherText.length);

            SecretKey key = getKeyFromPassword(SECRET_PASS, salt);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH, iv);
            cipher.init(Cipher.DECRYPT_MODE, key, spec);

            byte[] decryptedBytes = cipher.doFinal(cipherText);

            FileOutputStream fos = new FileOutputStream(destFile);
            fos.write(decryptedBytes);
            fos.close();

            return destFile;
          } catch (Exception e) {
            throw new Exception("Decryption failed: " + e.getMessage());
          }
        },
        new CoroutineManager.CoroutineCallback<File>() {
          @Override
          public void onSuccess(File result) {
            if (callback != null) callback.onSuccess(result);
          }

          @Override
          public void onError(Exception e) {
            if (callback != null) callback.onError(e);
          }
        });
  }

  private static SecretKey getKeyFromPassword(String password, byte[] salt) throws Exception {
    KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_SIZE);
    SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
    return new SecretKeySpec(factory.generateSecret(spec).getEncoded(), "AES");
  }

  private static byte[] readFileBytes(File file) throws Exception {
    FileInputStream fis = new FileInputStream(file);
    byte[] bytes = new byte[(int) file.length()];
    fis.read(bytes);
    fis.close();
    return bytes;
  }
}
