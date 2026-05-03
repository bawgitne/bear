package com.example.backend.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import com.example.backend.domain.Notification;
import com.example.backend.domain.UserPreferences;

public final class MeDtos {
	private MeDtos() {
	}

	public record NotificationResponse(String id, String type, String title, String body, String deepLink,
			String payload, LocalDateTime readAt, LocalDateTime createdAt) {
		public static NotificationResponse from(Notification notification) {
			return new NotificationResponse(notification.getId(), notification.getType(), notification.getTitle(),
					notification.getBody(), notification.getDeepLink(), notification.getPayload(),
					notification.getReadAt(), notification.getCreatedAt());
		}
	}

	public record PreferencesResponse(boolean darkMode, String languageCode, String defaultCampusId,
			boolean enableClassNotifications, boolean enableCommunityNotifications, boolean enableRouteHistory) {
		public static PreferencesResponse from(UserPreferences preferences) {
			return new PreferencesResponse(preferences.isDarkMode(), preferences.getLanguageCode(),
					preferences.getDefaultCampusId(), preferences.isEnableClassNotifications(),
					preferences.isEnableCommunityNotifications(), preferences.isEnableRouteHistory());
		}
	}

	public record PreferencesRequest(Boolean darkMode, @NotBlank @Size(max = 10) String languageCode,
			String defaultCampusId, Boolean enableClassNotifications, Boolean enableCommunityNotifications,
			Boolean enableRouteHistory) {
	}
}
