package com.github.kaslern.medicalclinic.facility;

import com.github.kaslern.medicalclinic.facility.dto.FacilityCreateCommand;
import com.github.kaslern.medicalclinic.facility.dto.FacilityDto;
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
import java.util.UUID;

@Tag(name = "Facilities", description = "Facility catalog: add, browse and assign doctors to facilities")
@RestController
@RequestMapping("/facilities")
@RequiredArgsConstructor
public class FacilityController {

    private final FacilityService facilityService;

    @Operation(summary = "Add a facility")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Facility added"),
            @ApiResponse(responseCode = "400", description = "Invalid fields (null, empty field etc.)",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Facility already exists",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FacilityDto add(@Valid @RequestBody FacilityCreateCommand command) {
        return facilityService.create(command);
    }

    @Operation(summary = "List all facilities")
    @GetMapping
    public List<FacilityDto> findAll() {
        return facilityService.findAll();
    }

    @Operation(summary = "Find facility by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Facility found"),
            @ApiResponse(responseCode = "404", description = "No facility with this ID",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}")
    public FacilityDto findById(@PathVariable Long id) {
        return facilityService.findById(id);
    }

    @Operation(summary = "Assign a doctor to a facility")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Doctor assigned to facility"),
            @ApiResponse(responseCode = "404", description = "Facility or doctor not found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/{facilityId}/doctors/{doctorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assignDoctor(@PathVariable Long facilityId, @PathVariable UUID doctorId) {
        facilityService.assignDoctor(facilityId, doctorId);
    }
}