package com.example.backend.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.domain.ManualScheduleItem;

public interface ManualScheduleItemRepository extends JpaRepository<ManualScheduleItem, String> {
	List<ManualScheduleItem> findByUserIdAndDeletedAtIsNullAndStartsAtGreaterThanEqualAndStartsAtLessThanOrderByStartsAtAsc(
			String userId, LocalDateTime start, LocalDateTime end);
	Optional<ManualScheduleItem> findByIdAndUserIdAndDeletedAtIsNull(String id, String userId);
}
