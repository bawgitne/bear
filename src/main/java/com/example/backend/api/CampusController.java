package com.example.backend.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.backend.dto.CampusDtos.CampusResponse;
import com.example.backend.dto.CampusDtos.PlaceResponse;
import com.example.backend.service.CampusService;

@RestController
@RequestMapping("/api")
public class CampusController {

	private final CampusService campusService;

	public CampusController(CampusService campusService) {
		this.campusService = campusService;
	}

	@GetMapping("/campuses")
	public List<CampusResponse> campuses() {
		return campusService.campuses();
	}

	@GetMapping("/campuses/{id}/places")
	public List<PlaceResponse> places(@PathVariable String id, @RequestParam(required = false) String query) {
		return campusService.places(id, query);
	}

	@GetMapping("/places/{id}")
	public PlaceResponse place(@PathVariable String id) {
		return campusService.place(id);
	}
}
