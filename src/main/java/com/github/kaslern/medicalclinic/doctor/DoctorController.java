package com.github.kaslern.medicalclinic.doctor;

import com.github.kaslern.medicalclinic.doctor.dto.DoctorCreateCommand;
import com.github.kaslern.medicalclinic.doctor.dto.DoctorDto;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@Tag(name = "Doctors", description = "Doctor catalog: add, remove and browse doctors")
@RestController
@RequestMapping("/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    @Operation(summary = "Add a doctor")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Doctor added"),
            @ApiResponse(responseCode = "400", description = "Invalid fields (null, empty field etc.)",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Specialization not found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Doctor already exists",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping
    public ResponseEntity<DoctorDto> addDoctor(@Valid @RequestBody DoctorCreateCommand command) {
        DoctorDto saved = doctorService.addDoctor(command);
        return ResponseEntity.created(URI.create("/doctors/" + saved.id())).body(saved);
    }

    @Operation(summary = "List all doctors")
    @GetMapping
    public List<DoctorDto> findAll() {
        return doctorService.findAll();
    }

    @Operation(summary = "Find doctor by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Doctor found"),
            @ApiResponse(responseCode = "404", description = "No doctor with this ID",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}")
    public DoctorDto findById(@PathVariable UUID id) {
        return doctorService.findById(id);
    }

    @Operation(summary = "Remove doctor")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Doctor removed or never existed")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable UUID id) {
        doctorService.deleteById(id);
    }
}