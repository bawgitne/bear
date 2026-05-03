package com.example.backend.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import com.example.backend.domain.ManualScheduleItem;

public final class ScheduleDtos {
	private ScheduleDtos() {
	}

	public record ScheduleRequest(
			@NotBlank @Size(max = 190) String subjectName,
			@Size(max = 190) String roomText,
			@Size(max = 500) String addressText,
			String placeId,
			@NotNull LocalDateTime startsAt,
			@NotNull LocalDateTime endsAt,
			@PositiveOrZero Integer reminderMinutesBefore,
			String note,
			@Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "must be a hex color like #2F80ED") String colorHex,
			Boolean cancelled) {
	}

	public record ScheduleResponse(String id, String subjectName, String roomText, String addressText, String placeId,
			LocalDateTime startsAt, LocalDateTime endsAt, Integer reminderMinutesBefore, String note, String colorHex,
			boolean cancelled) {
		public static ScheduleResponse from(ManualScheduleItem item) {
			return new ScheduleResponse(item.getId(), item.getSubjectName(), item.getRoomText(), item.getAddressText(),
					item.getPlaceId(), item.getStartsAt(), item.getEndsAt(), item.getReminderMinutesBefore(),
					item.getNote(), item.getColorHex(), item.isCancelled());
		}
	}
}
