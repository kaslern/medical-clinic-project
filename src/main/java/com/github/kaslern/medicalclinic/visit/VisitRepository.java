package com.github.kaslern.medicalclinic.visit;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface VisitRepository extends JpaRepository<Visit, Long> {

    List<Visit> findAllByPatientId(UUID id);

    List<Visit> findAllByPatientIsNullAndStartTimeGreaterThanEqual(LocalDateTime now);

    boolean existsByEndTimeGreaterThanAndStartTimeLessThanAndDoctorId(
            LocalDateTime startTime,
            LocalDateTime endTime,
            UUID doctorId
    );

    List<Visit> findAllByDoctorIdAndStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTimeAsc(
            UUID doctorId,
            LocalDateTime from,
            LocalDateTime to
    );
}
