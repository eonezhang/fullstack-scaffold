package com.example.webapp.user;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
  boolean existsByUsername(String username);

  boolean existsByUsernameAndIdNot(String username, Long id);

  boolean existsByEmail(String email);

  boolean existsByEmailAndIdNot(String email, Long id);
}
