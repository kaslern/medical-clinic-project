package com.github.kaslern.medicalclinic.facility;

import com.github.kaslern.medicalclinic.account.Role;
import com.github.kaslern.medicalclinic.account.UserAccount;
import com.github.kaslern.medicalclinic.doctor.Doctor;
import com.github.kaslern.medicalclinic.doctor.DoctorRepository;
import com.github.kaslern.medicalclinic.exception.MedicalClinicError;
import com.github.kaslern.medicalclinic.exception.MedicalClinicException;
import com.github.kaslern.medicalclinic.facility.dto.*;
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
class FacilityServiceTest {

    @Mock
    private FacilityRepository facilityRepository;
    @Mock
    private FacilityMapper facilityMapper;
    @Mock
    private DoctorRepository doctorRepository;
    @InjectMocks
    private FacilityService facilityService;

    @Test
    void create_newFacility_returnsDto() {
        // given
        FacilityCreateCommand command = new FacilityCreateCommand(
                "Centrum Medyczne", "Rybnik", "Glowna", "10", "44-200");

        Facility facility = new Facility(
                "44-200", "10", "Glowna", "Rybnik", "Centrum Medyczne");

        FacilityDto expectedDto = new FacilityDto(
                1L, "Centrum Medyczne", "Rybnik", "Glowna", "10", "44-200");

        when(facilityRepository.existsByName(command.name())).thenReturn(false);
        when(facilityMapper.toEntity(command)).thenReturn(facility);
        when(facilityRepository.save(facility)).thenReturn(facility);
        when(facilityMapper.toDto(facility)).thenReturn(expectedDto);

        // when
        FacilityDto result = facilityService.create(command);

        // then
        assertEquals(expectedDto, result);
        verify(facilityRepository).save(facility);
    }

    @Test
    void create_facilityAlreadyExists_throwsException() {
        // given
        FacilityCreateCommand command = new FacilityCreateCommand(
                "Centrum Medyczne", "Rybnik", "Glowna", "10", "44-200");

        when(facilityRepository.existsByName(command.name())).thenReturn(true);

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> facilityService.create(command));
        assertEquals(MedicalClinicError.FACILITY_ALREADY_EXISTS, exception.getError());
        verify(facilityRepository, never()).save(any(Facility.class));
    }

    @Test
    void findAll_twoFacilitiesExist_returnsBoth() {
        // given
        Facility facility1 = new Facility(
                "44-200", "10", "Glowna", "Rybnik", "Centrum Medyczne");
        Facility facility2 = new Facility(
                "40-001", "20", "Polna", "Katowice", "Przychodnia Zdrowie");

        FacilityDto dto1 = new FacilityDto(
                1L, "Centrum Medyczne", "Rybnik", "Glowna", "10", "44-200");
        FacilityDto dto2 = new FacilityDto(
                2L, "Przychodnia Zdrowie", "Katowice", "Polna", "20", "40-001");

        when(facilityRepository.findAll()).thenReturn(List.of(facility1, facility2));
        when(facilityMapper.toDto(facility1)).thenReturn(dto1);
        when(facilityMapper.toDto(facility2)).thenReturn(dto2);

        // when
        List<FacilityDto> result = facilityService.findAll();

        // then
        assertEquals(List.of(dto1, dto2), result);
    }

    @Test
    void findAll_noFacilities_returnsEmptyList() {
        // given
        when(facilityRepository.findAll()).thenReturn(List.of());

        // when
        List<FacilityDto> result = facilityService.findAll();

        // then
        assertTrue(result.isEmpty());
    }

    @Test
    void findById_facilityExists_returnsDto() {
        // given
        Long facilityId = 1L;

        Facility facility = new Facility(
                "44-200", "10", "Glowna", "Rybnik", "Centrum Medyczne");

        FacilityDto expectedDto = new FacilityDto(
                facilityId, "Centrum Medyczne", "Rybnik", "Glowna", "10", "44-200");

        when(facilityRepository.findById(facilityId)).thenReturn(Optional.of(facility));
        when(facilityMapper.toDto(facility)).thenReturn(expectedDto);

        // when
        FacilityDto result = facilityService.findById(facilityId);

        // then
        assertEquals(expectedDto, result);
    }

    @Test
    void findById_facilityNotFound_throwsException() {
        // given
        Long facilityId = 1L;
        when(facilityRepository.findById(facilityId)).thenReturn(Optional.empty());

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> facilityService.findById(facilityId));
        assertEquals(MedicalClinicError.FACILITY_NOT_FOUND, exception.getError());
        assertEquals("Facility with id " + facilityId + " not found", exception.getMessage());
    }

    @Test
    void assignDoctor_facilityAndDoctorExist_assignsDoctor() {
        // given
        Long facilityId = 1L;
        UUID doctorId = UUID.randomUUID();

        Facility facility = new Facility(
                "44-200", "10", "Glowna", "Rybnik", "Centrum Medyczne");

        UserAccount account = new UserAccount(
                "jan.kowalski@example.com", "Password123", Role.DOCTOR);
        Doctor doctor = new Doctor(account, "Jan", "Kowalski");

        when(facilityRepository.findById(facilityId)).thenReturn(Optional.of(facility));
        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));

        // when
        facilityService.assignDoctor(facilityId, doctorId);

        // then
        assertTrue(facility.getDoctors().contains(doctor));
        assertTrue(doctor.getFacilities().contains(facility));
    }

    @Test
    void assignDoctor_facilityNotFound_throwsException() {
        // given
        Long facilityId = 1L;
        UUID doctorId = UUID.randomUUID();
        when(facilityRepository.findById(facilityId)).thenReturn(Optional.empty());

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> facilityService.assignDoctor(facilityId, doctorId));
        assertEquals(MedicalClinicError.FACILITY_NOT_FOUND, exception.getError());
        assertEquals("Facility with id " + facilityId + " not found", exception.getMessage());
    }

    @Test
    void assignDoctor_doctorNotFound_throwsException() {
        // given
        Long facilityId = 1L;
        UUID doctorId = UUID.randomUUID();

        Facility facility = new Facility(
                "44-200", "10", "Glowna", "Rybnik", "Centrum Medyczne");

        when(facilityRepository.findById(facilityId)).thenReturn(Optional.of(facility));
        when(doctorRepository.findById(doctorId)).thenReturn(Optional.empty());

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> facilityService.assignDoctor(facilityId, doctorId));
        assertEquals(MedicalClinicError.DOCTOR_NOT_FOUND, exception.getError());
        assertEquals("Doctor with id " + doctorId + " not found", exception.getMessage());
        assertTrue(facility.getDoctors().isEmpty());
    }
}
