package com.autoconnect.controller;

import com.autoconnect.requestdto.PartRequestDTO;
import com.autoconnect.responsedto.PartResponseDTO;
import com.autoconnect.service.PartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // <-- Added Logger Import
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/parts")
@RequiredArgsConstructor
@Slf4j // <-- Added Logger Annotation
public class PartController {

    private final PartService partService;

    // ✅ Create Part
    @PostMapping
    @PreAuthorize("hasRole('PARTS_MANAGER')")
    public ResponseEntity<PartResponseDTO> createPart(@RequestBody PartRequestDTO request) {
        log.info("API Hit: POST /parts - Parts Manager is adding a new part to inventory");
        return ResponseEntity.ok(partService.createPart(request));
    }

    // ✅ Get Part by ID
    @GetMapping("/{partId}")
    @PreAuthorize("hasAnyRole('PARTS_MANAGER','TECHNICIAN')")
    public ResponseEntity<PartResponseDTO> getPart(@PathVariable Long partId) {
        log.info("API Hit: GET /parts/{} - Fetching part details", partId);
        return ResponseEntity.ok(partService.getPart(partId));
    }

    // ✅ Update Part
    @PutMapping("/{partId}")
    @PreAuthorize("hasRole('PARTS_MANAGER')")
    public ResponseEntity<PartResponseDTO> updatePart(@PathVariable Long partId,
                                                      @RequestBody PartRequestDTO request) {
        log.info("API Hit: PUT /parts/{} - Parts Manager is updating part details", partId);
        return ResponseEntity.ok(partService.updatePart(partId, request));
    }

    // ✅ Delete Part (soft delete)
    @DeleteMapping("/{partId}")
    @PreAuthorize("hasRole('PARTS_MANAGER')")
    public ResponseEntity<Void> deletePart(@PathVariable Long partId) {
        log.info("API Hit: DELETE /parts/{} - Parts Manager is soft-deleting part from inventory", partId);
        partService.deletePart(partId);
        return ResponseEntity.noContent().build();
    }
}