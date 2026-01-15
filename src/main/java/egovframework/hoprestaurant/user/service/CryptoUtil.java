package egovframework.hoprestaurant.user.service;

public interface CryptoUtil {
	String encrypt(String plain) throws Exception;

	String decrypt(String cipher) throws Exception;
}