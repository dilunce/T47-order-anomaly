package com.t47.anomaly.vo;

public record LoginVO(
        String token,
        String tokenType,
        long expiresIn,
        UserVO user
) {
    public static LoginVO of(String token, long expiresInSeconds, UserVO user) {
        return new LoginVO(token, "Bearer", expiresInSeconds, user);
    }
}
