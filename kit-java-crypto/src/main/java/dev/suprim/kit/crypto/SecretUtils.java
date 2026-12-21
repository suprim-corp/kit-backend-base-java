package dev.suprim.kit.crypto;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;
import java.util.Objects;
import java.util.UUID;

/**
 * SecretUtils - AES-256-GCM + HKDF-SHA256 encryption utility.
 * <p>
 * Features:
 * - Per-secret key derivation using HKDF with UUID salt
 * - AES-256-GCM authenticated encryption
 * - Optional AAD (Additional Authenticated Data) support
 * - Integrity checksum via HMAC-SHA256
 */
public record SecretUtils(byte[] masterKey, CryptoProvider provider) {
	public static final String ENC_TRANSFORM = "AES/GCM/NoPadding";
	public static final String ENC_NAME = "AES-256-GCM";
	public static final String HMAC_ALGO = "HmacSHA256";

	public static final int KEY_BYTES = 32;      // 256-bit
	public static final int GCM_IV_BYTES = 12;   // 96-bit
	public static final int GCM_TAG_BITS = 128;  // 16 bytes

	/**
	 * Encrypted secret payload containing ciphertext, IV, tag, algorithm, and checksum.
	 */
	public record EncryptedSecret(
			byte[] ciphertext, byte[] iv, byte[] tag, String algo,
			byte[] checksum
	) {
		public EncryptedSecret {
			Objects.requireNonNull(ciphertext, "ciphertext");
			Objects.requireNonNull(iv, "iv");
			Objects.requireNonNull(tag, "tag");
			Objects.requireNonNull(algo, "algo");
			Objects.requireNonNull(checksum, "checksum");
			ciphertext = ciphertext.clone();
			iv = iv.clone();
			tag = tag.clone();
			checksum = checksum.clone();
		}

		@Override
		public byte[] ciphertext() {
			return ciphertext.clone();
		}

		@Override
		public byte[] iv() {
			return iv.clone();
		}

		@Override
		public byte[] tag() {
			return tag.clone();
		}

		@Override
		public byte[] checksum() {
			return checksum.clone();
		}

		@Override
		public boolean equals(Object o) {
			if (this == o) return true;
			if (!(o instanceof EncryptedSecret that)) return false;
			return Arrays.equals(ciphertext, that.ciphertext)
					&& Arrays.equals(iv, that.iv)
					&& Arrays.equals(tag, that.tag)
					&& Objects.equals(algo, that.algo)
					&& Arrays.equals(checksum, that.checksum);
		}

		@Override
		public int hashCode() {
			return Objects.hash(algo, Arrays.hashCode(ciphertext), Arrays.hashCode(iv), Arrays.hashCode(tag), Arrays.hashCode(checksum));
		}
	}

	/**
	 * Creates SecretUtils with the default JDK crypto provider.
	 */
	public SecretUtils(byte[] masterKey) {
		this(masterKey, CryptoProvider.DEFAULT);
	}

	/**
	 * Creates SecretUtils with a custom crypto provider.
	 */
	public SecretUtils(byte[] masterKey, CryptoProvider provider) {
		if (Objects.isNull(masterKey) || masterKey.length != KEY_BYTES) {
			throw new IllegalArgumentException("masterKey must be 32 bytes (256-bit).");
		}
		this.masterKey = masterKey.clone();
		this.provider = Objects.requireNonNullElse(provider, CryptoProvider.DEFAULT);
	}

	@Override
	public byte[] masterKey() {
		return masterKey.clone();
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof SecretUtils that)) return false;
		return Arrays.equals(masterKey, that.masterKey)
				&& Objects.equals(provider, that.provider);
	}

	@Override
	public int hashCode() {
		return 31 * Arrays.hashCode(masterKey) + Objects.hashCode(provider);
	}
	/* ===================== Factory ===================== */

	public static SecretUtils fromBase64Key(String base64Key) {
		if (Objects.isNull(base64Key) || base64Key.isBlank()) {
			throw new IllegalArgumentException("base64Key is blank.");
		}
		return new SecretUtils(Base64.getDecoder().decode(base64Key));
	}

	public static SecretUtils fromHexKey(String hexKey) {
		if (Objects.isNull(hexKey) || hexKey.isBlank()) {
			throw new IllegalArgumentException("hexKey is blank.");
		}
		return new SecretUtils(hexToBytes(hexKey));
	}

	/* ===================== Core APIs ===================== */

	/**
	 * Encrypt plaintext for a given secretId.
	 */
	public EncryptedSecret encrypt(byte[] plaintext, UUID secretId, byte[] aad) {
		Objects.requireNonNull(plaintext, "plaintext");
		Objects.requireNonNull(secretId, "secretId");
		try {
			byte[] iv = SecretCrypto.secureRandom(GCM_IV_BYTES);
			byte[] subKey = SecretCrypto.hkdfSha256(
					provider,
					masterKey,
					SecretCrypto.salt(secretId),
					"secrets:v1"
			);

			Cipher cipher = provider.getCipher(ENC_TRANSFORM);
			GCMParameterSpec gcm = new GCMParameterSpec(GCM_TAG_BITS, iv);
			SecretKey aesKey = new SecretKeySpec(subKey, "AES");
			cipher.init(Cipher.ENCRYPT_MODE, aesKey, gcm);

			if (Objects.nonNull(aad) && aad.length > 0) {
				cipher.updateAAD(aad);
			}

			byte[][] split = SecretCrypto.splitCtAndTag(cipher.doFinal(plaintext));
			byte[] checksum = SecretCrypto.hmacSha256(provider, masterKey, plaintext);

			return new EncryptedSecret(split[0], iv, split[1], ENC_NAME, checksum);
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException("Encrypt failed", e);
		}
	}

	/**
	 * Decrypt payload using the same secretId and AAD.
	 */
	public byte[] decrypt(EncryptedSecret payload, UUID secretId, byte[] aad) {
		Objects.requireNonNull(payload, "payload");
		Objects.requireNonNull(secretId, "secretId");
		if (!ENC_NAME.equals(payload.algo())) {
			throw new IllegalArgumentException("Unsupported algorithm: " + payload.algo());
		}
		try {
			byte[] subKey = SecretCrypto.hkdfSha256(
					provider,
					masterKey,
					SecretCrypto.salt(secretId),
					"secrets:v1"
			);

			Cipher cipher = provider.getCipher(ENC_TRANSFORM);
			GCMParameterSpec gcm = new GCMParameterSpec(
					GCM_TAG_BITS,
					payload.iv()
			);
			SecretKey aesKey = new SecretKeySpec(subKey, "AES");
			cipher.init(Cipher.DECRYPT_MODE, aesKey, gcm);

			if (Objects.nonNull(aad) && aad.length > 0) {
				cipher.updateAAD(aad);
			}

			byte[] ctAndTag = SecretCrypto.joinCtAndTag(
					payload.ciphertext(),
					payload.tag()
			);
			byte[] plaintext = cipher.doFinal(ctAndTag);
			byte[] expectedChecksum = SecretCrypto.hmacSha256(
					provider,
					masterKey,
					plaintext
			);
			if (!MessageDigest.isEqual(expectedChecksum, payload.checksum())) {
				throw new IllegalStateException("Checksum mismatch");
			}
			return plaintext;
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException("Decrypt failed", e);
		}
	}
	/* ===================== Helpers ===================== */

	/**
	 * Generate a new random AES-256 key encoded as Base64.
	 */
	public static String generateBase64Key() {
		return generateBase64Key(CryptoProvider.DEFAULT);
	}

	/**
	 * Generate a new random AES-256 key encoded as Base64 using specified provider.
	 */
	public static String generateBase64Key(CryptoProvider provider) {
		return SecretCrypto.generateBase64Key(provider);
	}
	public static String bytesToBase64(byte[] bytes) {
		return Base64.getEncoder().encodeToString(bytes);
	}

	public static byte[] base64ToBytes(String base64) {
		if (Objects.isNull(base64) || base64.isBlank()) {
			throw new IllegalArgumentException("base64 is blank.");
		}
		return Base64.getDecoder().decode(base64);
	}

	public static byte[] hexToBytes(String hex) {
		return SecretCrypto.hexToBytes(hex);
	}
}
