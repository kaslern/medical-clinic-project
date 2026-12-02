package com.github.kaslern.medicalclinic.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum MedicalClinicError {
    PATIENT_ALREADY_EXIST(HttpStatus.CONFLICT),
    PATIENT_NOT_FOUND(HttpStatus.NOT_FOUND),
    ACCOUNT_ALREADY_EXIST(HttpStatus.CONFLICT),
    ACCOUNT_NOT_FOUND(HttpStatus.NOT_FOUND),
    SPECIALIZATION_ALREADY_EXIST(HttpStatus.CONFLICT),
    SPECIALIZATION_NOT_FOUND(HttpStatus.NOT_FOUND),
    FACILITY_ALREADY_EXISTS(HttpStatus.CONFLICT),
    FACILITY_NOT_FOUND(HttpStatus.NOT_FOUND),
    DOCTOR_NOT_FOUND(HttpStatus.NOT_FOUND);

    private final HttpStatus status;
}
