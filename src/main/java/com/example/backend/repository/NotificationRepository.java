package com.example.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.domain.Notification;

public interface NotificationRepository extends JpaRepository<Notification, String> {
	List<Notification> findByUserIdOrderByCreatedAtDesc(String userId);
	Optional<Notification> findByIdAndUserId(String id, String userId);
}
