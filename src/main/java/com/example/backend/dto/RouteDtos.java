package com.example.backend.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.NotBlank;

public final class RouteDtos {
	private RouteDtos() {
	}

	public record RouteRequest(
			@NotBlank String originPlaceId,
			@NotBlank String destinationPlaceId,
			@NotBlank String mode) {
	}

	public record RouteResponse(int distanceMeters, int estimatedSeconds, List<RouteEdgeResponse> edges) {
	}

	public record RouteEdgeResponse(String edgeId, String fromNodeId, String toNodeId, String instruction,
			List<RoutePointResponse> points) {
	}

	public record RoutePointResponse(BigDecimal latitude, BigDecimal longitude, BigDecimal mapX, BigDecimal mapY,
			String floorLabel) {
	}
}
