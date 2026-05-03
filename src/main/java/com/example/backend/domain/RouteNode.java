package com.example.backend.domain;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "route_nodes")
public class RouteNode extends UuidEntity {

	@Column(name = "campus_id", columnDefinition = "CHAR(36)")
	private String campusId;
	@Column(name = "place_id", columnDefinition = "CHAR(36)")
	private String placeId;
	private String type;
	private String label;
	@Column(name = "floor_label")
	private String floorLabel;
	private BigDecimal latitude;
	private BigDecimal longitude;
	@Column(name = "map_x")
	private BigDecimal mapX;
	@Column(name = "map_y")
	private BigDecimal mapY;
	@Column(name = "is_accessible")
	private boolean accessible;

	public String getCampusId() { return campusId; }
	public String getPlaceId() { return placeId; }
	public String getType() { return type; }
	public String getLabel() { return label; }
	public String getFloorLabel() { return floorLabel; }
	public BigDecimal getMapX() { return mapX; }
	public BigDecimal getMapY() { return mapY; }
	public boolean isAccessible() { return accessible; }
}
