package com.github.kaslern.medicalclinic.specialization;

import com.github.kaslern.medicalclinic.exception.MedicalClinicError;
import com.github.kaslern.medicalclinic.exception.MedicalClinicException;
import com.github.kaslern.medicalclinic.specialization.dto.SpecializationCreateCommand;
import com.github.kaslern.medicalclinic.specialization.dto.SpecializationDto;
import com.github.kaslern.medicalclinic.specialization.dto.SpecializationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SpecializationService {
    private final SpecializationRepository specializationRepository;
    private final SpecializationMapper specializationMapper;

    public SpecializationDto create(SpecializationCreateCommand command) {
        if (specializationRepository.existsByName(command.name())) {
            throw new MedicalClinicException(
                    MedicalClinicError.SPECIALIZATION_ALREADY_EXIST, "Specialization already exists");
        }
        Specialization specialization = specializationMapper.toEntity(command);
        Specialization savedSpecialization = specializationRepository.save(specialization);
        SpecializationDto dto = specializationMapper.toDto(savedSpecialization);
        return dto;
    }

    public List<SpecializationDto> findAll() {
        return specializationRepository.findAll().stream()
                .map(specializationMapper::toDto)
                .toList();
    }
}
