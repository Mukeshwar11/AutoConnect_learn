package com.autoconnect.service;

import com.autoconnect.entity.User;
import com.autoconnect.enums.Roles;
import com.autoconnect.exception.UserAlreadyExistsException;
import com.autoconnect.exception.UserNotFoundException;
import com.autoconnect.repository.UserRepository;
import com.autoconnect.requestdto.UserRequestDTO;
import com.autoconnect.responsedto.UserResponseDTO;
import com.autoconnect.security.CustomUserDetails;
import lombok.extern.slf4j.Slf4j; // Added Lombok logging
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j // Added class-level annotation
public class UserServiceImpl implements UserService, UserDetailsService {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    public UserServiceImpl(UserRepository userRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.encoder = encoder;
    }

    @Override
    public User addUser(UserRequestDTO userRequestDTO) {
        log.info("Starting new user registration process.");

        Optional<User> existingUser = userRepo.findByEmail(userRequestDTO.getEmail());
        if (existingUser.isPresent()) {
            // Security: We do not log the email that caused the conflict
            log.warn("Registration failed: A user with this email already exists.");
            throw new UserAlreadyExistsException("User with this email already exists.");
        }

        User user = new User();
        user.setFullName(userRequestDTO.getFullName());
        user.setEmail(userRequestDTO.getEmail());
        user.setPassword(encoder.encode(userRequestDTO.getPassword()));
        
        // role handling
        if(userRequestDTO.getRole() == null){
            user.setRole(Roles.USER);
        } else {
            user.setRole(userRequestDTO.getRole());
        }

        user.setAddress(userRequestDTO.getAddress());
        user.setPhoneNo(userRequestDTO.getPhoneNo());
        
        User savedUser = userRepo.save(user);
        log.info("Successfully registered new user with ID: {}", savedUser.getUserId());
        
        return savedUser;
    }

    @Transactional(readOnly = true)
    @Override
    public User getUserById(Long userId) {
        log.info("Fetching user details for ID: {}", userId);
        return userRepo.findById(userId)
                .orElseThrow(() -> {
                    log.error("Fetch failed: User ID {} not found in database.", userId);
                    return new UserNotFoundException("User not found with id: " + userId);
                });
    }

    @Override
    public List<UserResponseDTO> getUsersByRole(Roles role) {
        log.info("Fetching all users with role: {}", role);
        List<UserResponseDTO> users = userRepo.findByRole(role);
        if (users.isEmpty()) {
            log.warn("No users found with role: {}", role);
            throw new UserNotFoundException("No users found with role: " + role);
        }
        return users;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Security: Replaced System.out.println with safe logging
        log.info("Attempting to load user profile for Spring Security authentication.");
        
        User user = userRepo.findByEmail(username)
                .orElseThrow(() -> {
                    log.error("Authentication failed: Provided email not found in database.");
                    return new UsernameNotFoundException("User not found with provided email.");
                });

        if (user.getRole() == null) {
            log.warn("User ID {} has a null role. Defaulting to standard USER role for security context.", user.getUserId());
            user.setRole(Roles.USER);
        }

        log.info("User successfully loaded for authentication context. Role: {}", user.getRole());
        return new CustomUserDetails(user);
    }

    @Override
    public List<UserResponseDTO> getAllMembers() {
        log.info("Fetching complete directory of all members.");
        return userRepo.findAll().stream()
                .map(user -> new UserResponseDTO(user.getUserID(), user.getEmail(), user.getFullName(), user.getRole(), user.getPhoneNo(), user.getAddress()))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<UserResponseDTO> updateMember(int id, UserRequestDTO updatedUserDTO) {
        log.info("Starting profile update process for User ID: {}", id);
        
        return userRepo.findById((long) id).map(user -> {

            if (updatedUserDTO.getFullName() != null) user.setFullName(updatedUserDTO.getFullName());
            if (updatedUserDTO.getAddress() != null) user.setAddress(updatedUserDTO.getAddress());
            if (updatedUserDTO.getEmail() != null) user.setEmail(updatedUserDTO.getEmail());
            if (updatedUserDTO.getPhoneNo() != null) user.setPhoneNo(updatedUserDTO.getPhoneNo());
            if (updatedUserDTO.getRole() != null) user.setRole(updatedUserDTO.getRole());

            if (updatedUserDTO.getPassword() != null && !updatedUserDTO.getPassword().trim().isEmpty()) {
                log.info("User ID {} is updating their password.", id);
                user.setPassword(encoder.encode(updatedUserDTO.getPassword()));
            }

            User updatedUser = userRepo.save(user);
            log.info("Successfully saved updated profile for User ID: {}", updatedUser.getUserId());
            
            return new UserResponseDTO(
                    updatedUser.getUserID(),
                    updatedUser.getEmail(),
                    updatedUser.getFullName(),
                    updatedUser.getRole(),
                    updatedUser.getPhoneNo(),
                    updatedUser.getAddress()
            );
        });
    }

    @Override
    public void deleteMember(Long id) {
        log.info("Starting deletion process for User ID: {}", id);
        
        // Fixed: Safer deletion handling to prevent NullPointer/NoSuchElement exceptions
        User user = userRepo.findById(id)
                .orElseThrow(() -> {
                    log.error("Deletion failed: User ID {} not found in database.", id);
                    return new UserNotFoundException("User not found with id: " + id);
                });
                
        userRepo.deleteById(user.getUserId());
        log.info("Successfully deleted User ID: {}", id);
    }

    @Override
    public List<UserResponseDTO> searchByName(String name) {
        log.info("Executing database search by User Name.");
        return userRepo.findByFullNameContainingIgnoreCase(name).stream()
                .map(user -> new UserResponseDTO(
                        user.getUserId(),
                        user.getEmail(),
                        user.getFullName(),
                        user.getRole(),
                        user.getPhoneNo(),
                        user.getAddress()
                ))
                .toList();
    }

    @Override
    public List<UserResponseDTO> searchByEmail(String email) {
        log.info("Executing database search by User Email.");
        // Note: Your original code uses findByFullNameContainingIgnoreCase for email search here. 
        // You might want to update your repository later to search by email!
        return userRepo.findByFullNameContainingIgnoreCase(email).stream()
                .map(user -> new UserResponseDTO(
                        user.getUserId(),
                        user.getEmail(),
                        user.getFullName(),
                        user.getRole(),
                        user.getPhoneNo(),
                        user.getAddress()
                ))
                .toList();
    }
}