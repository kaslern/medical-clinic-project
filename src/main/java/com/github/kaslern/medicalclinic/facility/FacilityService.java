package com.github.kaslern.medicalclinic.facility;


import com.github.kaslern.medicalclinic.doctor.Doctor;
import com.github.kaslern.medicalclinic.doctor.DoctorRepository;
import com.github.kaslern.medicalclinic.exception.MedicalClinicError;
import com.github.kaslern.medicalclinic.exception.MedicalClinicException;
import com.github.kaslern.medicalclinic.facility.dto.FacilityCreateCommand;
import com.github.kaslern.medicalclinic.facility.dto.FacilityDto;
import com.github.kaslern.medicalclinic.facility.dto.FacilityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FacilityService {

    private final FacilityRepository facilityRepository;
    private final FacilityMapper facilityMapper;
    private final DoctorRepository doctorRepository;

    @Transactional
    public FacilityDto create(FacilityCreateCommand command) {
        if (facilityRepository.existsByName(command.name())) {
            throw new MedicalClinicException(MedicalClinicError.FACILITY_ALREADY_EXISTS, "Facility already exists");
        }
        Facility facility = facilityMapper.toEntity(command);
        Facility savedFacility = facilityRepository.save(facility);
        FacilityDto dto = facilityMapper.toDto(savedFacility);
        return dto;
    }

    @Transactional(readOnly = true)
    public List<FacilityDto> findAll() {
        return facilityRepository.findAll().stream()
                .map(facilityMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public FacilityDto findById(Long id) {
        return facilityRepository.findById(id)
                .map(facilityMapper::toDto)
                .orElseThrow(() -> new MedicalClinicException(MedicalClinicError.FACILITY_NOT_FOUND,
                        "Facility with id " + id + " not found"));
    }

    @Transactional
    public void assignDoctor(Long facilityId, UUID doctorId) {
        Facility facility = facilityRepository.findById(facilityId)
                .orElseThrow(() -> new MedicalClinicException(MedicalClinicError.FACILITY_NOT_FOUND,
                        "Facility with id " + facilityId + " not found"));

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new MedicalClinicException(MedicalClinicError.DOCTOR_NOT_FOUND,
                "Doctor with id " + doctorId + " not found"));

        facility.addDoctor(doctor);
    }
}
