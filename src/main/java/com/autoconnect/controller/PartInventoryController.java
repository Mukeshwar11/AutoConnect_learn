package com.autoconnect.controller;

import com.autoconnect.requestdto.PartInventoryRequestDTO;
import com.autoconnect.responsedto.PartInventoryResponseDTO;
import com.autoconnect.service.PartInventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
@Slf4j // <-- Logger is here!
public class PartInventoryController {

    private final PartInventoryService inventoryService;

    @PostMapping
    @PreAuthorize("hasRole('PARTS_MANAGER')")
    public ResponseEntity<PartInventoryResponseDTO> create(
            @RequestBody PartInventoryRequestDTO request) {

        log.info("API Hit: POST /inventory - Parts Manager is updating/creating inventory stock levels");
        return ResponseEntity.ok(inventoryService.createInventory(request));
    }

    @GetMapping("/{partId}")
    @PreAuthorize("hasAnyRole('PARTS_MANAGER','TECHNICIAN')")
    public ResponseEntity<PartInventoryResponseDTO> getInventory(
            @PathVariable Long partId) {

        log.info("API Hit: GET /inventory/{} - Fetching current stock levels for part", partId);
        return ResponseEntity.ok(inventoryService.getInventory(partId));
    }
}