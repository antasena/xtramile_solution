package com.antasena.patient.controller;

import com.antasena.patient.dto.PageResponse;
import com.antasena.patient.dto.PatientNoteRequest;
import com.antasena.patient.dto.PatientNoteResponse;
import com.antasena.patient.dto.PatientNoteUpdateRequest;
import com.antasena.patient.service.PatientNoteService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/patients/{pid}/notes")
public class PatientNoteController {

    private static final List<String> SORTABLE_PROPERTIES = List.of("createdAt", "updatedAt");

    private final PatientNoteService noteService;

    public PatientNoteController(PatientNoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    public PageResponse<PatientNoteResponse> list(
            @PathVariable String pid,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        validateSort(pageable.getSort());
        return PageResponse.from(noteService.list(pid, pageable));
    }

    @PostMapping
    public ResponseEntity<PatientNoteResponse> create(
            @PathVariable String pid,
            @Valid @RequestBody PatientNoteRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(noteService.create(pid, request));
    }

    @PutMapping("/{noteId}")
    public PatientNoteResponse update(
            @PathVariable String pid,
            @PathVariable UUID noteId,
            @Valid @RequestBody PatientNoteUpdateRequest request
    ) {
        return noteService.update(pid, noteId, request.noteText(), request.version());
    }

    private void validateSort(Sort sort) {
        for (Sort.Order order : sort) {
            if (!SORTABLE_PROPERTIES.contains(order.getProperty())) {
                throw new IllegalArgumentException(
                        "Unsupported sort property: " + order.getProperty()
                                + ". Supported properties: " + String.join(", ", SORTABLE_PROPERTIES)
                );
            }
        }
    }
}
