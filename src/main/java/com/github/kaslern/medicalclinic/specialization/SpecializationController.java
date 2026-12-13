package com.github.kaslern.medicalclinic.specialization;

import com.github.kaslern.medicalclinic.specialization.dto.SpecializationCreateCommand;
import com.github.kaslern.medicalclinic.specialization.dto.SpecializationDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Specializations", description = "Specialization catalog: add and browse medical specializations")
@RestController
@RequestMapping("/specializations")
@RequiredArgsConstructor
public class SpecializationController {

    private final SpecializationService specializationService;

    @Operation(summary = "Add a specialization")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Specialization added"),
            @ApiResponse(responseCode = "400", description = "Invalid fields (null, empty field etc.)",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SpecializationDto add(@Valid @RequestBody SpecializationCreateCommand command) {
        return specializationService.create(command);
    }

    @Operation(summary = "List all specializations")
    @GetMapping
    public List<SpecializationDto> findAll() {
        return specializationService.findAll();
    }
}