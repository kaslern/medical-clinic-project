package com.github.kaslern.medicalclinic.account;

import com.github.kaslern.medicalclinic.account.dto.*;
import com.github.kaslern.medicalclinic.exception.MedicalClinicError;
import com.github.kaslern.medicalclinic.exception.MedicalClinicException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserAccountService {
    private final UserAccountRepository userAccountRepository;
    private final UserAccountMapper userAccountMapper;

    @Transactional
    public UserAccountDto createAccount(UserAccountCreateCommand command) {
        if (userAccountRepository.existsByEmail(command.email())) {
            throw new MedicalClinicException(MedicalClinicError.ACCOUNT_ALREADY_EXIST, "Account already exists");
        }
        UserAccount userAccount = userAccountMapper.toEntity(command);
        UserAccount savedAccount = userAccountRepository.save(userAccount);
        UserAccountDto dto = userAccountMapper.toDto(savedAccount);
        return dto;
    }

    @Transactional(readOnly = true)
    public List<UserAccountDto> findAll() {
        return userAccountRepository.findAll().stream()
                .map(userAccountMapper::toDto)
                .toList();
    }

    @Transactional
    public UserAccountDto changePassword(UUID id,
                                         PasswordChangeCommand command) {
        UserAccount existingAccount = userAccountRepository.findById(id)
                .orElseThrow(() -> new MedicalClinicException(
                        MedicalClinicError.ACCOUNT_NOT_FOUND,
                        "Account with id " + id + " not found"));

        existingAccount.changePassword(command.password());
        return userAccountMapper.toDto(existingAccount);
    }

    @Transactional(readOnly = true)
    public UserAccountDto findById(UUID id) {
        return userAccountRepository.findById(id)
                .map(userAccountMapper::toDto)
                .orElseThrow(() -> new MedicalClinicException(
                        MedicalClinicError.ACCOUNT_NOT_FOUND,
                        "Account with id " + id + " not found"));
    }

    @Transactional
    public UserAccountDto updateAccount(UUID id, UserAccountUpdateCommand command) {
        UserAccount existingAccount = userAccountRepository.findById(id)
                .orElseThrow(() -> new MedicalClinicException(
                        MedicalClinicError.ACCOUNT_NOT_FOUND,
                        "Account with id " + id + " not found"));
        if (userAccountRepository.existsByEmail(command.email())) {
            throw new MedicalClinicException(
                    MedicalClinicError.ACCOUNT_ALREADY_EXIST,
                    "Email already exists");
        }
        existingAccount.setEmail(command.email());
        return userAccountMapper.toDto(existingAccount);
    }

    @Transactional
    public void deleteById(UUID id) {userAccountRepository.deleteById(id);}
}
