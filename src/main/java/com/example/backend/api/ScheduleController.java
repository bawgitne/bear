package com.example.backend.api;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.backend.dto.ScheduleDtos.ScheduleRequest;
import com.example.backend.dto.ScheduleDtos.ScheduleResponse;
import com.example.backend.security.CurrentUserService;
import com.example.backend.service.ScheduleService;

@RestController
@RequestMapping("/api/me/schedule")
public class ScheduleController {

	private final ScheduleService scheduleService;
	private final CurrentUserService currentUserService;

	public ScheduleController(ScheduleService scheduleService, CurrentUserService currentUserService) {
		this.scheduleService = scheduleService;
		this.currentUserService = currentUserService;
	}

	@GetMapping
	public List<ScheduleResponse> byDate(@AuthenticationPrincipal Jwt jwt,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		LocalDate effectiveDate = date == null ? LocalDate.now() : date;
		return scheduleService.byDate(currentUserService.requireUser(jwt).getId(), effectiveDate);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ScheduleResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ScheduleRequest request) {
		return scheduleService.create(currentUserService.requireUser(jwt).getId(), request);
	}

	@PatchMapping("/{id}")
	public ScheduleResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable String id,
			@Valid @RequestBody ScheduleRequest request) {
		return scheduleService.update(currentUserService.requireUser(jwt).getId(), id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
		scheduleService.delete(currentUserService.requireUser(jwt).getId(), id);
	}
}
