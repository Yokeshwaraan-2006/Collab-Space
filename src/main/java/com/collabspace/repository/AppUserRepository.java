package com.collabspace.repository;

import com.collabspace.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    java.util.Optional<AppUser> findByEmail(String email);
    java.util.Optional<AppUser> findByEmailIgnoreCase(String email);
    java.util.Optional<AppUser> findByFullNameIgnoreCase(String fullName);
    boolean existsByEmail(String email);
}
