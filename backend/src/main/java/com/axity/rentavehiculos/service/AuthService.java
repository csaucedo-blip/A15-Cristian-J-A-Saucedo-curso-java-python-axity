package com.axity.rentavehiculos.service;

import com.axity.rentavehiculos.dto.LoginRequest;
import com.axity.rentavehiculos.dto.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}
