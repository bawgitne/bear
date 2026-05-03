package com.example.backend.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "campus_places")
public class CampusPlace extends UuidEntity {

	@Column(name = "campus_id", columnDefinition = "CHAR(36)")
	private String campusId;
	@Column(name = "parent_place_id", columnDefinition = "CHAR(36)")
	private String parentPlaceId;
	private String type;
	private String name;
	private String code;
	@Column(name = "floor_label")
	private String floorLabel;
	private String description;
	private BigDecimal latitude;
	private BigDecimal longitude;
	@Column(name = "map_x")
	private BigDecimal mapX;
	@Column(name = "map_y")
	private BigDecimal mapY;
	@Column(name = "icon_name")
	private String iconName;
	@Column(name = "open_time")
	private LocalTime openTime;
	@Column(name = "close_time")
	private LocalTime closeTime;
	@Column(name = "is_accessible")
	private boolean accessible;
	@Column(name = "is_searchable")
	private boolean searchable;
	@Column(name = "created_at")
	private LocalDateTime createdAt;
	@Column(name = "updated_at")
	private LocalDateTime updatedAt;

	public String getCampusId() { return campusId; }
	public String getParentPlaceId() { return parentPlaceId; }
	public String getType() { return type; }
	public String getName() { return name; }
	public String getCode() { return code; }
	public String getFloorLabel() { return floorLabel; }
	public String getDescription() { return description; }
	public BigDecimal getLatitude() { return latitude; }
	public BigDecimal getLongitude() { return longitude; }
	public BigDecimal getMapX() { return mapX; }
	public BigDecimal getMapY() { return mapY; }
	public String getIconName() { return iconName; }
	public LocalTime getOpenTime() { return openTime; }
	public LocalTime getCloseTime() { return closeTime; }
	public boolean isAccessible() { return accessible; }
	public boolean isSearchable() { return searchable; }
}
