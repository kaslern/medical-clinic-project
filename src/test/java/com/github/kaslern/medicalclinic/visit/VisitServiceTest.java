package com.github.kaslern.medicalclinic.visit;

import com.github.kaslern.medicalclinic.account.Role;
import com.github.kaslern.medicalclinic.account.UserAccount;
import com.github.kaslern.medicalclinic.doctor.Doctor;
import com.github.kaslern.medicalclinic.doctor.DoctorRepository;
import com.github.kaslern.medicalclinic.exception.MedicalClinicError;
import com.github.kaslern.medicalclinic.exception.MedicalClinicException;
import com.github.kaslern.medicalclinic.patient.Patient;
import com.github.kaslern.medicalclinic.patient.PatientRepository;
import com.github.kaslern.medicalclinic.visit.dto.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VisitServiceTest {

    @Mock
    private VisitRepository visitRepository;
    @Mock
    private PatientRepository patientRepository;
    @Mock
    private VisitMapper visitMapper;
    @Mock
    private DoctorRepository doctorRepository;
    @Mock
    private Clock clock;
    @InjectMocks
    private VisitService visitService;

    @Test
    void createVisit_validTime_returnsDto() {
        // given
        UUID doctorId = UUID.randomUUID();

        LocalDateTime startTime = LocalDateTime.of(2030, 1, 2, 9, 0);
        LocalDateTime endTime = LocalDateTime.of(2030, 1, 2, 9, 30);

        VisitCreateCommand command = new VisitCreateCommand(startTime, endTime, doctorId);

        UserAccount doctorAccount = new UserAccount(
                "jan.kowalski@example.com", "Password123", Role.DOCTOR);
        Doctor doctor = new Doctor(doctorAccount, "Jan", "Kowalski");

        Visit visit = new Visit(startTime, endTime, doctor);
        VisitDto expectedDto = new VisitDto(1L, startTime, endTime, null, doctorId);

        when(clock.instant()).thenReturn(Instant.parse("2030-01-01T08:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(visitRepository.existsByEndTimeGreaterThanAndStartTimeLessThanAndDoctorId(
                startTime, endTime, doctorId)).thenReturn(false);
        when(visitMapper.toEntity(command, doctor)).thenReturn(visit);
        when(visitRepository.save(visit)).thenReturn(visit);
        when(visitMapper.toDto(visit)).thenReturn(expectedDto);

        // when
        VisitDto result = visitService.createVisit(command);

        // then
        assertEquals(expectedDto, result);
        verify(visitRepository).save(visit);
    }

    @Test
    void createVisit_startTimeInPast_throwsException() {
        // given
        UUID doctorId = UUID.randomUUID();

        LocalDateTime startTime = LocalDateTime.of(2029, 12, 31, 9, 0);
        LocalDateTime endTime = LocalDateTime.of(2029, 12, 31, 9, 30);

        VisitCreateCommand command = new VisitCreateCommand(startTime, endTime, doctorId);

        when(clock.instant()).thenReturn(Instant.parse("2030-01-01T08:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> visitService.createVisit(command));
        assertEquals(MedicalClinicError.INVALID_VISIT_TIME, exception.getError());
        assertEquals("Visit time cannot be in the past", exception.getMessage());
        verify(visitRepository, never()).save(any(Visit.class));
    }

    @Test
    void createVisit_endTimeBeforeStartTime_throwsException() {
        // given
        UUID doctorId = UUID.randomUUID();

        LocalDateTime startTime = LocalDateTime.of(2030, 1, 2, 9, 30);
        LocalDateTime endTime = LocalDateTime.of(2030, 1, 2, 9, 0);

        VisitCreateCommand command = new VisitCreateCommand(startTime, endTime, doctorId);

        when(clock.instant()).thenReturn(Instant.parse("2030-01-01T08:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> visitService.createVisit(command));
        assertEquals(MedicalClinicError.INVALID_VISIT_TIME, exception.getError());
        assertEquals("Visit end time must be after start time", exception.getMessage());
        verify(visitRepository, never()).save(any(Visit.class));
    }

    @Test
    void createVisit_endTimeEqualsStartTime_throwsException() {
        // given
        UUID doctorId = UUID.randomUUID();

        LocalDateTime startTime = LocalDateTime.of(2030, 1, 2, 9, 0);
        LocalDateTime endTime = LocalDateTime.of(2030, 1, 2, 9, 0);

        VisitCreateCommand command = new VisitCreateCommand(startTime, endTime, doctorId);

        when(clock.instant()).thenReturn(Instant.parse("2030-01-01T08:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> visitService.createVisit(command));
        assertEquals(MedicalClinicError.INVALID_VISIT_TIME, exception.getError());
        assertEquals("Visit end time must be after start time", exception.getMessage());
        verify(visitRepository, never()).save(any(Visit.class));
    }

    @Test
    void createVisit_startTimeNotOnFullQuarter_throwsException() {
        // given
        UUID doctorId = UUID.randomUUID();

        LocalDateTime startTime = LocalDateTime.of(2030, 1, 2, 9, 5);
        LocalDateTime endTime = LocalDateTime.of(2030, 1, 2, 9, 30);

        VisitCreateCommand command = new VisitCreateCommand(startTime, endTime, doctorId);

        when(clock.instant()).thenReturn(Instant.parse("2030-01-01T08:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> visitService.createVisit(command));
        assertEquals(MedicalClinicError.INVALID_VISIT_TIME, exception.getError());
        assertEquals("Visit start and end times must be on a full quarter-hour (00, 15, 30, 45)", exception.getMessage());
        verify(visitRepository, never()).save(any(Visit.class));
    }

    @Test
    void createVisit_endTimeNotOnFullQuarter_throwsException() {
        // given
        UUID doctorId = UUID.randomUUID();

        LocalDateTime startTime = LocalDateTime.of(2030, 1, 2, 9, 0);
        LocalDateTime endTime = LocalDateTime.of(2030, 1, 2, 9, 35);

        VisitCreateCommand command = new VisitCreateCommand(startTime, endTime, doctorId);

        when(clock.instant()).thenReturn(Instant.parse("2030-01-01T08:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> visitService.createVisit(command));
        assertEquals(MedicalClinicError.INVALID_VISIT_TIME, exception.getError());
        assertEquals("Visit start and end times must be on a full quarter-hour (00, 15, 30, 45)", exception.getMessage());
        verify(visitRepository, never()).save(any(Visit.class));
    }

    @Test
    void createVisit_startTimeContainsSeconds_throwsException() {
        // given
        UUID doctorId = UUID.randomUUID();

        LocalDateTime startTime = LocalDateTime.of(2030, 1, 2, 9, 0, 1);
        LocalDateTime endTime = LocalDateTime.of(2030, 1, 2, 9, 30);

        VisitCreateCommand command = new VisitCreateCommand(startTime, endTime, doctorId);

        when(clock.instant()).thenReturn(Instant.parse("2030-01-01T08:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> visitService.createVisit(command));
        assertEquals(MedicalClinicError.INVALID_VISIT_TIME, exception.getError());
        assertEquals("Visit start and end times must be on a full quarter-hour (00, 15, 30, 45)", exception.getMessage());
        verify(visitRepository, never()).save(any(Visit.class));
    }

    @Test
    void createVisit_endTimeContainsNanos_throwsException() {
        // given
        UUID doctorId = UUID.randomUUID();

        LocalDateTime startTime = LocalDateTime.of(2030, 1, 2, 9, 0);
        LocalDateTime endTime = LocalDateTime.of(2030, 1, 2, 9, 30, 0, 1);

        VisitCreateCommand command = new VisitCreateCommand(startTime, endTime, doctorId);

        when(clock.instant()).thenReturn(Instant.parse("2030-01-01T08:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> visitService.createVisit(command));
        assertEquals(MedicalClinicError.INVALID_VISIT_TIME, exception.getError());
        assertEquals("Visit start and end times must be on a full quarter-hour (00, 15, 30, 45)", exception.getMessage());
        verify(visitRepository, never()).save(any(Visit.class));
    }

    @Test
    void createVisit_doctorNotFound_throwsException() {
        // given
        UUID doctorId = UUID.randomUUID();

        LocalDateTime startTime = LocalDateTime.of(2030, 1, 2, 9, 0);
        LocalDateTime endTime = LocalDateTime.of(2030, 1, 2, 9, 30);

        VisitCreateCommand command = new VisitCreateCommand(startTime, endTime, doctorId);

        when(clock.instant()).thenReturn(Instant.parse("2030-01-01T08:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        when(doctorRepository.findById(doctorId)).thenReturn(Optional.empty());

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> visitService.createVisit(command));
        assertEquals(MedicalClinicError.DOCTOR_NOT_FOUND, exception.getError());
        assertEquals("Doctor with id " + doctorId + " not found", exception.getMessage());
        verify(visitRepository, never()).save(any(Visit.class));
    }

    @Test
    void createVisit_timeOverlap_throwsException() {
        // given
        UUID doctorId = UUID.randomUUID();

        LocalDateTime startTime = LocalDateTime.of(2030, 1, 2, 9, 0);
        LocalDateTime endTime = LocalDateTime.of(2030, 1, 2, 9, 30);

        VisitCreateCommand command = new VisitCreateCommand(startTime, endTime, doctorId);

        UserAccount doctorAccount = new UserAccount(
                "jan.kowalski@example.com", "Password123", Role.DOCTOR);
        Doctor doctor = new Doctor(doctorAccount, "Jan", "Kowalski");

        when(clock.instant()).thenReturn(Instant.parse("2030-01-01T08:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(visitRepository.existsByEndTimeGreaterThanAndStartTimeLessThanAndDoctorId(
                startTime, endTime, doctorId)).thenReturn(true);

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> visitService.createVisit(command));
        assertEquals(MedicalClinicError.VISIT_TIME_OVERLAP, exception.getError());
        assertEquals("Visit time overlaps with an existing visit", exception.getMessage());
        verify(visitRepository, never()).save(any(Visit.class));
    }

    @Test
    void bookVisit_availableVisit_assignsPatient() {
        // given
        Long visitId = 1L;
        UUID patientId = UUID.randomUUID();

        UUID doctorId = UUID.randomUUID();

        LocalDateTime startTime = LocalDateTime.of(2030, 1, 2, 9, 0);
        LocalDateTime endTime = LocalDateTime.of(2030, 1, 2, 9, 30);

        UserAccount doctorAccount = new UserAccount(
                "jan.kowalski@example.com", "Password123", Role.DOCTOR);
        Doctor doctor = new Doctor(doctorAccount, "Jan", "Kowalski");

        UserAccount patientAccount = new UserAccount(
                "anna.nowak@example.com", "Password456", Role.PATIENT);
        Patient patient = new Patient(patientAccount, "ABC123456", "Anna", "Nowak",
                "123456789", LocalDate.of(1990, 5, 15));

        Visit visit = new Visit(startTime, endTime, doctor);
        VisitDto expectedDto = new VisitDto(visitId, startTime, endTime, patientId, doctorId);

        when(clock.instant()).thenReturn(Instant.parse("2030-01-01T08:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        when(visitRepository.findById(visitId)).thenReturn(Optional.of(visit));
        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));

        when(visitMapper.toDto(visit)).thenReturn(expectedDto);

        // when
        VisitDto result = visitService.bookVisit(visitId, patientId);

        // then
        assertEquals(expectedDto, result);
        assertEquals(patient, visit.getPatient());
    }

    @Test
    void bookVisit_visitNotFound_throwsException() {
        // given
        Long visitId = 1L;
        UUID patientId = UUID.randomUUID();

        when(visitRepository.findById(visitId)).thenReturn(Optional.empty());

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> visitService.bookVisit(visitId, patientId));
        assertEquals(MedicalClinicError.VISIT_NOT_FOUND, exception.getError());
        assertEquals("Visit with id " + visitId + " not found", exception.getMessage());
        verifyNoInteractions(patientRepository);
    }

    @Test
    void bookVisit_patientNotFound_throwsException() {
        // given
        Long visitId = 1L;
        UUID patientId = UUID.randomUUID();

        LocalDateTime startTime = LocalDateTime.of(2030, 1, 2, 9, 0);
        LocalDateTime endTime = LocalDateTime.of(2030, 1, 2, 9, 30);

        UserAccount doctorAccount = new UserAccount(
                "jan.kowalski@example.com", "Password123", Role.DOCTOR);
        Doctor doctor = new Doctor(doctorAccount, "Jan", "Kowalski");

        Visit visit = new Visit(startTime, endTime, doctor);

        when(visitRepository.findById(visitId)).thenReturn(Optional.of(visit));
        when(patientRepository.findById(patientId)).thenReturn(Optional.empty());

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> visitService.bookVisit(visitId, patientId));
        assertEquals(MedicalClinicError.PATIENT_NOT_FOUND, exception.getError());
        assertEquals("Patient with id " + patientId + " not found", exception.getMessage());
        assertNull(visit.getPatient());
    }

    @Test
    void bookVisit_visitInPast_throwsException() {
        // given
        Long visitId = 1L;
        UUID patientId = UUID.randomUUID();

        LocalDateTime startTime = LocalDateTime.of(2029, 12, 31, 9, 0);
        LocalDateTime endTime = LocalDateTime.of(2029, 12, 31, 9, 30);

        UserAccount doctorAccount = new UserAccount(
                "jan.kowalski@example.com", "Password123", Role.DOCTOR);
        Doctor doctor = new Doctor(doctorAccount, "Jan", "Kowalski");

        UserAccount patientAccount = new UserAccount(
                "anna.nowak@example.com", "Password456", Role.PATIENT);
        Patient patient = new Patient(patientAccount, "ABC123456", "Anna", "Nowak",
                "123456789", LocalDate.of(1990, 5, 15));

        Visit visit = new Visit(startTime, endTime, doctor);

        when(clock.instant()).thenReturn(Instant.parse("2030-01-01T08:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        when(visitRepository.findById(visitId)).thenReturn(Optional.of(visit));
        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> visitService.bookVisit(visitId, patientId));
        assertEquals(MedicalClinicError.INVALID_VISIT_TIME, exception.getError());
        assertEquals("Visit time cannot be in the past", exception.getMessage());
        assertNull(visit.getPatient());
    }

    @Test
    void bookVisit_visitAlreadyBooked_throwsException() {
        // given
        Long visitId = 1L;
        UUID patientId = UUID.randomUUID();

        LocalDateTime startTime = LocalDateTime.of(2030, 1, 2, 9, 0);
        LocalDateTime endTime = LocalDateTime.of(2030, 1, 2, 9, 30);

        UserAccount doctorAccount = new UserAccount(
                "jan.kowalski@example.com", "Password123", Role.DOCTOR);
        Doctor doctor = new Doctor(doctorAccount, "Jan", "Kowalski");

        UserAccount patientAccount = new UserAccount(
                "anna.nowak@example.com", "Password456", Role.PATIENT);
        Patient patient = new Patient(patientAccount, "ABC123456", "Anna", "Nowak",
                "123456789", LocalDate.of(1990, 5, 15));

        UserAccount patientAccount2 = new UserAccount(
                "adam.nowak@example.com", "Password789", Role.PATIENT);
        Patient patient2 = new Patient(patientAccount2, "XYZ654321", "Adam", "Nowak",
                "987654321", LocalDate.of(1985, 8, 22));

        Visit visit = new Visit(startTime, endTime, doctor);
        visit.book(patient2);

        when(clock.instant()).thenReturn(Instant.parse("2030-01-01T08:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        when(visitRepository.findById(visitId)).thenReturn(Optional.of(visit));
        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> visitService.bookVisit(visitId, patientId));
        assertEquals(MedicalClinicError.VISIT_ALREADY_BOOKED, exception.getError());
        assertEquals("Visit already booked", exception.getMessage());
        assertEquals(patient2, visit.getPatient());
    }

    @Test
    void transferVisits_twoVisitsExist_transfersBoth() {
        // given
        UUID sourceDoctorId = UUID.randomUUID();
        UUID targetDoctorId = UUID.randomUUID();

        LocalDate date = LocalDate.of(2030, 1, 2);
        VisitTransferCommand command = new VisitTransferCommand(sourceDoctorId, targetDoctorId, date);

        LocalDateTime from = date.atStartOfDay();
        LocalDateTime to = date.plusDays(1).atStartOfDay();

        UserAccount sourceAccount = new UserAccount(
                "jan.kowalski@example.com", "Password123", Role.DOCTOR);
        UserAccount targetAccount = new UserAccount(
                "anna.nowak@example.com", "Password456", Role.DOCTOR);

        Doctor sourceDoctor = new Doctor(sourceAccount, "Jan", "Kowalski");
        Doctor targetDoctor = new Doctor(targetAccount, "Anna", "Nowak");

        ReflectionTestUtils.setField(sourceDoctor, "id", sourceDoctorId);
        ReflectionTestUtils.setField(targetDoctor, "id", targetDoctorId);

        UserAccount patientAccount = new UserAccount(
                "anna.nowak@example.com", "Password456", Role.PATIENT);
        Patient patient = new Patient(patientAccount, "ABC123456", "Anna", "Nowak",
                "123456789", LocalDate.of(1990, 5, 15));

        Visit visit1 = new Visit(date.atTime(9, 0), date.atTime(9, 30), sourceDoctor);
        Visit visit2 = new Visit(date.atTime(9, 30), date.atTime(10, 0), sourceDoctor);
        visit1.book(patient);

        when(clock.instant()).thenReturn(Instant.parse("2030-01-01T08:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        when(doctorRepository.findById(sourceDoctorId)).thenReturn(Optional.of(sourceDoctor));
        when(doctorRepository.findById(targetDoctorId)).thenReturn(Optional.of(targetDoctor));

        when(visitRepository.findAllByDoctorIdAndStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTimeAsc(
                sourceDoctorId, from, to)).thenReturn(List.of(visit1, visit2));

        when(visitRepository.existsByEndTimeGreaterThanAndStartTimeLessThanAndDoctorId(
                visit1.getStartTime(), visit1.getEndTime(), targetDoctorId)).thenReturn(false);
        when(visitRepository.existsByEndTimeGreaterThanAndStartTimeLessThanAndDoctorId(
                visit2.getStartTime(), visit2.getEndTime(), targetDoctorId)).thenReturn(false);

        // when
        visitService.transferVisits(command);

        // then
        assertEquals(targetDoctor, visit1.getDoctor());
        assertEquals(targetDoctor, visit2.getDoctor());
        assertEquals(patient, visit1.getPatient());
        assertNull(visit2.getPatient());
        assertEquals(date.atTime(9, 0), visit1.getStartTime());
        assertEquals(date.atTime(9, 30), visit1.getEndTime());
        assertEquals(date.atTime(9, 30), visit2.getStartTime());
        assertEquals(date.atTime(10, 0), visit2.getEndTime());
    }

    @Test
    void transferVisits_today_transfersFutureVisits() {
        // given
        UUID sourceDoctorId = UUID.randomUUID();
        UUID targetDoctorId = UUID.randomUUID();

        LocalDate date = LocalDate.of(2030, 1, 1);
        VisitTransferCommand command = new VisitTransferCommand(sourceDoctorId, targetDoctorId, date);

        LocalDateTime from = date.atTime(8, 0);
        LocalDateTime to = date.plusDays(1).atStartOfDay();

        UserAccount sourceAccount = new UserAccount(
                "jan.kowalski@example.com", "Password123", Role.DOCTOR);
        UserAccount targetAccount = new UserAccount(
                "anna.nowak@example.com", "Password456", Role.DOCTOR);

        Doctor sourceDoctor = new Doctor(sourceAccount, "Jan", "Kowalski");
        Doctor targetDoctor = new Doctor(targetAccount, "Anna", "Nowak");

        ReflectionTestUtils.setField(sourceDoctor, "id", sourceDoctorId);
        ReflectionTestUtils.setField(targetDoctor, "id", targetDoctorId);

        Visit visit = new Visit(date.atTime(9, 0), date.atTime(9, 30), sourceDoctor);

        when(clock.instant()).thenReturn(Instant.parse("2030-01-01T08:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        when(doctorRepository.findById(sourceDoctorId)).thenReturn(Optional.of(sourceDoctor));
        when(doctorRepository.findById(targetDoctorId)).thenReturn(Optional.of(targetDoctor));

        when(visitRepository.findAllByDoctorIdAndStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTimeAsc(
                sourceDoctorId, from, to)).thenReturn(List.of(visit));

        when(visitRepository.existsByEndTimeGreaterThanAndStartTimeLessThanAndDoctorId(
                visit.getStartTime(), visit.getEndTime(), targetDoctorId)).thenReturn(false);

        // when
        visitService.transferVisits(command);

        // then
        assertEquals(targetDoctor, visit.getDoctor());
        verify(visitRepository).findAllByDoctorIdAndStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTimeAsc(
                sourceDoctorId, from, to);
    }

    @Test
    void transferVisits_noVisits_doesNothing() {
        // given
        UUID sourceDoctorId = UUID.randomUUID();
        UUID targetDoctorId = UUID.randomUUID();

        LocalDate date = LocalDate.of(2030, 1, 2);
        VisitTransferCommand command = new VisitTransferCommand(sourceDoctorId, targetDoctorId, date);

        LocalDateTime from = date.atStartOfDay();
        LocalDateTime to = date.plusDays(1).atStartOfDay();

        UserAccount sourceAccount = new UserAccount(
                "jan.kowalski@example.com", "Password123", Role.DOCTOR);
        UserAccount targetAccount = new UserAccount(
                "anna.nowak@example.com", "Password456", Role.DOCTOR);

        Doctor sourceDoctor = new Doctor(sourceAccount, "Jan", "Kowalski");
        Doctor targetDoctor = new Doctor(targetAccount, "Anna", "Nowak");

        ReflectionTestUtils.setField(sourceDoctor, "id", sourceDoctorId);
        ReflectionTestUtils.setField(targetDoctor, "id", targetDoctorId);

        when(clock.instant()).thenReturn(Instant.parse("2030-01-01T08:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        when(doctorRepository.findById(sourceDoctorId)).thenReturn(Optional.of(sourceDoctor));
        when(doctorRepository.findById(targetDoctorId)).thenReturn(Optional.of(targetDoctor));

        when(visitRepository.findAllByDoctorIdAndStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTimeAsc(
                sourceDoctorId, from, to)).thenReturn(List.of());

        // when
        visitService.transferVisits(command);

        // then
        verify(visitRepository, never()).existsByEndTimeGreaterThanAndStartTimeLessThanAndDoctorId(
                any(), any(), any());
    }

    @Test
    void transferVisits_sameDoctorId_throwsException() {
        // given
        UUID doctorId = UUID.randomUUID();

        VisitTransferCommand command = new VisitTransferCommand(doctorId, doctorId, LocalDate.of(2030, 1, 2));

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> visitService.transferVisits(command));
        assertEquals(MedicalClinicError.WRONG_DOCTOR_ID, exception.getError());
        assertEquals("Source and target doctors must be different", exception.getMessage());
        verifyNoInteractions(doctorRepository, visitRepository);
    }

    @Test
    void transferVisits_sourceDoctorNotFound_throwsException() {
        // given
        UUID sourceDoctorId = UUID.randomUUID();
        UUID targetDoctorId = UUID.randomUUID();

        LocalDate date = LocalDate.of(2030, 1, 2);
        VisitTransferCommand command = new VisitTransferCommand(sourceDoctorId, targetDoctorId, date);

        when(doctorRepository.findById(sourceDoctorId)).thenReturn(Optional.empty());

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> visitService.transferVisits(command));
        assertEquals(MedicalClinicError.DOCTOR_NOT_FOUND, exception.getError());
        assertEquals("Source doctor not found", exception.getMessage());
    }

    @Test
    void transferVisits_targetDoctorNotFound_throwsException() {
        // given
        UUID sourceDoctorId = UUID.randomUUID();
        UUID targetDoctorId = UUID.randomUUID();

        LocalDate date = LocalDate.of(2030, 1, 2);
        VisitTransferCommand command = new VisitTransferCommand(sourceDoctorId, targetDoctorId, date);

        UserAccount sourceAccount = new UserAccount(
                "jan.kowalski@example.com", "Password123", Role.DOCTOR);
        Doctor sourceDoctor = new Doctor(sourceAccount, "Jan", "Kowalski");

        when(doctorRepository.findById(sourceDoctorId)).thenReturn(Optional.of(sourceDoctor));
        when(doctorRepository.findById(targetDoctorId)).thenReturn(Optional.empty());

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> visitService.transferVisits(command));
        assertEquals(MedicalClinicError.DOCTOR_NOT_FOUND, exception.getError());
        assertEquals("Target doctor not found", exception.getMessage());
    }

    @Test
    void transferVisits_dateInPast_throwsException() {
        // given
        UUID sourceDoctorId = UUID.randomUUID();
        UUID targetDoctorId = UUID.randomUUID();

        LocalDate date = LocalDate.of(2029, 12, 31);
        VisitTransferCommand command = new VisitTransferCommand(sourceDoctorId, targetDoctorId, date);

        UserAccount sourceAccount = new UserAccount(
                "jan.kowalski@example.com", "Password123", Role.DOCTOR);
        UserAccount targetAccount = new UserAccount(
                "anna.nowak@example.com", "Password456", Role.DOCTOR);

        Doctor sourceDoctor = new Doctor(sourceAccount, "Jan", "Kowalski");
        Doctor targetDoctor = new Doctor(targetAccount, "Anna", "Nowak");

        when(clock.instant()).thenReturn(Instant.parse("2030-01-01T08:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        when(doctorRepository.findById(sourceDoctorId)).thenReturn(Optional.of(sourceDoctor));
        when(doctorRepository.findById(targetDoctorId)).thenReturn(Optional.of(targetDoctor));

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> visitService.transferVisits(command));
        assertEquals(MedicalClinicError.INVALID_VISIT_TIME, exception.getError());
        assertEquals("Cannot transfer visits from the past", exception.getMessage());
    }

    @Test
    void transferVisits_timeOverlap_throwsException() {
        // given
        UUID sourceDoctorId = UUID.randomUUID();
        UUID targetDoctorId = UUID.randomUUID();

        LocalDate date = LocalDate.of(2030, 1, 2);
        VisitTransferCommand command = new VisitTransferCommand(sourceDoctorId, targetDoctorId, date);

        LocalDateTime from = date.atStartOfDay();
        LocalDateTime to = date.plusDays(1).atStartOfDay();

        UserAccount sourceAccount = new UserAccount(
                "jan.kowalski@example.com", "Password123", Role.DOCTOR);
        UserAccount targetAccount = new UserAccount(
                "anna.nowak@example.com", "Password456", Role.DOCTOR);

        Doctor sourceDoctor = new Doctor(sourceAccount, "Jan", "Kowalski");
        Doctor targetDoctor = new Doctor(targetAccount, "Anna", "Nowak");

        ReflectionTestUtils.setField(sourceDoctor, "id", sourceDoctorId);
        ReflectionTestUtils.setField(targetDoctor, "id", targetDoctorId);

        Visit visit = new Visit(date.atTime(9, 0), date.atTime(9, 30), sourceDoctor);

        when(clock.instant()).thenReturn(Instant.parse("2030-01-01T08:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        when(doctorRepository.findById(sourceDoctorId)).thenReturn(Optional.of(sourceDoctor));
        when(doctorRepository.findById(targetDoctorId)).thenReturn(Optional.of(targetDoctor));

        when(visitRepository.findAllByDoctorIdAndStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTimeAsc(
                sourceDoctorId, from, to)).thenReturn(List.of(visit));

        when(visitRepository.existsByEndTimeGreaterThanAndStartTimeLessThanAndDoctorId(
                visit.getStartTime(), visit.getEndTime(), targetDoctorId)).thenReturn(true);

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> visitService.transferVisits(command));
        assertEquals(MedicalClinicError.VISIT_TIME_OVERLAP, exception.getError());
        assertEquals("Visit time overlaps with an existing visit", exception.getMessage());
        assertEquals(sourceDoctor, visit.getDoctor());
    }

    @Test
    void getPatientVisits_twoVisitsExist_returnsBoth() {
        // given
        UUID patientId = UUID.randomUUID();
        UUID doctorId = UUID.randomUUID();

        UserAccount doctorAccount = new UserAccount(
                "jan.kowalski@example.com", "Password123", Role.DOCTOR);
        Doctor doctor = new Doctor(doctorAccount, "Jan", "Kowalski");

        UserAccount patientAccount = new UserAccount(
                "anna.nowak@example.com", "Password456", Role.PATIENT);
        Patient patient = new Patient(patientAccount, "ABC123456", "Anna", "Nowak",
                "123456789", LocalDate.of(1990, 5, 15));

        LocalDate date = LocalDate.of(2030, 1, 2);

        Visit visit1 = new Visit(date.atTime(9, 0), date.atTime(9, 30), doctor);
        Visit visit2 = new Visit(date.atTime(9, 30), date.atTime(10, 0), doctor);
        visit1.book(patient);
        visit2.book(patient);

        VisitDto dto1 = new VisitDto(1L, visit1.getStartTime(), visit1.getEndTime(), patientId, doctorId);
        VisitDto dto2 = new VisitDto(2L, visit2.getStartTime(), visit2.getEndTime(), patientId, doctorId);

        when(visitRepository.findAllByPatientId(patientId)).thenReturn(List.of(visit1, visit2));
        when(visitMapper.toDto(visit1)).thenReturn(dto1);
        when(visitMapper.toDto(visit2)).thenReturn(dto2);

        // when
        List<VisitDto> result = visitService.getPatientVisits(patientId);

        // then
        assertEquals(List.of(dto1, dto2), result);
    }

    @Test
    void getPatientVisits_noVisits_returnsEmptyList() {
        // given
        UUID patientId = UUID.randomUUID();

        when(visitRepository.findAllByPatientId(patientId)).thenReturn(List.of());

        // when
        List<VisitDto> result = visitService.getPatientVisits(patientId);

        // then
        assertTrue(result.isEmpty());
    }

    @Test
    void getAvailableVisits_twoVisitsExist_returnsBoth() {
        // given
        UUID doctorId = UUID.randomUUID();

        UserAccount doctorAccount = new UserAccount(
                "jan.kowalski@example.com", "Password123", Role.DOCTOR);
        Doctor doctor = new Doctor(doctorAccount, "Jan", "Kowalski");

        LocalDateTime now = LocalDateTime.of(2030, 1, 1, 8, 0);
        LocalDate date = LocalDate.of(2030, 1, 2);

        Visit visit1 = new Visit(date.atTime(9, 0), date.atTime(9, 30), doctor);
        Visit visit2 = new Visit(date.atTime(9, 30), date.atTime(10, 0), doctor);

        VisitDto dto1 = new VisitDto(1L, visit1.getStartTime(), visit1.getEndTime(), null, doctorId);
        VisitDto dto2 = new VisitDto(2L, visit2.getStartTime(), visit2.getEndTime(), null, doctorId);

        when(clock.instant()).thenReturn(Instant.parse("2030-01-01T08:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        when(visitRepository.findAllByPatientIsNullAndStartTimeGreaterThanEqual(now))
                .thenReturn(List.of(visit1, visit2));
        when(visitMapper.toDto(visit1)).thenReturn(dto1);
        when(visitMapper.toDto(visit2)).thenReturn(dto2);

        // when
        List<VisitDto> result = visitService.getAvailableVisits();

        // then
        assertEquals(List.of(dto1, dto2), result);
    }

    @Test
    void getAvailableVisits_noVisits_returnsEmptyList() {
        // given
        LocalDateTime now = LocalDateTime.of(2030, 1, 1, 8, 0);

        when(clock.instant()).thenReturn(Instant.parse("2030-01-01T08:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        when(visitRepository.findAllByPatientIsNullAndStartTimeGreaterThanEqual(now)).thenReturn(List.of());

        // when
        List<VisitDto> result = visitService.getAvailableVisits();

        // then
        assertTrue(result.isEmpty());
    }

    @Test
    void getVisitById_visitExists_returnsDto() {
        // given
        Long visitId = 1L;
        UUID doctorId = UUID.randomUUID();

        LocalDateTime startTime = LocalDateTime.of(2030, 1, 2, 9, 0);
        LocalDateTime endTime = LocalDateTime.of(2030, 1, 2, 9, 30);

        UserAccount doctorAccount = new UserAccount(
                "jan.kowalski@example.com", "Password123", Role.DOCTOR);
        Doctor doctor = new Doctor(doctorAccount, "Jan", "Kowalski");

        Visit visit = new Visit(startTime, endTime, doctor);
        VisitDto expectedDto = new VisitDto(visitId, startTime, endTime, null, doctorId);

        when(visitRepository.findById(visitId)).thenReturn(Optional.of(visit));
        when(visitMapper.toDto(visit)).thenReturn(expectedDto);

        // when
        VisitDto result = visitService.getVisitById(visitId);

        // then
        assertEquals(expectedDto, result);
    }

    @Test
    void getVisitById_visitNotFound_throwsException() {
        // given
        Long visitId = 1L;

        when(visitRepository.findById(visitId)).thenReturn(Optional.empty());

        // when + then
        MedicalClinicException exception = assertThrows(MedicalClinicException.class,
                () -> visitService.getVisitById(visitId));
        assertEquals(MedicalClinicError.VISIT_NOT_FOUND, exception.getError());
        assertEquals("Visit with id " + visitId + " not found", exception.getMessage());
    }
}
