package com.example.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.domain.RouteEdge;

public interface RouteEdgeRepository extends JpaRepository<RouteEdge, String> {
	List<RouteEdge> findByCampusIdAndMode(String campusId, String mode);
}
