package com.github.kaslern.medicalclinic.visit;

import com.github.kaslern.medicalclinic.visit.dto.VisitBookCommand;
import com.github.kaslern.medicalclinic.visit.dto.VisitCreateCommand;
import com.github.kaslern.medicalclinic.visit.dto.VisitDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Visits", description = "Visits catalog: browse, add, change and remove vistis")
@RestController
@RequestMapping("/visits")
@AllArgsConstructor
public class VisitController {

    private VisitService visitService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VisitDto create(@Valid @RequestBody VisitCreateCommand command) {
        return visitService.createVisit(command);
    }

    @PostMapping("/{visitId}/book")
    public VisitDto bookVisit(@Valid
            @PathVariable Long visitId,
            @RequestBody VisitBookCommand command) {

        return visitService.bookVisit(visitId, command.patientId());
    }

    @GetMapping
    public List<VisitDto> getAvailableVisits() {
        return visitService.getAvailableVisits();
    }

    @GetMapping("/{visitId}")
    public VisitDto findVisitById(@PathVariable Long visitId) {
        return visitService.getVisitById(visitId);
    }

    @GetMapping("/patient/{patientId}")
    public List<VisitDto> getPatientVisits(@PathVariable UUID patientId) {
        return visitService.getPatientVisits(patientId);
    }

}
