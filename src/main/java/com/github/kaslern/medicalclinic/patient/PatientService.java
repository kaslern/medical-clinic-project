package com.github.kaslern.medicalclinic.patient;

import com.github.kaslern.medicalclinic.account.Role;
import com.github.kaslern.medicalclinic.account.UserAccount;
import com.github.kaslern.medicalclinic.account.UserAccountRepository;
import com.github.kaslern.medicalclinic.account.dto.PasswordChangeCommand;
import com.github.kaslern.medicalclinic.exception.MedicalClinicError;
import com.github.kaslern.medicalclinic.exception.MedicalClinicException;
import com.github.kaslern.medicalclinic.patient.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final PatientMapper patientMapper;
    private final UserAccountRepository userAccountRepository;

    @Transactional
    public PatientDto addPatient(PatientCreateCommand command) {
        if (userAccountRepository.existsByEmail(command.email())) {
            throw new MedicalClinicException(MedicalClinicError.ACCOUNT_ALREADY_EXIST, "Account already exist");
        }
        UserAccount account = new UserAccount(
                command.email(), command.password(), Role.PATIENT);
        Patient patient = patientMapper.toEntity(command, account);
        Patient savedPatient = patientRepository.save(patient);
        return patientMapper.toDto(savedPatient);
    }

    @Transactional(readOnly = true)
    public List<PatientDto> getAllPatients() {
        return patientRepository.findAll().stream()
                .map(patientMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public PatientDto findByEmail(String email) {
        return patientRepository.findByUserAccount_Email(email)
                .map(patientMapper::toDto)
                .orElseThrow(() -> new MedicalClinicException(MedicalClinicError.PATIENT_NOT_FOUND,
                        "patient with email " + email + " not found"));
    }

    @Transactional
    public PatientDto update(String email, PatientUpdateCommand command) {
        return patientRepository.findByUserAccount_Email(email)
                .map(patient -> { patientMapper.update(command, patient);
            return patientMapper.toDto(patient);
        })
                .orElseThrow(() -> new MedicalClinicException(MedicalClinicError.PATIENT_NOT_FOUND,
                "patient with email " + email + " not found"));
    }

    @Transactional
    public void deleteById(UUID id) {
        patientRepository.findById(id)
                .ifPresent(patientRepository::delete);
    }
}

