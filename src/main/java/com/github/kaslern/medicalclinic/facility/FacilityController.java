package com.github.kaslern.medicalclinic.facility;

import com.github.kaslern.medicalclinic.facility.dto.FacilityCreateCommand;
import com.github.kaslern.medicalclinic.facility.dto.FacilityDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/facilities")
@RequiredArgsConstructor
public class FacilityController {

    private final FacilityService facilityService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FacilityDto add(@Valid @RequestBody FacilityCreateCommand command) {
        return facilityService.create(command);
    }

    @GetMapping
    public List<FacilityDto> findAll() {
        return facilityService.findAll();
    }

    @GetMapping("/{id}")
    public FacilityDto findById(@PathVariable Long id) {
        return facilityService.findById(id);
    }

    @PutMapping("/{facilityId}/doctors/{doctorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assignDoctor(@PathVariable Long facilityId, @PathVariable UUID doctorId) {
        facilityService.assignDoctor(facilityId, doctorId);
    }
}
