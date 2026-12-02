package com.github.kaslern.medicalclinic.specialization;


import com.github.kaslern.medicalclinic.specialization.dto.SpecializationCreateCommand;
import com.github.kaslern.medicalclinic.specialization.dto.SpecializationDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Specialization", description = "Specialization catalog: add, findAll doctor specialization")
@RestController
@RequestMapping("/specializations")
@RequiredArgsConstructor
public class SpecializationController {

    private final SpecializationService specializationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SpecializationDto add(@Valid @RequestBody SpecializationCreateCommand command) {
        return specializationService.create(command);
    }

    @GetMapping
    public List<SpecializationDto> findAll() {
        return specializationService.findAll();
    }
}
