package com.github.kaslern.medicalclinic.doctor;

import com.github.kaslern.medicalclinic.doctor.dto.DoctorCreateCommand;
import com.github.kaslern.medicalclinic.doctor.dto.DoctorDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    @PostMapping
    public ResponseEntity<DoctorDto> addDoctor(@Valid @RequestBody DoctorCreateCommand command) {
        DoctorDto saved = doctorService.addDoctor(command);
        return ResponseEntity.created(URI.create("/doctors/" + saved.id())).body(saved);
    }

    @GetMapping
    public List<DoctorDto> findAll() {
        return doctorService.findAll();
    }

    @GetMapping("/{id}")
    public DoctorDto findById(@PathVariable UUID id) {
        return doctorService.findById(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable UUID id) {doctorService.deleteById(id);}
}
