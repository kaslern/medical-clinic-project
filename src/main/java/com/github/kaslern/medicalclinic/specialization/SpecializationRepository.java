package com.github.kaslern.medicalclinic.specialization;

import com.github.kaslern.medicalclinic.facility.Facility;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpecializationRepository extends JpaRepository<Specialization, Long> {
    boolean existsByName(String specializationName);
}
