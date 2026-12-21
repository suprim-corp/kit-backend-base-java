package dev.suprim.kit.crypto;

import javax.crypto.KeyGenerator;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Objects;
import java.util.UUID;

import static java.util.Objects.nonNull;

/**
 * Package-private cryptographic primitives used by {@link SecretUtils}.
 */
final class SecretCrypto {

	private SecretCrypto() {
		throw new UnsupportedOperationException("Utility class cannot be instantiated");
	}

	static byte[] hkdfSha256(
			CryptoProvider provider,
			byte[] ikm,
			byte[] salt,
			String info
	) {
		try {
			byte[] saltBytes = new byte[32];
			if (nonNull(salt)) {
				saltBytes = salt;
			}
			byte[] prk = hmacSha256(
					provider,
					saltBytes,
					ikm
			);
			byte[] infoBytes = new byte[0];
			if (nonNull(info)) {
				infoBytes = info.getBytes(StandardCharsets.UTF_8);
			}
			int length = SecretUtils.KEY_BYTES;
			int hashLen = 32;
			int blocks = (int) Math.ceil((double) length / (double) hashLen);

			byte[] previous = new byte[0];
			ByteBuffer okm = ByteBuffer.allocate(blocks * hashLen);
			for (int i = 1; i <= blocks; i++) {
				Mac mac = provider.getMac(SecretUtils.HMAC_ALGO);
				mac.init(new SecretKeySpec(prk, SecretUtils.HMAC_ALGO));
				mac.update(previous);
				mac.update(infoBytes);
				mac.update((byte) i);
				previous = mac.doFinal();
				okm.put(previous);
			}
			byte[] out = new byte[length];
			okm.flip();
			okm.get(out, 0, length);
			return out;
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException("HKDF failed", e);
		}
	}

	static byte[] hmacSha256(CryptoProvider provider, byte[] key, byte[] data) {
		try {
			Mac mac = provider.getMac(SecretUtils.HMAC_ALGO);
			mac.init(new SecretKeySpec(key, SecretUtils.HMAC_ALGO));
			return mac.doFinal(data);
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException("HMAC failed", e);
		}
	}

	static byte[] salt(UUID secretId) {
		ByteBuffer bb = ByteBuffer.allocate(16).order(ByteOrder.BIG_ENDIAN);
		bb.putLong(secretId.getMostSignificantBits());
		bb.putLong(secretId.getLeastSignificantBits());
		return bb.array();
	}

	static byte[] secureRandom(int length) {
		SecureRandom random = new SecureRandom();
		byte[] out = new byte[length];
		random.nextBytes(out);
		return out;
	}

	static byte[][] splitCtAndTag(byte[] ctAndTag) {
		int tagLen = SecretUtils.GCM_TAG_BITS / 8;
		int ctLen = ctAndTag.length - tagLen;
		if (ctLen < 0) {
			throw new IllegalArgumentException("Invalid GCM output length.");
		}
		byte[] ct = new byte[ctLen];
		byte[] tag = new byte[tagLen];
		System.arraycopy(ctAndTag, 0, ct, 0, ctLen);
		System.arraycopy(ctAndTag, ctLen, tag, 0, tagLen);
		return new byte[][]{ct, tag};
	}

	static byte[] joinCtAndTag(byte[] ct, byte[] tag) {
		byte[] out = new byte[ct.length + tag.length];
		System.arraycopy(ct, 0, out, 0, ct.length);
		System.arraycopy(tag, 0, out, ct.length, tag.length);
		return out;
	}

	static String generateBase64Key(CryptoProvider provider) {
		try {
			KeyGenerator kg = provider.getKeyGenerator("AES");
			kg.init(256);
			SecretKey sk = kg.generateKey();
			return Base64.getEncoder().encodeToString(sk.getEncoded());
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException("Cannot generate AES key", e);
		}
	}

	static byte[] hexToBytes(String hex) {
		Objects.requireNonNull(hex, "hex");
		String s = hex.startsWith("0x") || hex.startsWith("0X")
				? hex.substring(2)
				: hex;
		int len = s.length();
		if (len % 2 != 0) {
			throw new IllegalArgumentException("Invalid hex length.");
		}
		byte[] out = new byte[len / 2];
		for (int i = 0; i < len; i += 2) {
			int high = hexDigit(s.charAt(i));
			int low = hexDigit(s.charAt(i + 1));
			if (high < 0 || low < 0) {
				throw new IllegalArgumentException("Invalid hex character at index " + i);
			}
			out[i / 2] = (byte) ((high << 4) + low);
		}
		return out;
	}

	private static int hexDigit(char c) {
		if (c > 0x7F) {
			return -1;
		}
		return Character.digit(c, 16);
	}
}
