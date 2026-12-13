package com.github.kaslern.medicalclinic.visit;

import com.github.kaslern.medicalclinic.doctor.Doctor;
import com.github.kaslern.medicalclinic.doctor.DoctorRepository;
import com.github.kaslern.medicalclinic.exception.MedicalClinicError;
import com.github.kaslern.medicalclinic.exception.MedicalClinicException;
import com.github.kaslern.medicalclinic.patient.Patient;
import com.github.kaslern.medicalclinic.patient.PatientRepository;
import com.github.kaslern.medicalclinic.visit.dto.VisitCreateCommand;
import com.github.kaslern.medicalclinic.visit.dto.VisitDto;
import com.github.kaslern.medicalclinic.visit.dto.VisitMapper;
import com.github.kaslern.medicalclinic.visit.dto.VisitTransferCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VisitService {

    private final VisitRepository visitRepository;
    private final PatientRepository patientRepository;
    private final VisitMapper visitMapper;
    private final DoctorRepository doctorRepository;
    private final Clock clock;

    @Transactional
    public VisitDto createVisit(VisitCreateCommand command) {
        validateVisitTime(command.startTime(), command.endTime());
        Doctor doctor = doctorRepository.findById(command.doctorId())
                .orElseThrow(() -> new MedicalClinicException(MedicalClinicError.DOCTOR_NOT_FOUND,
                        "Doctor with id " + command.doctorId() + " not found"));
        validateVisitOverlap(command.startTime(), command.endTime(), command.doctorId());
        Visit visit = visitMapper.toEntity(command, doctor);
        return visitMapper.toDto(visitRepository.save(visit));
    }

    @Transactional
    public VisitDto bookVisit(Long visitId, UUID patientId) {
        Visit visit = findVisitOrThrow(visitId);
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new MedicalClinicException(MedicalClinicError.PATIENT_NOT_FOUND,
                        "Patient with id " + patientId + " not found"));
        validateVisitNotInPast(visit.getStartTime());
        validateVisitAvailability(visit);
        visit.book(patient);
        return visitMapper.toDto(visit);
    }

    @Transactional
    public void transferVisits(VisitTransferCommand command) {

        if (command.sourceDoctorId().equals(command.targetDoctorId())) {
            throw new MedicalClinicException(
                    MedicalClinicError.WRONG_DOCTOR_ID,
                    "Source and target doctors must be different"
            );
        }

        Doctor sourceDoctor = doctorRepository.findById(command.sourceDoctorId())
                .orElseThrow(() -> new MedicalClinicException(
                        MedicalClinicError.DOCTOR_NOT_FOUND,
                        "Source doctor not found"
                ));

        Doctor targetDoctor = doctorRepository.findById(command.targetDoctorId())
                .orElseThrow(() -> new MedicalClinicException(
                        MedicalClinicError.DOCTOR_NOT_FOUND,
                        "Target doctor not found"
                ));

        LocalDate targetDate = command.date();
        LocalDateTime now = LocalDateTime.now(clock);

        if (targetDate.isBefore(now.toLocalDate())) {
            throw new MedicalClinicException(
                    MedicalClinicError.INVALID_VISIT_TIME,
                    "Cannot transfer visits from the past"
            );
        }

        LocalDateTime from = targetDate.atStartOfDay();
        LocalDateTime to = targetDate.plusDays(1).atStartOfDay();

        if (from.isBefore(now)) {
            from = now;
        }

        List<Visit> sourceDoctorVisits =
                visitRepository
                        .findAllByDoctorIdAndStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTimeAsc(
                                sourceDoctor.getId(), from, to
                        );

        for (Visit visit : sourceDoctorVisits) {
            validateVisitOverlap(visit.getStartTime(), visit.getEndTime(), targetDoctor.getId()
            );

            visit.changeDoctor(targetDoctor);
        }
    }

private boolean isFullQuarter(LocalDateTime time) {
    return time.getMinute() % 15 == 0
            && time.getSecond() == 0
            && time.getNano() == 0;
}

private void validateVisitTime(LocalDateTime startTime, LocalDateTime endTime) {
    validateVisitNotInPast(startTime);
    if (!endTime.isAfter(startTime)) {
        throw new MedicalClinicException(MedicalClinicError.INVALID_VISIT_TIME, "Visit end time must be after start time");
    }
    if (!isFullQuarter(startTime) || !isFullQuarter(endTime)) {
        throw new MedicalClinicException(MedicalClinicError.INVALID_VISIT_TIME, "Visit start and end times must be on a full quarter-hour (00, 15, 30, 45)");
    }
}

private void validateVisitNotInPast(LocalDateTime startTime) {
    if (startTime.isBefore(LocalDateTime.now(clock))) {
        throw new MedicalClinicException(
                MedicalClinicError.INVALID_VISIT_TIME,
                "Visit time cannot be in the past");
    }
}

private void validateVisitOverlap(LocalDateTime startTime,
                                  LocalDateTime endTime, UUID doctorId) {
    if (visitRepository.existsByEndTimeGreaterThanAndStartTimeLessThanAndDoctorId(startTime, endTime, doctorId)) {
        throw new MedicalClinicException(
                MedicalClinicError.VISIT_TIME_OVERLAP,
                "Visit time overlaps with an existing visit");
    }
}

private void validateVisitAvailability(Visit visit) {
    if (visit.getPatient() != null) {
        throw new MedicalClinicException(MedicalClinicError.VISIT_ALREADY_BOOKED, "Visit already booked");
    }
}

@Transactional(readOnly = true)
public List<VisitDto> getPatientVisits(UUID patientId) {
    return visitRepository.findAllByPatientId(patientId).stream()
            .map(visitMapper::toDto)
            .toList();
}

@Transactional(readOnly = true)
public List<VisitDto> getAvailableVisits() {
    return visitRepository.findAllByPatientIsNullAndStartTimeGreaterThanEqual(LocalDateTime.now(clock)).stream()
            .map(visitMapper::toDto)
            .toList();
}

private Visit findVisitOrThrow(Long visitId) {
    return visitRepository.findById(visitId)
            .orElseThrow(() -> new MedicalClinicException(MedicalClinicError.VISIT_NOT_FOUND,
                    "Visit with id " + visitId + " not found"));
}

@Transactional(readOnly = true)
public VisitDto getVisitById(Long visitId) {
    return visitMapper.toDto(findVisitOrThrow(visitId));
}
}
