package com.example.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.backend.domain.CampusPlace;
import com.example.backend.dto.CampusDtos.CampusResponse;
import com.example.backend.dto.CampusDtos.PlaceResponse;
import com.example.backend.exception.NotFoundException;
import com.example.backend.repository.CampusPlaceRepository;
import com.example.backend.repository.CampusRepository;

@Service
public class CampusService {

	private final CampusRepository campuses;
	private final CampusPlaceRepository places;

	public CampusService(CampusRepository campuses, CampusPlaceRepository places) {
		this.campuses = campuses;
		this.places = places;
	}

	public List<CampusResponse> campuses() {
		return campuses.findByActiveTrueOrderByNameAsc().stream().map(CampusResponse::from).toList();
	}

	public List<PlaceResponse> places(String campusId, String query) {
		List<CampusPlace> result = query == null || query.isBlank()
				? places.findByCampusIdAndSearchableTrueOrderByNameAsc(campusId)
				: places.findByCampusIdAndSearchableTrueAndNameContainingIgnoreCaseOrderByNameAsc(campusId, query.trim());
		return result.stream().map(PlaceResponse::from).toList();
	}

	public PlaceResponse place(String id) {
		return places.findById(id).map(PlaceResponse::from)
				.orElseThrow(() -> new NotFoundException("Place not found"));
	}
}
