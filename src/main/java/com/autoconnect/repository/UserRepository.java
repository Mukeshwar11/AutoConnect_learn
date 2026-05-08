package com.autoconnect.repository;

import com.autoconnect.entity.User;
import com.autoconnect.enums.Roles;
import com.autoconnect.responsedto.UserResponseDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    List<UserResponseDTO> findByRole(Roles role);
    List<User> findByFullNameContainingIgnoreCase(String name);
}
