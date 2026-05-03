package com.example.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.domain.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, String> {
	Optional<AppUser> findByAuthProviderIdAndActiveTrueAndDeletedAtIsNull(String authProviderId);
}
