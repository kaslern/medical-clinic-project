package com.github.kaslern.medicalclinic.patient;

import com.github.kaslern.medicalclinic.account.Role;
import com.github.kaslern.medicalclinic.account.UserAccount;
import com.github.kaslern.medicalclinic.account.UserAccountRepository;
import com.github.kaslern.medicalclinic.exception.MedicalClinicError;
import com.github.kaslern.medicalclinic.exception.MedicalClinicException;
import com.github.kaslern.medicalclinic.patient.dto.PatientCreateCommand;
import com.github.kaslern.medicalclinic.patient.dto.PatientDto;
import com.github.kaslern.medicalclinic.patient.dto.PatientMapper;
import com.github.kaslern.medicalclinic.patient.dto.PatientUpdateCommand;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;
    @Mock
    private PatientMapper patientMapper;
    @Mock
    private UserAccountRepository userAccountRepository;
    @InjectMocks
    private PatientService patientService;

    @Test
    void add_newPatient_returnsDto() {
        // given
        PatientCreateCommand command = new PatientCreateCommand(
                "jan.kowalski@example.com",
                "Password123",
                "ABC123456",
                "Jan",
                "Kowalski",
                "123456789",
                LocalDate.of(1990, 5, 15)
        );
        UserAccount savedAccount = new UserAccount("jan.kowalski@example.com",
                "Password123", Role.PATIENT);
        Patient savedPatient = new Patient(savedAccount, "ABC123456",
                "Jan",
                "Kowalski",
                "123456789",
                LocalDate.of(1990, 5, 15));
        PatientDto savedDto = new PatientDto(
                UUID.randomUUID(),
                "jan.kowalski@example.com",
                "Jan",
                "Kowalski",
                "123456789", LocalDate.of(1990, 5, 15));
        when(userAccountRepository.existsByEmail("jan.kowalski@example.com")).thenReturn(false);
        when(patientMapper.toEntity(eq(command), any(UserAccount.class)))
                .thenReturn(savedPatient);
        when(patientMapper.toDto(savedPatient)).thenReturn(savedDto);
        when(patientRepository.save(savedPatient)).thenReturn(savedPatient);

        //when
        PatientDto result = patientService.addPatient(command);

        //then
        assertEquals(command.email(), result.email());
        verify(patientRepository).save(savedPatient);
    }

    @Test
    void add_emailAlreadyExists_throwsException() {
        //given
        PatientCreateCommand command = new PatientCreateCommand(
                "jan.kowalski@example.com",
                "Password123",
                "ABC123456",
                "Jan",
                "Kowalski",
                "123456789",
                LocalDate.of(1990, 5, 15)
        );
        when(userAccountRepository.existsByEmail(command.email())).thenReturn(true);

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> patientService.addPatient(command));
        assertEquals(MedicalClinicError.ACCOUNT_ALREADY_EXIST, exception.getError());
        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    void getAllPatients_twoPatientsExist_returnsBoth() {
        //given
        UserAccount account1 = new UserAccount(
                "jan.kowalski@example.com", "Password123", Role.PATIENT);

        UserAccount account2 = new UserAccount(
                "anna.nowak@example.com", "Password456", Role.PATIENT);

        Patient patient1 = new Patient(
                account1, "ABC123456", "Jan", "Kowalski",
                "123456789", LocalDate.of(1990, 5, 15));

        Patient patient2 = new Patient(
                account2, "XYZ654321", "Anna", "Nowak",
                "987654321", LocalDate.of(1985, 8, 22));

        PatientDto dto1 = new PatientDto(
                UUID.randomUUID(), "jan.kowalski@example.com",
                "Jan", "Kowalski", "123456789", LocalDate.of(1990, 5, 15));

        PatientDto dto2 = new PatientDto(
                UUID.randomUUID(), "anna.nowak@example.com",
                "Anna", "Nowak", "987654321", LocalDate.of(1985, 8, 22));

        when(patientRepository.findAll())
                .thenReturn(List.of(patient1, patient2));

        when(patientMapper.toDto(patient1)).thenReturn(dto1);
        when(patientMapper.toDto(patient2)).thenReturn(dto2);

        //when
        List<PatientDto> result = patientService.getAllPatients();

        //then
        assertEquals(List.of(dto1, dto2), result);
    }

    @Test
    void getAllPatients_noPatients_returnsEmptyList() {
        //given
        when(patientRepository.findAll()).thenReturn(List.of());
        //When
        List<PatientDto> result = patientService.getAllPatients();
        //then
        assertTrue(result.isEmpty());
    }

    @Test
    void findByEmail_patientExists_returnsDto() {
        //given
        UserAccount account1 = new UserAccount(
                "jan.kowalski@example.com", "Password123", Role.PATIENT);

        Patient patient1 = new Patient(
                account1, "ABC123456", "Jan", "Kowalski",
                "123456789", LocalDate.of(1990, 5, 15));

        PatientDto dto1 = new PatientDto(
                UUID.randomUUID(), "jan.kowalski@example.com",
                "Jan", "Kowalski", "123456789", LocalDate.of(1990, 5, 15));

        when(patientRepository.findByUserAccount_Email(account1.getEmail())).thenReturn(Optional.of(patient1));
        when(patientMapper.toDto(patient1)).thenReturn(dto1);

        //when
        PatientDto result = patientService.findByEmail(account1.getEmail());

        //then
        assertEquals(dto1, result);
    }

    @Test
    void findByEmail_patientNotFound_throwsException() {
        //given
        String email = "jan.kowalski@example.com";
        when(patientRepository.findByUserAccount_Email(email)).thenReturn(Optional.empty());
        //when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> patientService.findByEmail(email));
        assertEquals(MedicalClinicError.PATIENT_NOT_FOUND, exception.getError());
        assertEquals("patient with email jan.kowalski@example.com not found", exception.getMessage());
    }

    @Test
    void update_patientExists_returnsUpdatedDto() {
        //given
        String email = "jan.kowalski@example.com";

        UserAccount account = new UserAccount(
                email, "Password123", Role.PATIENT);

        Patient patient = new Patient(
                account,
                "ABC123456",
                "Jan",
                "Kowalski",
                "123456789",
                LocalDate.of(1990, 5, 15)
        );

        PatientUpdateCommand command = new PatientUpdateCommand(
                "Jan",
                "Nowak",
                "987654321",
                LocalDate.of(1990, 5, 15)
        );

        PatientDto updatedDto = new PatientDto(
                UUID.randomUUID(),
                email,
                "Jan",
                "Nowak",
                "987654321",
                LocalDate.of(1990, 5, 15)
        );
        when(patientRepository.findByUserAccount_Email(email)).thenReturn(Optional.of(patient));
        when(patientMapper.toDto(patient)).thenReturn(updatedDto);

        //when
        PatientDto result = patientService.update(email, command);

        //then
        assertEquals(updatedDto, result);
        verify(patientMapper).update(command, patient);
    }

    @Test
    void update_patientNotFound_throwsException() {
        // given
        String email = "jan.kowalski@example.com";

        PatientUpdateCommand command = new PatientUpdateCommand(
                "Jan",
                "Nowak",
                "987654321",
                LocalDate.of(1990, 5, 15)
        );
        when(patientRepository.findByUserAccount_Email(email)).thenReturn(Optional.empty());
        //when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> patientService.update(email, command));
        assertEquals(MedicalClinicError.PATIENT_NOT_FOUND, exception.getError());
        assertEquals("patient with email jan.kowalski@example.com not found", exception.getMessage());
    }

    @Test
    void deleteById_patientExists_deletesPatient() {
        // given
        UUID patientId = UUID.randomUUID();

        UserAccount account = new UserAccount(
                "jan.kowalski@example.com", "Password123", Role.PATIENT);

        Patient patient = new Patient(
                account,
                "ABC123456",
                "Jan",
                "Kowalski",
                "123456789",
                LocalDate.of(1990, 5, 15)
        );

        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));

        //when
        patientService.deleteById(patientId);

        //then
        verify(patientRepository).delete(patient);
    }

    @Test
    void deleteById_patientNotFound_doesNothing() {
        // given
        UUID patientId = UUID.randomUUID();

        when(patientRepository.findById(patientId)).thenReturn(Optional.empty());

        // when
        patientService.deleteById(patientId);

        // then
        verify(patientRepository, never()).delete(any());
    }
}