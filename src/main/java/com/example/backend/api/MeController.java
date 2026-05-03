package com.example.backend.api;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.backend.dto.MeDtos.NotificationResponse;
import com.example.backend.dto.MeDtos.PreferencesRequest;
import com.example.backend.dto.MeDtos.PreferencesResponse;
import com.example.backend.security.CurrentUserService;
import com.example.backend.service.MeService;

@RestController
@RequestMapping("/api/me")
public class MeController {

	private final MeService meService;
	private final CurrentUserService currentUserService;

	public MeController(MeService meService, CurrentUserService currentUserService) {
		this.meService = meService;
		this.currentUserService = currentUserService;
	}

	@GetMapping("/notifications")
	public List<NotificationResponse> notifications(@AuthenticationPrincipal Jwt jwt) {
		return meService.notifications(currentUserService.requireUser(jwt).getId());
	}

	@PatchMapping("/notifications/{id}/read")
	public NotificationResponse markRead(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
		return meService.markRead(currentUserService.requireUser(jwt).getId(), id);
	}

	@GetMapping("/preferences")
	public PreferencesResponse preferences(@AuthenticationPrincipal Jwt jwt) {
		return meService.preferences(currentUserService.requireUser(jwt).getId());
	}

	@PatchMapping("/preferences")
	public PreferencesResponse updatePreferences(@AuthenticationPrincipal Jwt jwt,
			@Valid @RequestBody PreferencesRequest request) {
		return meService.updatePreferences(currentUserService.requireUser(jwt).getId(), request);
	}
}
