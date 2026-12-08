package com.github.kaslern.medicalclinic.visit;

import com.github.kaslern.medicalclinic.exception.MedicalClinicError;
import com.github.kaslern.medicalclinic.exception.MedicalClinicException;
import com.github.kaslern.medicalclinic.patient.Patient;
import com.github.kaslern.medicalclinic.patient.PatientRepository;
import com.github.kaslern.medicalclinic.visit.dto.VisitCreateCommand;
import com.github.kaslern.medicalclinic.visit.dto.VisitDto;
import com.github.kaslern.medicalclinic.visit.dto.VisitMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VisitService {

    private final VisitRepository visitRepository;
    private final PatientRepository patientRepository;
    private final VisitMapper visitMapper;
    private final Clock clock;

    public VisitDto createVisit(VisitCreateCommand command) {
        validateVisitTime(command.startTime(), command.endTime());
        validateVisitOverlap(command.startTime(), command.endTime());
        Visit visit = visitMapper.toEntity(command);
        return visitMapper.toDto(visitRepository.save(visit));
    }

    public VisitDto bookVisit(Long visitId, UUID patientId) {
        Visit visit = findVisitOrThrow(visitId);
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new MedicalClinicException(MedicalClinicError.PATIENT_NOT_FOUND,
                        "Patient with id " + patientId + " not found"));
        validateVisitNotInPast(visit.getStartTime());
        validateVisitAvailability(visit);
        visit.book(patient);
        return visitMapper.toDto(visitRepository.save(visit));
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
                                      LocalDateTime endTime) {
        if (visitRepository.existsByEndTimeGreaterThanAndStartTimeLessThan(startTime, endTime)) {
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

    public List<VisitDto> getPatientVisits(UUID patientId) {
       return visitRepository.findAllByPatientId(patientId).stream()
                .map(visitMapper::toDto)
                .toList();
    }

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

    public VisitDto getVisitById(Long visitId) {
        return visitMapper.toDto(findVisitOrThrow(visitId));
    }
}
