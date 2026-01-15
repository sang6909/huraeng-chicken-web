package egovframework.hoprestaurant.user.service.impl;

import java.security.SecureRandom;

import javax.annotation.Resource;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Base64;
import org.springframework.stereotype.Service;

import egovframework.hoprestaurant.user.service.CryptoUtil;

@Service("cryptoUtil")
public class CryptoUtilImpl implements CryptoUtil {

  private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";
  private static final String CHARSET = "UTF-8";
  private static final int IV_LEN = 16;

  @Resource(name="cryptoKey")
  private String key; // global.properties에서 주입받음(16자 권장)

  @Override
  public String encrypt(String plain) throws Exception {
    if (plain == null) return null;

    byte[] keyBytes = key.getBytes(CHARSET);
    SecretKeySpec keySpec = buildAesKey();

    byte[] iv = new byte[IV_LEN];
    new SecureRandom().nextBytes(iv);
    IvParameterSpec ivSpec = new IvParameterSpec(iv);

    Cipher cipher = Cipher.getInstance(TRANSFORMATION);
    cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);

    byte[] enc = cipher.doFinal(plain.getBytes(CHARSET));

    // iv + enc를 합쳐서 Base64
    byte[] combined = new byte[iv.length + enc.length];
    System.arraycopy(iv, 0, combined, 0, iv.length);
    System.arraycopy(enc, 0, combined, iv.length, enc.length);

    return Base64.encodeBase64String(combined);
  }

  @Override
  public String decrypt(String cipherText) throws Exception {
    if (cipherText == null) return null;

    byte[] combined = Base64.decodeBase64(cipherText);
    if (combined.length <= IV_LEN) return null;

    byte[] iv = new byte[IV_LEN];
    byte[] enc = new byte[combined.length - IV_LEN];

    System.arraycopy(combined, 0, iv, 0, IV_LEN);
    System.arraycopy(combined, IV_LEN, enc, 0, enc.length);

    byte[] keyBytes = key.getBytes(CHARSET);
    SecretKeySpec keySpec = buildAesKey();
    IvParameterSpec ivSpec = new IvParameterSpec(iv);

    Cipher cipher = Cipher.getInstance(TRANSFORMATION);
    cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);

    byte[] dec = cipher.doFinal(enc);
    return new String(dec, CHARSET);
  }
  
  private SecretKeySpec buildAesKey() throws Exception {
	  byte[] keyBytes = key.getBytes(CHARSET);

	  // AES-128: 16바이트로 강제 (길면 자르고, 짧으면 0으로 패딩)
	  byte[] aesKey = new byte[16];
	  System.arraycopy(keyBytes, 0, aesKey, 0, Math.min(keyBytes.length, 16));

	  return new SecretKeySpec(aesKey, "AES");
  }
}
