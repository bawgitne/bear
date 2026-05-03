package com.example.backend.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "manual_schedule_items")
public class ManualScheduleItem extends UuidEntity {

	@Column(name = "user_id", columnDefinition = "CHAR(36)")
	private String userId;
	@Column(name = "subject_name")
	private String subjectName;
	@Column(name = "room_text")
	private String roomText;
	@Column(name = "address_text")
	private String addressText;
	@Column(name = "place_id", columnDefinition = "CHAR(36)")
	private String placeId;
	@Column(name = "starts_at")
	private LocalDateTime startsAt;
	@Column(name = "ends_at")
	private LocalDateTime endsAt;
	@Column(name = "reminder_minutes_before")
	private Integer reminderMinutesBefore;
	private String note;
	@Column(name = "color_hex")
	private String colorHex;
	@Column(name = "is_cancelled")
	private boolean cancelled;
	@Column(name = "created_at")
	private LocalDateTime createdAt;
	@Column(name = "updated_at")
	private LocalDateTime updatedAt;
	@Column(name = "deleted_at")
	private LocalDateTime deletedAt;

	@PrePersist
	void timestamps() {
		super.ensureId();
		createdAt = LocalDateTime.now();
		updatedAt = createdAt;
	}

	@PreUpdate
	void updated() {
		updatedAt = LocalDateTime.now();
	}

	public String getUserId() { return userId; }
	public void setUserId(String userId) { this.userId = userId; }
	public String getSubjectName() { return subjectName; }
	public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
	public String getRoomText() { return roomText; }
	public void setRoomText(String roomText) { this.roomText = roomText; }
	public String getAddressText() { return addressText; }
	public void setAddressText(String addressText) { this.addressText = addressText; }
	public String getPlaceId() { return placeId; }
	public void setPlaceId(String placeId) { this.placeId = placeId; }
	public LocalDateTime getStartsAt() { return startsAt; }
	public void setStartsAt(LocalDateTime startsAt) { this.startsAt = startsAt; }
	public LocalDateTime getEndsAt() { return endsAt; }
	public void setEndsAt(LocalDateTime endsAt) { this.endsAt = endsAt; }
	public Integer getReminderMinutesBefore() { return reminderMinutesBefore; }
	public void setReminderMinutesBefore(Integer reminderMinutesBefore) { this.reminderMinutesBefore = reminderMinutesBefore; }
	public String getNote() { return note; }
	public void setNote(String note) { this.note = note; }
	public String getColorHex() { return colorHex; }
	public void setColorHex(String colorHex) { this.colorHex = colorHex; }
	public boolean isCancelled() { return cancelled; }
	public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }
	public LocalDateTime getDeletedAt() { return deletedAt; }
	public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }
}
