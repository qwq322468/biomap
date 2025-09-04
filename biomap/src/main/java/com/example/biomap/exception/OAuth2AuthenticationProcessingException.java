package com.example.biomap.exception;

import org.springframework.security.core.AuthenticationException;

//當處理從 OAuth2 提供商返回的資料時，如果發生錯誤則拋出此例外
public class OAuth2AuthenticationProcessingException extends AuthenticationException {
    public OAuth2AuthenticationProcessingException(String msg) {
        super(msg);
    }
    public OAuth2AuthenticationProcessingException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
