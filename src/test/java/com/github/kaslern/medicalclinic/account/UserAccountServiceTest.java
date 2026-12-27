package com.github.kaslern.medicalclinic.account;

import com.github.kaslern.medicalclinic.account.dto.*;
import com.github.kaslern.medicalclinic.exception.MedicalClinicError;
import com.github.kaslern.medicalclinic.exception.MedicalClinicException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserAccountServiceTest {

    @Mock
    private UserAccountRepository userAccountRepository;
    @Mock
    private UserAccountMapper userAccountMapper;
    @InjectMocks
    private UserAccountService userAccountService;

    @Test
    void createAccount_newEmail_returnsDto() {
        // given
        UUID accountId = UUID.randomUUID();

        UserAccountCreateCommand command = new UserAccountCreateCommand(
                "adam.nowak@example.com",
                "Password123",
                Role.ADMIN
        );

        UserAccount account = new UserAccount(
                "adam.nowak@example.com",
                "Password123",
                Role.ADMIN
        );

        UserAccountDto expectedDto = new UserAccountDto(
                accountId,
                "adam.nowak@example.com",
                Role.ADMIN
        );
        when(userAccountRepository.existsByEmail(command.email())).thenReturn(false);
        when(userAccountMapper.toEntity(command)).thenReturn(account);
        when(userAccountRepository.save(account)).thenReturn(account);
        when(userAccountMapper.toDto(account)).thenReturn(expectedDto);

        // when
        UserAccountDto result = userAccountService.createAccount(command);

        // then
        assertEquals(expectedDto, result);
        verify(userAccountRepository).save(account);
    }

    @Test
    void createAccount_emailAlreadyExists_throwsException() {
        // given
        UserAccountCreateCommand command = new UserAccountCreateCommand(
                "adam.nowak@example.com",
                "Password123",
                Role.ADMIN
        );

        when(userAccountRepository.existsByEmail(command.email())).thenReturn(true);

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> userAccountService.createAccount(command));
        assertEquals(MedicalClinicError.ACCOUNT_ALREADY_EXIST, exception.getError());
        verify(userAccountRepository, never()).save(any(UserAccount.class));
    }

    @Test
    void findAll_twoAccountsExist_returnsBoth() {
        // given
        UserAccount account1 = new UserAccount(
                "adam.nowak@example.com",
                "Password123",
                Role.ADMIN
        );

        UserAccount account2 = new UserAccount(
                "anna.kowalska@example.com",
                "Password456",
                Role.DOCTOR
        );

        UserAccountDto dto1 = new UserAccountDto(
                UUID.randomUUID(),
                "adam.nowak@example.com",
                Role.ADMIN
        );

        UserAccountDto dto2 = new UserAccountDto(
                UUID.randomUUID(),
                "anna.kowalska@example.com",
                Role.DOCTOR
        );

        when(userAccountRepository.findAll()).thenReturn(List.of(account1, account2));
        when(userAccountMapper.toDto(account1)).thenReturn(dto1);
        when(userAccountMapper.toDto(account2)).thenReturn(dto2);

        // when
        List<UserAccountDto> result = userAccountService.findAll();

        //then
        assertEquals(List.of(dto1, dto2), result);
    }

    @Test
    void findAll_noAccounts_returnsEmptyList() {
        // given
        when(userAccountRepository.findAll()).thenReturn(List.of());
        // when
        List<UserAccountDto> result = userAccountService.findAll();
        // then
        assertTrue(result.isEmpty());
    }

    @Test
    void changePassword_accountExists_changesPassword() {
        // given
        UUID accountId = UUID.randomUUID();

        UserAccount account = new UserAccount(
                "adam.nowak@example.com",
                "OldPassword123",
                Role.ADMIN
        );

        PasswordChangeCommand command = new PasswordChangeCommand(
                "NewPassword456"
        );

        UserAccountDto expectedDto = new UserAccountDto(
                accountId,
                "adam.nowak@example.com",
                Role.ADMIN
        );
        when(userAccountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(userAccountMapper.toDto(account)).thenReturn(expectedDto);

        // when
        UserAccountDto result = userAccountService.changePassword(accountId, command);

        // then
        assertEquals(expectedDto, result);
        assertEquals(command.password(), account.getPassword());
    }

    @Test
    void changePassword_accountNotFound_throwsException() {
        // given
        UUID accountId = UUID.randomUUID();

        PasswordChangeCommand command = new PasswordChangeCommand(
                "NewPassword456"
        );

        when(userAccountRepository.findById(accountId))
                .thenReturn(Optional.empty());

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> userAccountService.changePassword(accountId, command));
        assertEquals(MedicalClinicError.ACCOUNT_NOT_FOUND, exception.getError());
        assertEquals("Account with id " + accountId + " not found", exception.getMessage());
    }

    @Test
    void changePassword_passwordTooShort_throwsException() {
        // given
        UUID accountId = UUID.randomUUID();

        UserAccount account = new UserAccount(
                "adam.nowak@example.com",
                "OldPassword123",
                Role.ADMIN
        );

        PasswordChangeCommand command = new PasswordChangeCommand("abc");

        when(userAccountRepository.findById(accountId))
                .thenReturn(Optional.of(account));

        // when + then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> userAccountService.changePassword(accountId, command));
        assertEquals("Password must have at least 6 characters", exception.getMessage());
        assertEquals("OldPassword123", account.getPassword());
    }

    @Test
    void findById_accountExists_returnsDto() {
        // given
        UUID accountId = UUID.randomUUID();

        UserAccount account = new UserAccount(
                "adam.nowak@example.com",
                "Password123",
                Role.ADMIN
        );

        UserAccountDto expectedDto = new UserAccountDto(
                accountId,
                "adam.nowak@example.com",
                Role.ADMIN
        );
        when(userAccountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(userAccountMapper.toDto(account)).thenReturn(expectedDto);

        // when
        UserAccountDto result = userAccountService.findById(accountId);

        //then
        assertEquals(expectedDto, result);
    }

    @Test
    void findById_accountNotFound_throwsException() {
        // given
        UUID accountId = UUID.randomUUID();

        when(userAccountRepository.findById(accountId)).thenReturn(Optional.empty());

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> userAccountService.findById(accountId));
        assertEquals(MedicalClinicError.ACCOUNT_NOT_FOUND, exception.getError());
        assertEquals("Account with id " + accountId + " not found", exception.getMessage());
    }

    @Test
    void updateAccount_accountExists_updatesEmail() {
        // given
        UUID accountId = UUID.randomUUID();

        UserAccount account = new UserAccount(
                "adam.nowak@example.com",
                "Password123",
                Role.ADMIN
        );

        UserAccountUpdateCommand command = new UserAccountUpdateCommand(
                "adam.kowalski@example.com"
        );

        UserAccountDto expectedDto = new UserAccountDto(
                accountId,
                "adam.kowalski@example.com",
                Role.ADMIN
        );

        when(userAccountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(userAccountRepository.existsByEmail(command.email())).thenReturn(false);
        when(userAccountMapper.toDto(account)).thenReturn(expectedDto);

        // when
        UserAccountDto result = userAccountService.updateAccount(accountId, command);

        // then
        assertEquals(expectedDto, result);
        assertEquals(command.email(), account.getEmail());
    }

    @Test
    void updateAccount_accountNotFound_throwsException() {
        // given
        UUID accountId = UUID.randomUUID();

        UserAccountUpdateCommand command = new UserAccountUpdateCommand(
                "adam.kowalski@example.com"
        );
        when(userAccountRepository.findById(accountId)).thenReturn(Optional.empty());

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> userAccountService.updateAccount(accountId, command));
        assertEquals(MedicalClinicError.ACCOUNT_NOT_FOUND, exception.getError());
        assertEquals("Account with id " + accountId + " not found", exception.getMessage());
    }

    @Test
    void updateAccount_emailAlreadyExists_throwsException() {
        // given
        UUID accountId = UUID.randomUUID();

        UserAccount account = new UserAccount(
                "adam.nowak@example.com",
                "Password123",
                Role.ADMIN
        );

        UserAccountUpdateCommand command = new UserAccountUpdateCommand(
                "adam.kowalski@example.com"
        );
        when(userAccountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(userAccountRepository.existsByEmail(command.email())).thenReturn(true);

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> userAccountService.updateAccount(accountId, command));
        assertEquals(MedicalClinicError.ACCOUNT_ALREADY_EXIST, exception.getError());
        assertEquals("adam.nowak@example.com", account.getEmail());
    }

    @Test
    void deleteById_accountIdProvided_deletesAccount() {
        // given
        UUID accountId = UUID.randomUUID();

        //when
        userAccountService.deleteById(accountId);

        //then
        verify(userAccountRepository).deleteById(accountId);
    }
}