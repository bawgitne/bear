package com.example.backend.dto;

import java.math.BigDecimal;
import java.time.LocalTime;

import com.example.backend.domain.Campus;
import com.example.backend.domain.CampusPlace;

public final class CampusDtos {
	private CampusDtos() {
	}

	public record CampusResponse(String id, String name, String code, String address, String city, String country,
			BigDecimal centerLatitude, BigDecimal centerLongitude, String mapImageUrl) {
		public static CampusResponse from(Campus campus) {
			return new CampusResponse(campus.getId(), campus.getName(), campus.getCode(), campus.getAddress(),
					campus.getCity(), campus.getCountry(), campus.getCenterLatitude(), campus.getCenterLongitude(),
					campus.getMapImageUrl());
		}
	}

	public record PlaceResponse(String id, String campusId, String parentPlaceId, String type, String name, String code,
			String floorLabel, String description, BigDecimal latitude, BigDecimal longitude, BigDecimal mapX,
			BigDecimal mapY, String iconName, LocalTime openTime, LocalTime closeTime, boolean accessible,
			boolean searchable) {
		public static PlaceResponse from(CampusPlace place) {
			return new PlaceResponse(place.getId(), place.getCampusId(), place.getParentPlaceId(), place.getType(),
					place.getName(), place.getCode(), place.getFloorLabel(), place.getDescription(),
					place.getLatitude(), place.getLongitude(), place.getMapX(), place.getMapY(), place.getIconName(),
					place.getOpenTime(), place.getCloseTime(), place.isAccessible(), place.isSearchable());
		}
	}
}
