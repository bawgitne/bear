package com.example.backend.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend.dto.MeDtos.NotificationResponse;
import com.example.backend.dto.MeDtos.PreferencesRequest;
import com.example.backend.dto.MeDtos.PreferencesResponse;
import com.example.backend.exception.NotFoundException;
import com.example.backend.repository.NotificationRepository;
import com.example.backend.repository.UserPreferencesRepository;

@Service
public class MeService {

	private final NotificationRepository notifications;
	private final UserPreferencesRepository preferences;

	public MeService(NotificationRepository notifications, UserPreferencesRepository preferences) {
		this.notifications = notifications;
		this.preferences = preferences;
	}

	public List<NotificationResponse> notifications(String userId) {
		return notifications.findByUserIdOrderByCreatedAtDesc(userId).stream().map(NotificationResponse::from).toList();
	}

	@Transactional
	public NotificationResponse markRead(String userId, String id) {
		var notification = notifications.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new NotFoundException("Notification not found"));
		if (notification.getReadAt() == null) {
			notification.setReadAt(LocalDateTime.now());
		}
		return NotificationResponse.from(notifications.save(notification));
	}

	public PreferencesResponse preferences(String userId) {
		return preferences.findById(userId).map(PreferencesResponse::from)
				.orElseThrow(() -> new NotFoundException("Preferences not found"));
	}

	@Transactional
	public PreferencesResponse updatePreferences(String userId, PreferencesRequest request) {
		var pref = preferences.findById(userId)
				.orElseThrow(() -> new NotFoundException("Preferences not found"));
		if (request.darkMode() != null) pref.setDarkMode(request.darkMode());
		if (request.languageCode() != null) pref.setLanguageCode(request.languageCode());
		if (request.defaultCampusId() != null) pref.setDefaultCampusId(request.defaultCampusId());
		if (request.enableClassNotifications() != null) pref.setEnableClassNotifications(request.enableClassNotifications());
		if (request.enableCommunityNotifications() != null) pref.setEnableCommunityNotifications(request.enableCommunityNotifications());
		if (request.enableRouteHistory() != null) pref.setEnableRouteHistory(request.enableRouteHistory());
		return PreferencesResponse.from(preferences.save(pref));
	}
}
