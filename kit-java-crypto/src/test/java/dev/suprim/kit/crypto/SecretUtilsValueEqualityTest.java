package dev.suprim.kit.crypto;

import org.junit.jupiter.api.Test;

import javax.crypto.Cipher;

import static org.junit.jupiter.api.Assertions.*;

class SecretUtilsValueEqualityTest {

    private static final byte[] KEY = new byte[32];
    private static final byte[] OTHER_KEY = otherKey();

    private static byte[] otherKey() {
        byte[] key = new byte[32];
        key[0] = 1;
        return key;
    }

    @Test
    void secretUtils_equalsAndHashCodeUseKeyAndProviderValues() {
        SecretUtils secret = new SecretUtils(KEY);
        SecretUtils copy = new SecretUtils(KEY);
        CryptoProvider customProvider = transformation -> Cipher.getInstance(transformation);

        assertTrue(secret.equals(secret));
        assertEquals(secret, copy);
        assertEquals(secret.hashCode(), copy.hashCode());
        assertNotEquals(secret, null);
        assertNotEquals(secret, "other");
        assertNotEquals(secret, new SecretUtils(OTHER_KEY));
        assertNotEquals(secret, new SecretUtils(KEY, customProvider));
    }

    @Test
    void encryptedSecret_equalsAndHashCodeUseArrayValues() {
        SecretUtils.EncryptedSecret secret = encrypted(
                new byte[]{1},
                new byte[]{2},
                new byte[]{3},
                "AES",
                new byte[]{4}
        );
        SecretUtils.EncryptedSecret copy = encrypted(
                new byte[]{1},
                new byte[]{2},
                new byte[]{3},
                "AES",
                new byte[]{4}
        );

        assertTrue(secret.equals(secret));
        assertEquals(secret, copy);
        assertEquals(secret.hashCode(), copy.hashCode());
        assertNotEquals(secret, null);
        assertNotEquals(secret, "other");
        assertNotEquals(
                secret,
                encrypted(new byte[]{9}, new byte[]{2}, new byte[]{3}, "AES", new byte[]{4})
        );
        assertNotEquals(
                secret,
                encrypted(new byte[]{1}, new byte[]{9}, new byte[]{3}, "AES", new byte[]{4})
        );
        assertNotEquals(
                secret,
                encrypted(new byte[]{1}, new byte[]{2}, new byte[]{9}, "AES", new byte[]{4})
        );
        assertNotEquals(
                secret,
                encrypted(new byte[]{1}, new byte[]{2}, new byte[]{3}, "OTHER", new byte[]{4})
        );
        assertNotEquals(
                secret,
                encrypted(new byte[]{1}, new byte[]{2}, new byte[]{3}, "AES", new byte[]{9})
        );
    }

    private static SecretUtils.EncryptedSecret encrypted(
            byte[] ciphertext,
            byte[] iv,
            byte[] tag,
            String algo,
            byte[] checksum
    ) {
        return new SecretUtils.EncryptedSecret(ciphertext, iv, tag, algo, checksum);
    }
}
