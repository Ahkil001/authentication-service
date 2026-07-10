package com.auth.service;

import com.auth.entity.RefreshToken;
import com.auth.entity.Users;

public interface RefreshTokenService {

    RefreshToken createRefreshToken(Users user);

    RefreshToken verifyRefreshToken(String token);

    void revokeRefreshToken(String token);

}