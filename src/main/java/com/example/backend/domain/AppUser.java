package com.example.backend.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "app_users")
public class AppUser extends UuidEntity {

	@Column(name = "auth_provider_id", nullable = false, unique = true)
	private String authProviderId;
	private String email;
	private String phone;
	private String role;
	@Column(name = "full_name", nullable = false)
	private String fullName;
	@Column(name = "avatar_url")
	private String avatarUrl;
	@Column(name = "is_active")
	private boolean active;
	@Column(name = "created_at")
	private LocalDateTime createdAt;
	@Column(name = "updated_at")
	private LocalDateTime updatedAt;
	@Column(name = "deleted_at")
	private LocalDateTime deletedAt;

	public String getAuthProviderId() { return authProviderId; }
	public String getEmail() { return email; }
	public String getPhone() { return phone; }
	public String getRole() { return role; }
	public String getFullName() { return fullName; }
	public String getAvatarUrl() { return avatarUrl; }
	public boolean isActive() { return active; }
	public LocalDateTime getDeletedAt() { return deletedAt; }
}
