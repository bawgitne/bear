package com.example.backend.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "notifications")
public class Notification extends UuidEntity {
	@Column(name = "user_id", columnDefinition = "CHAR(36)")
	private String userId;
	private String type;
	private String title;
	private String body;
	@Column(name = "deep_link")
	private String deepLink;
	@Column(columnDefinition = "JSON")
	private String payload;
	@Column(name = "read_at")
	private LocalDateTime readAt;
	@Column(name = "created_at")
	private LocalDateTime createdAt;

	public String getUserId() { return userId; }
	public String getType() { return type; }
	public String getTitle() { return title; }
	public String getBody() { return body; }
	public String getDeepLink() { return deepLink; }
	public String getPayload() { return payload; }
	public LocalDateTime getReadAt() { return readAt; }
	public void setReadAt(LocalDateTime readAt) { this.readAt = readAt; }
	public LocalDateTime getCreatedAt() { return createdAt; }
}
