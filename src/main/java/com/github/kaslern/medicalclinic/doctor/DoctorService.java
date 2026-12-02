package com.github.kaslern.medicalclinic.doctor;

import com.github.kaslern.medicalclinic.account.Role;
import com.github.kaslern.medicalclinic.account.UserAccount;
import com.github.kaslern.medicalclinic.account.UserAccountRepository;
import com.github.kaslern.medicalclinic.doctor.dto.DoctorCreateCommand;
import com.github.kaslern.medicalclinic.doctor.dto.DoctorDto;
import com.github.kaslern.medicalclinic.doctor.dto.DoctorMapper;
import com.github.kaslern.medicalclinic.exception.MedicalClinicError;
import com.github.kaslern.medicalclinic.exception.MedicalClinicException;
import com.github.kaslern.medicalclinic.specialization.Specialization;
import com.github.kaslern.medicalclinic.specialization.SpecializationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final DoctorMapper doctorMapper;
    private final UserAccountRepository userAccountRepository;
    private final SpecializationRepository specializationRepository;

    public DoctorDto addDoctor(DoctorCreateCommand command) {
        if (userAccountRepository.existsByEmail(command.email())) {
            throw new MedicalClinicException(MedicalClinicError.ACCOUNT_ALREADY_EXIST, "Account already exist");
        }
        List<Specialization> specializations =
                specializationRepository.findAllById(command.specializationIds());
        if (specializations.size() != command.specializationIds().size()) {
            throw new MedicalClinicException(MedicalClinicError.SPECIALIZATION_NOT_FOUND, "Specialization not found");
        }
        UserAccount account = new UserAccount(command.email(), command.password(), Role.DOCTOR);
        UserAccount savedAccount = userAccountRepository.save(account);
        Doctor doctor = doctorMapper.toEntity(command, savedAccount);
        for (Specialization s : specializations) {
            doctor.addSpecialization(s);
        }
        Doctor savedDoctor = doctorRepository.save(doctor);
        return doctorMapper.toDto(savedDoctor);
    }

    public List<DoctorDto> findAll() {
        return doctorRepository.findAll().stream()
                .map(doctorMapper::toDto)
                .toList();
    }

    public DoctorDto findById(UUID id) {
        return doctorRepository.findById(id)
                .map(doctorMapper::toDto)
                .orElseThrow(() -> new MedicalClinicException(
                        MedicalClinicError.DOCTOR_NOT_FOUND,
                        "Doctor with id " + id + " not found"));
    }
}
