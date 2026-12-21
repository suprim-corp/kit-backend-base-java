package dev.suprim.kit.crypto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SecretUtilsSecurityTest {

	private SecretUtils utils;
	private UUID secretId;

	@BeforeEach
	void setUp() {
		utils = new SecretUtils(new byte[SecretUtils.KEY_BYTES]);
		secretId = UUID.randomUUID();
	}

	@Test
	void encryptDecrypt_emptyPlaintext_succeeds() {
		SecretUtils.EncryptedSecret encrypted = utils.encrypt(new byte[0], secretId, null);

		assertEquals(0, encrypted.ciphertext().length);
		assertEquals(SecretUtils.GCM_TAG_BITS / 8, encrypted.tag().length);
		assertArrayEquals(new byte[0], utils.decrypt(encrypted, secretId, null));
	}

	@Test
	void decrypt_tamperedChecksum_throws() {
		byte[] plaintext = "secret".getBytes(StandardCharsets.UTF_8);
		SecretUtils.EncryptedSecret encrypted = utils.encrypt(plaintext, secretId, null);
		byte[] checksum = encrypted.checksum();
		checksum[0] ^= 0xFF;
		SecretUtils.EncryptedSecret tampered = new SecretUtils.EncryptedSecret(
				encrypted.ciphertext(),
				encrypted.iv(),
				encrypted.tag(),
				encrypted.algo(),
				checksum
		);

		assertThrows(IllegalStateException.class, () -> utils.decrypt(tampered, secretId, null));
	}

	@Test
	void decrypt_unsupportedAlgorithm_throws() {
		byte[] plaintext = "secret".getBytes(StandardCharsets.UTF_8);
		SecretUtils.EncryptedSecret encrypted = utils.encrypt(plaintext, secretId, null);
		SecretUtils.EncryptedSecret wrongAlgorithm = new SecretUtils.EncryptedSecret(
				encrypted.ciphertext(),
				encrypted.iv(),
				encrypted.tag(),
				"AES-128-GCM",
				encrypted.checksum()
		);

		assertThrows(IllegalArgumentException.class, () -> utils.decrypt(wrongAlgorithm, secretId, null));
	}

	@Test
	void masterKeyAccessor_returnsDefensiveCopy() {
		byte[] original = utils.masterKey();
		byte[] exposed = utils.masterKey();
		exposed[0] = 99;

		assertArrayEquals(original, utils.masterKey());
	}

	@Test
	void encryptedSecret_arraysAreDefensivelyCopied() {
		byte[] ciphertext = new byte[]{1, 2, 3};
		byte[] iv = new byte[SecretUtils.GCM_IV_BYTES];
		byte[] tag = new byte[SecretUtils.GCM_TAG_BITS / 8];
		byte[] checksum = new byte[32];
		SecretUtils.EncryptedSecret secret = new SecretUtils.EncryptedSecret(
				ciphertext,
				iv,
				tag,
				SecretUtils.ENC_NAME,
				checksum
		);

		ciphertext[0] = 99;
		iv[0] = 99;
		tag[0] = 99;
		checksum[0] = 99;

		assertArrayEquals(new byte[]{1, 2, 3}, secret.ciphertext());
		assertEquals(0, secret.iv()[0]);
		assertEquals(0, secret.tag()[0]);
		assertEquals(0, secret.checksum()[0]);

		secret.ciphertext()[0] = 88;
		assertArrayEquals(new byte[]{1, 2, 3}, secret.ciphertext());
	}
}
