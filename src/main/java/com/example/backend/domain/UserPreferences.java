package com.example.backend.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "user_preferences")
public class UserPreferences {
	@Id
	@Column(name = "user_id", columnDefinition = "CHAR(36)")
	private String userId;
	@Column(name = "dark_mode")
	private boolean darkMode;
	@Column(name = "language_code")
	private String languageCode;
	@Column(name = "default_campus_id", columnDefinition = "CHAR(36)")
	private String defaultCampusId;
	@Column(name = "enable_class_notifications")
	private boolean enableClassNotifications;
	@Column(name = "enable_community_notifications")
	private boolean enableCommunityNotifications;
	@Column(name = "enable_route_history")
	private boolean enableRouteHistory;
	@Column(name = "updated_at")
	private LocalDateTime updatedAt;

	@PreUpdate
	void updated() {
		updatedAt = LocalDateTime.now();
	}

	public String getUserId() { return userId; }
	public boolean isDarkMode() { return darkMode; }
	public void setDarkMode(boolean darkMode) { this.darkMode = darkMode; }
	public String getLanguageCode() { return languageCode; }
	public void setLanguageCode(String languageCode) { this.languageCode = languageCode; }
	public String getDefaultCampusId() { return defaultCampusId; }
	public void setDefaultCampusId(String defaultCampusId) { this.defaultCampusId = defaultCampusId; }
	public boolean isEnableClassNotifications() { return enableClassNotifications; }
	public void setEnableClassNotifications(boolean enableClassNotifications) { this.enableClassNotifications = enableClassNotifications; }
	public boolean isEnableCommunityNotifications() { return enableCommunityNotifications; }
	public void setEnableCommunityNotifications(boolean enableCommunityNotifications) { this.enableCommunityNotifications = enableCommunityNotifications; }
	public boolean isEnableRouteHistory() { return enableRouteHistory; }
	public void setEnableRouteHistory(boolean enableRouteHistory) { this.enableRouteHistory = enableRouteHistory; }
}
