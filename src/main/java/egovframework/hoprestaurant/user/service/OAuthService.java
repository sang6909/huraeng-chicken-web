package egovframework.hoprestaurant.user.service;

import javax.servlet.http.HttpServletRequest;

import egovframework.hoprestaurant.vo.UserVO;

public interface OAuthService {
	boolean isKakaoEnabled();

	boolean isNaverEnabled();

	String buildKakaoAuthorizeUrl(HttpServletRequest req, String state) throws Exception;

	String buildNaverAuthorizeUrl(HttpServletRequest req, String state) throws Exception;

	UserVO loginWithKakao(String code, HttpServletRequest req) throws Exception;

	UserVO loginWithNaver(String code, String state, HttpServletRequest req) throws Exception;
}