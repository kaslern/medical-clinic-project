package com.github.kaslern.medicalclinic.visit;

import com.github.kaslern.medicalclinic.doctor.Doctor;
import com.github.kaslern.medicalclinic.patient.Patient;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "visits",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_visit_doctor_start_time",
                columnNames = {"doctor_id", "start_time"}
        ))

public class Visit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    @Setter
    private LocalDateTime startTime;
    @Column(nullable = false)
    @Setter
    private LocalDateTime endTime;

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    public Visit(LocalDateTime startTime, LocalDateTime endTime, Doctor doctor) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.doctor = doctor;
    }

    public void book(Patient patient) {
        this.patient = patient;
    }

    public void changeDoctor(Doctor doctor) {
        this.doctor = doctor;
    }
}
