package com.axity.rentavehiculos.service.impl;

import com.axity.rentavehiculos.dto.LoginRequest;
import com.axity.rentavehiculos.dto.LoginResponse;
import com.axity.rentavehiculos.entity.Employee;
import com.axity.rentavehiculos.repository.EmployeeRepository;
import com.axity.rentavehiculos.security.JwtService;
import com.axity.rentavehiculos.service.AuthService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(EmployeeRepository employeeRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        // Se usa el mismo mensaje para no dar pistas de cual dato esta mal
        Employee employee = employeeRepository.findByEmployeeNumber(request.employeeNumber().trim())
                .orElseThrow(() -> new BadCredentialsException("Numero de empleado o contraseña incorrectos"));

        if (!employee.isActive() || !passwordEncoder.matches(request.password(), employee.getPassword())) {
            throw new BadCredentialsException("Numero de empleado o contraseña incorrectos");
        }

        String token = jwtService.generateToken(employee.getEmployeeNumber(), employee.getRole());
        return new LoginResponse(token, employee.getEmployeeNumber(), employee.getFullName(), employee.getRole());
    }
}
