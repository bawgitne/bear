package com.example.backend.api;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.backend.dto.RouteDtos.RouteRequest;
import com.example.backend.dto.RouteDtos.RouteResponse;
import com.example.backend.service.RouteService;

@RestController
@RequestMapping("/api/routes")
public class RouteController {

	private final RouteService routeService;

	public RouteController(RouteService routeService) {
		this.routeService = routeService;
	}

	@PostMapping
	public RouteResponse route(@Valid @RequestBody RouteRequest request) {
		return routeService.route(request);
	}
}
