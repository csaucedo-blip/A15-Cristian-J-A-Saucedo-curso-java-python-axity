package com.axity.rentavehiculos.service;

import com.axity.rentavehiculos.dto.RentalRequest;
import com.axity.rentavehiculos.dto.RentalResponse;
import com.axity.rentavehiculos.dto.ReturnRequest;
import com.axity.rentavehiculos.entity.RentalStatus;

import java.util.List;

public interface RentalService {

    List<RentalResponse> findAll(RentalStatus status);

    RentalResponse findById(Long id);

    RentalResponse create(RentalRequest request, String employeeNumber);

    RentalResponse registerReturn(Long id, ReturnRequest request);
}
