package com.github.kaslern.medicalclinic.doctor;

import com.github.kaslern.medicalclinic.account.Role;
import com.github.kaslern.medicalclinic.account.UserAccount;
import com.github.kaslern.medicalclinic.account.UserAccountRepository;
import com.github.kaslern.medicalclinic.doctor.dto.*;
import com.github.kaslern.medicalclinic.exception.MedicalClinicError;
import com.github.kaslern.medicalclinic.exception.MedicalClinicException;
import com.github.kaslern.medicalclinic.facility.Facility;
import com.github.kaslern.medicalclinic.facility.FacilityRepository;
import com.github.kaslern.medicalclinic.specialization.Specialization;
import com.github.kaslern.medicalclinic.specialization.SpecializationRepository;
import com.github.kaslern.medicalclinic.specialization.dto.SpecializationDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoctorServiceTest {

    @Mock
    private DoctorRepository doctorRepository;
    @Mock
    private DoctorMapper doctorMapper;
    @Mock
    private UserAccountRepository userAccountRepository;
    @Mock
    private SpecializationRepository specializationRepository;
    @Mock
    private FacilityRepository facilityRepository;
    @InjectMocks
    private DoctorService doctorService;

    @Test
    void addDoctor_newDoctor_returnsDto() {
        // given
        UUID doctorId = UUID.randomUUID();

        DoctorCreateCommand command = new DoctorCreateCommand(
                "jan.kowalski@example.com",
                "Password123",
                "Jan",
                "Kowalski",
                Set.of(1L, 2L)
        );

        UserAccount account = new UserAccount(
                command.email(), command.password(), Role.DOCTOR);

        Doctor doctor = new Doctor(account, "Jan", "Kowalski");
        Specialization specialization1 = new Specialization("Cardiology");
        Specialization specialization2 = new Specialization("Neurology");

        DoctorDto expectedDto = new DoctorDto(
                doctorId, command.email(), "Jan", "Kowalski",
                Set.of(new SpecializationDto(1L, "Cardiology"),
                        new SpecializationDto(2L, "Neurology")),
                Set.of()
        );

        when(userAccountRepository.existsByEmail(command.email())).thenReturn(false);
        when(specializationRepository.findAllById(command.specializationIds()))
                .thenReturn(List.of(specialization1, specialization2));
        when(doctorMapper.toEntity(eq(command), any(UserAccount.class))).thenReturn(doctor);
        when(doctorRepository.save(doctor)).thenReturn(doctor);
        when(doctorMapper.toDto(doctor)).thenReturn(expectedDto);

        // when
        DoctorDto result = doctorService.addDoctor(command);

        // then
        assertEquals(expectedDto, result);
        assertEquals(Set.of(specialization1, specialization2), doctor.getSpecializations());
        assertTrue(specialization1.getDoctors().contains(doctor));
        assertTrue(specialization2.getDoctors().contains(doctor));
        verify(doctorRepository).save(doctor);
    }

    @Test
    void addDoctor_emailAlreadyExists_throwsException() {
        // given
        DoctorCreateCommand command = new DoctorCreateCommand(
                "jan.kowalski@example.com", "Password123",
                "Jan", "Kowalski", Set.of(1L)
        );

        when(userAccountRepository.existsByEmail(command.email())).thenReturn(true);

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> doctorService.addDoctor(command));
        assertEquals(MedicalClinicError.ACCOUNT_ALREADY_EXIST, exception.getError());
        verify(doctorRepository, never()).save(any(Doctor.class));
    }

    @Test
    void addDoctor_specializationNotFound_throwsException() {
        // given
        DoctorCreateCommand command = new DoctorCreateCommand(
                "jan.kowalski@example.com", "Password123",
                "Jan", "Kowalski", Set.of(1L, 2L)
        );
        Specialization specialization = new Specialization("Cardiology");

        when(userAccountRepository.existsByEmail(command.email())).thenReturn(false);
        when(specializationRepository.findAllById(command.specializationIds()))
                .thenReturn(List.of(specialization));

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> doctorService.addDoctor(command));
        assertEquals(MedicalClinicError.SPECIALIZATION_NOT_FOUND, exception.getError());
        verify(doctorRepository, never()).save(any(Doctor.class));
    }

    @Test
    void addDoctor_passwordTooShort_throwsException() {
        // given
        DoctorCreateCommand command = new DoctorCreateCommand(
                "jan.kowalski@example.com", "abc",
                "Jan", "Kowalski", Set.of(1L)
        );
        Specialization specialization = new Specialization("Cardiology");

        when(userAccountRepository.existsByEmail(command.email())).thenReturn(false);
        when(specializationRepository.findAllById(command.specializationIds()))
                .thenReturn(List.of(specialization));

        // when + then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> doctorService.addDoctor(command));
        assertEquals("Password must have at least 6 characters", exception.getMessage());
        verify(doctorRepository, never()).save(any(Doctor.class));
    }

    @Test
    void addDoctor_passwordBlank_throwsException() {
        // given
        DoctorCreateCommand command = new DoctorCreateCommand(
                "jan.kowalski@example.com", "",
                "Jan", "Kowalski", Set.of(1L)
        );
        Specialization specialization = new Specialization("Cardiology");

        when(userAccountRepository.existsByEmail(command.email())).thenReturn(false);
        when(specializationRepository.findAllById(command.specializationIds()))
                .thenReturn(List.of(specialization));

        // when + then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> doctorService.addDoctor(command));
        assertEquals("Password can not be null or empty", exception.getMessage());
        verify(doctorRepository, never()).save(any(Doctor.class));
    }

    @Test
    void findAll_twoDoctorsExist_returnsBoth() {
        // given
        UserAccount account1 = new UserAccount(
                "jan.kowalski@example.com", "Password123", Role.DOCTOR);
        UserAccount account2 = new UserAccount(
                "anna.nowak@example.com", "Password456", Role.DOCTOR);

        Doctor doctor1 = new Doctor(account1, "Jan", "Kowalski");
        Doctor doctor2 = new Doctor(account2, "Anna", "Nowak");

        DoctorDto dto1 = new DoctorDto(
                UUID.randomUUID(), account1.getEmail(), "Jan", "Kowalski",
                Set.of(), Set.of());
        DoctorDto dto2 = new DoctorDto(
                UUID.randomUUID(), account2.getEmail(), "Anna", "Nowak",
                Set.of(), Set.of());

        when(doctorRepository.findAll()).thenReturn(List.of(doctor1, doctor2));
        when(doctorMapper.toDto(doctor1)).thenReturn(dto1);
        when(doctorMapper.toDto(doctor2)).thenReturn(dto2);

        // when
        List<DoctorDto> result = doctorService.findAll();

        // then
        assertEquals(List.of(dto1, dto2), result);
    }

    @Test
    void findAll_noDoctors_returnsEmptyList() {
        // given
        when(doctorRepository.findAll()).thenReturn(List.of());

        // when
        List<DoctorDto> result = doctorService.findAll();

        // then
        assertTrue(result.isEmpty());
    }

    @Test
    void findById_doctorExists_returnsDto() {
        // given
        UUID doctorId = UUID.randomUUID();

        UserAccount account = new UserAccount(
                "jan.kowalski@example.com", "Password123", Role.DOCTOR);
        Doctor doctor = new Doctor(account, "Jan", "Kowalski");

        DoctorDto expectedDto = new DoctorDto(
                doctorId, account.getEmail(), "Jan", "Kowalski",
                Set.of(), Set.of());

        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(doctorMapper.toDto(doctor)).thenReturn(expectedDto);

        // when
        DoctorDto result = doctorService.findById(doctorId);

        // then
        assertEquals(expectedDto, result);
    }

    @Test
    void findById_doctorNotFound_throwsException() {
        // given
        UUID doctorId = UUID.randomUUID();
        when(doctorRepository.findById(doctorId)).thenReturn(Optional.empty());

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> doctorService.findById(doctorId));
        assertEquals(MedicalClinicError.DOCTOR_NOT_FOUND, exception.getError());
        assertEquals("Doctor with id " + doctorId + " not found", exception.getMessage());
    }

    @Test
    void deleteById_doctorExists_deletesDoctor() {
        // given
        UUID doctorId = UUID.randomUUID();

        UserAccount account = new UserAccount(
                "jan.kowalski@example.com", "Password123", Role.DOCTOR);
        Doctor doctor = new Doctor(account, "Jan", "Kowalski");

        Facility facility1 = new Facility("44-200", "10", "Glowna", "Rybnik", "Centrum Medyczne");
        Facility facility2 = new Facility("40-001", "20", "Polna", "Katowice", "Przychodnia Zdrowie");
        facility1.addDoctor(doctor);
        facility2.addDoctor(doctor);

        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));

        // when
        doctorService.deleteById(doctorId);

        // then
        verify(doctorRepository).delete(doctor);
        assertTrue(doctor.getFacilities().isEmpty());
        assertFalse(facility1.getDoctors().contains(doctor));
        assertFalse(facility2.getDoctors().contains(doctor));
    }

    @Test
    void deleteById_doctorNotFound_throwsException() {
        // given
        UUID doctorId = UUID.randomUUID();
        when(doctorRepository.findById(doctorId)).thenReturn(Optional.empty());

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> doctorService.deleteById(doctorId));
        assertEquals(MedicalClinicError.DOCTOR_NOT_FOUND, exception.getError());
        verify(doctorRepository, never()).delete(any());
    }
}
