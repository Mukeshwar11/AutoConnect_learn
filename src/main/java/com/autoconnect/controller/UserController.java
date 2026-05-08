package com.autoconnect.controller;

import com.autoconnect.entity.User;
import com.autoconnect.enums.Roles;
import com.autoconnect.requestdto.UserRequestDTO;
import com.autoconnect.responsedto.UserResponseDTO;
import com.autoconnect.security.CustomUserDetails;
import com.autoconnect.service.UserService;
import lombok.extern.slf4j.Slf4j; // Added Lombok logging
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "*")
@Slf4j // Added class-level annotation
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/getMembers")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponseDTO>> getAllMembers() {
        log.info("Received request to fetch all members.");
        List<UserResponseDTO> members = userService.getAllMembers();
        return ResponseEntity.ok(members);
    }

    @GetMapping("/role/{role}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponseDTO>> getUsersByRole(@PathVariable Roles role) {
        log.info("Received request to fetch users with role: {}", role);
        List<UserResponseDTO> users = userService.getUsersByRole(role);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        log.info("Received request to fetch user details for ID: {}", id);
        User user = userService.getUserById(id);
        return user != null ? ResponseEntity.ok(user) : ResponseEntity.notFound().build();
    }

    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SALES_CONSULTANT') or hasRole('USER') or hasRole('SERVICE_ADVISOR') or hasRole('TECHNICIAN') or hasRole('FINANCE_OFFICER') or hasRole('PARTS_MANAGER') or hasRole('AUDITOR')")
    public ResponseEntity<UserResponseDTO> updateMember(
            @PathVariable int id,
            @RequestBody UserRequestDTO updatedMemberRequestDto,
            Authentication authentication) {

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Long currentUserId = userDetails.getUserId();

        // Audit Trail: Log WHO is trying to update WHICH profile
        log.info("Received request to update User ID: {} by Current Logged-In User ID: {}", id, currentUserId);

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin && currentUserId != id) {
            log.warn("Security Alert: User ID {} attempted to update User ID {} without ADMIN privileges.", currentUserId, id);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return userService.updateMember(id, updatedMemberRequestDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SALES_CONSULTANT') or hasRole('USER') or hasRole('SERVICE_ADVISOR') or hasRole('TECHNICIAN') or hasRole('FINANCE_OFFICER') or hasRole('PARTS_MANAGER') or hasRole('AUDITOR')")
    public ResponseEntity<Void> deleteMember(@PathVariable Long id) {
        log.info("Received request to delete User ID: {}", id);
        userService.deleteMember(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/name/{name}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponseDTO>> searchByName(@PathVariable String name) {
        // PII Protection: Do not log the actual name searched
        log.info("Received request to search for users by name.");
        List<UserResponseDTO> results = userService.searchByName(name);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/email/{email}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponseDTO>> searchByEmail(@PathVariable String email) {
        // PII Protection: CRITICAL fix to remove the email from the log
        log.info("Received request to search for a user by email.");
        List<UserResponseDTO> results = userService.searchByEmail(email);
        return ResponseEntity.ok(results);
    }
}