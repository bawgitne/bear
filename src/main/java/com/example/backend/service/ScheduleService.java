package com.example.backend.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend.domain.ManualScheduleItem;
import com.example.backend.dto.ScheduleDtos.ScheduleRequest;
import com.example.backend.dto.ScheduleDtos.ScheduleResponse;
import com.example.backend.exception.BadRequestException;
import com.example.backend.exception.NotFoundException;
import com.example.backend.repository.ManualScheduleItemRepository;

@Service
public class ScheduleService {

	private final ManualScheduleItemRepository schedules;

	public ScheduleService(ManualScheduleItemRepository schedules) {
		this.schedules = schedules;
	}

	public List<ScheduleResponse> byDate(String userId, LocalDate date) {
		LocalDateTime start = date.atStartOfDay();
		LocalDateTime end = date.plusDays(1).atStartOfDay();
		return schedules.findByUserIdAndDeletedAtIsNullAndStartsAtGreaterThanEqualAndStartsAtLessThanOrderByStartsAtAsc(
						userId, start, end)
				.stream().map(ScheduleResponse::from).toList();
	}

	@Transactional
	public ScheduleResponse create(String userId, ScheduleRequest request) {
		validateTimes(request);
		ManualScheduleItem item = new ManualScheduleItem();
		item.setUserId(userId);
		apply(item, request);
		return ScheduleResponse.from(schedules.save(item));
	}

	@Transactional
	public ScheduleResponse update(String userId, String id, ScheduleRequest request) {
		validateTimes(request);
		ManualScheduleItem item = schedules.findByIdAndUserIdAndDeletedAtIsNull(id, userId)
				.orElseThrow(() -> new NotFoundException("Schedule item not found"));
		apply(item, request);
		return ScheduleResponse.from(schedules.save(item));
	}

	@Transactional
	public void delete(String userId, String id) {
		ManualScheduleItem item = schedules.findByIdAndUserIdAndDeletedAtIsNull(id, userId)
				.orElseThrow(() -> new NotFoundException("Schedule item not found"));
		item.setDeletedAt(LocalDateTime.now());
		schedules.save(item);
	}

	private void apply(ManualScheduleItem item, ScheduleRequest request) {
		item.setSubjectName(request.subjectName());
		item.setRoomText(request.roomText());
		item.setAddressText(request.addressText());
		item.setPlaceId(request.placeId());
		item.setStartsAt(request.startsAt());
		item.setEndsAt(request.endsAt());
		item.setReminderMinutesBefore(request.reminderMinutesBefore());
		item.setNote(request.note());
		item.setColorHex(request.colorHex());
		item.setCancelled(Boolean.TRUE.equals(request.cancelled()));
	}

	private void validateTimes(ScheduleRequest request) {
		if (!request.endsAt().isAfter(request.startsAt())) {
			throw new BadRequestException("endsAt must be after startsAt");
		}
	}
}
