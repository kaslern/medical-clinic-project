package com.github.kaslern.medicalclinic.facility;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FacilityRepository extends JpaRepository<Facility, Long> {
    boolean existsByName(String facilityName);
}
