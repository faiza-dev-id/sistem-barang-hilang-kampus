package util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

// Password disimpan dalam bentuk hash (PBKDF2), tidak pernah sebagai teks biasa.
// Format tersimpan: pbkdf2$<iterasi>$<salt base64>$<hash base64>
public final class PasswordUtil {

    public static final String PREFIKS = "pbkdf2$";
    private static final int ITERASI = 65536;

    private PasswordUtil() { }

    public static boolean sudahTerhash(String teks) {
        return teks != null && teks.startsWith(PREFIKS);
    }

    public static String hash(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return PREFIKS + ITERASI + "$" + Base64.getEncoder().encodeToString(salt)
                + "$" + Base64.getEncoder().encodeToString(turunkan(password, salt, ITERASI));
    }

    public static boolean cocok(String password, String tersimpan) {
        if (password == null || !sudahTerhash(tersimpan)) return false;
        String[] bagian = tersimpan.split("\\$");
        if (bagian.length != 4) return false;
        int iterasi = Integer.parseInt(bagian[1]);
        byte[] salt = Base64.getDecoder().decode(bagian[2]);
        byte[] seharusnya = Base64.getDecoder().decode(bagian[3]);
        return MessageDigest.isEqual(seharusnya, turunkan(password, salt, iterasi));
    }

    private static byte[] turunkan(String password, byte[] salt, int iterasi) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterasi, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Gagal memproses password", e);
        }
    }
}
