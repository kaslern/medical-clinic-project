package com.github.kaslern.medicalclinic.visit;

import com.github.kaslern.medicalclinic.visit.dto.VisitBookCommand;
import com.github.kaslern.medicalclinic.visit.dto.VisitCreateCommand;
import com.github.kaslern.medicalclinic.visit.dto.VisitDto;
import com.github.kaslern.medicalclinic.visit.dto.VisitTransferCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Visits", description = "Visit catalog: browse, add, book and transfer visits")
@RestController
@RequestMapping("/visits")
@AllArgsConstructor
public class VisitController {

    private VisitService visitService;

    @Operation(summary = "Add a visit")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Visit added"),
            @ApiResponse(responseCode = "400", description = "Invalid fields or visit time",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Doctor not found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Visit time overlaps with an existing visit",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VisitDto create(@Valid @RequestBody VisitCreateCommand command) {
        return visitService.createVisit(command);
    }

    @Operation(summary = "Book a visit")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Visit booked"),
            @ApiResponse(responseCode = "400", description = "Invalid fields or visit time",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Visit or patient not found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Visit already booked or concurrent update",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/{visitId}/book")
    public VisitDto bookVisit(@Valid
                              @PathVariable Long visitId,
                              @RequestBody VisitBookCommand command) {

        return visitService.bookVisit(visitId, command.patientId());
    }

    @Operation(summary = "Transfer visits to another doctor")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Visits transferred"),
            @ApiResponse(responseCode = "400", description = "Invalid fields, transfer date or doctor IDs",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Source or target doctor not found",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Visit time overlaps with an existing visit or concurrent update",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/transfer")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void transferVisits(
            @Valid @RequestBody VisitTransferCommand command
    ) {
        visitService.transferVisits(command);
    }

    @Operation(summary = "List all available visits")
    @GetMapping
    public List<VisitDto> getAvailableVisits() {
        return visitService.getAvailableVisits();
    }

    @Operation(summary = "Find visit by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Visit found"),
            @ApiResponse(responseCode = "404", description = "No visit with this ID",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{visitId}")
    public VisitDto findVisitById(@PathVariable Long visitId) {
        return visitService.getVisitById(visitId);
    }

    @Operation(summary = "List all patient visits")
    @GetMapping("/patient/{patientId}")
    public List<VisitDto> getPatientVisits(@PathVariable UUID patientId) {
        return visitService.getPatientVisits(patientId);
    }
}