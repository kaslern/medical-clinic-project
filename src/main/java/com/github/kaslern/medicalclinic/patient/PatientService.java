package com.github.kaslern.medicalclinic.patient;

import com.github.kaslern.medicalclinic.account.Role;
import com.github.kaslern.medicalclinic.account.UserAccount;
import com.github.kaslern.medicalclinic.account.UserAccountRepository;
import com.github.kaslern.medicalclinic.account.dto.PasswordChangeCommand;
import com.github.kaslern.medicalclinic.exception.MedicalClinicError;
import com.github.kaslern.medicalclinic.exception.MedicalClinicException;
import com.github.kaslern.medicalclinic.patient.dto.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final PatientMapper patientMapper;
    private final UserAccountRepository userAccountRepository;

    public PatientDto addPatient(PatientCreateCommand command) {
        if (userAccountRepository.existsByEmail(command.email())) {
            throw new MedicalClinicException(MedicalClinicError.ACCOUNT_ALREADY_EXIST, "Account already exist");
        }
        UserAccount account = new UserAccount(
                command.email(), command.password(), Role.PATIENT);
        UserAccount savedAccount = userAccountRepository.save(account);
        Patient patient = patientMapper.toEntity(command, savedAccount);
        Patient savedPatient = patientRepository.save(patient);
        return patientMapper.toDto(savedPatient);
    }

    public List<PatientDto> getAllPatients() {
        return patientRepository.findAll().stream()
                .map(patientMapper::toDto)
                .toList();
    }

    public PatientDto findByEmail(String email) {
        return patientRepository.findByUserAccount_Email(email)
                .map(patientMapper::toDto)
                .orElseThrow(() -> new MedicalClinicException(MedicalClinicError.PATIENT_NOT_FOUND,
                        "patient with email " + email + " not found"));
    }

    public PatientDto update(String email, PatientUpdateCommand command) {
        return patientRepository.findByUserAccount_Email(email)
                .map(patient -> { patientMapper.update(command, patient);
            return patientMapper.toDto(patientRepository.save(patient));
        })
                .orElseThrow(() -> new MedicalClinicException(MedicalClinicError.PATIENT_NOT_FOUND,
                "patient with email " + email + " not found"));
    }

    public void deleteById(UUID id) {
        patientRepository.findById(id)
                .ifPresent(patient -> {
                    UUID accountId = patient.getUserAccount().getId();
                    patientRepository.deleteById(id);
                    userAccountRepository.deleteById(accountId);
                });
    }
}

