package com.example.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.domain.CampusPlace;

public interface CampusPlaceRepository extends JpaRepository<CampusPlace, String> {
	List<CampusPlace> findByCampusIdAndSearchableTrueOrderByNameAsc(String campusId);
	List<CampusPlace> findByCampusIdAndSearchableTrueAndNameContainingIgnoreCaseOrderByNameAsc(String campusId, String query);
}
