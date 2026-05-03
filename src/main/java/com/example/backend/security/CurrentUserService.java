package com.example.backend.security;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import com.example.backend.domain.AppUser;
import com.example.backend.exception.NotFoundException;
import com.example.backend.repository.AppUserRepository;

@Service
public class CurrentUserService {

	private final AppUserRepository users;

	public CurrentUserService(AppUserRepository users) {
		this.users = users;
	}

	public AppUser requireUser(Jwt jwt) {
		String subject = jwt.getSubject();
		return users.findByAuthProviderIdAndActiveTrueAndDeletedAtIsNull(subject)
				.or(() -> users.findById(subject).filter(user -> user.isActive() && user.getDeletedAt() == null))
				.orElseThrow(() -> new NotFoundException("Authenticated user was not found"));
	}
}
