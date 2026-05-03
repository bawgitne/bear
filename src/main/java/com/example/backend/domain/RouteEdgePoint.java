package com.example.backend.domain;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@IdClass(RouteEdgePointId.class)
@Table(name = "route_edge_points")
public class RouteEdgePoint {

	@Id
	@Column(name = "edge_id", columnDefinition = "CHAR(36)")
	private String edgeId;
	@Id
	@Column(name = "point_order")
	private int pointOrder;
	private BigDecimal latitude;
	private BigDecimal longitude;
	@Column(name = "map_x")
	private BigDecimal mapX;
	@Column(name = "map_y")
	private BigDecimal mapY;
	@Column(name = "floor_label")
	private String floorLabel;

	public String getEdgeId() { return edgeId; }
	public int getPointOrder() { return pointOrder; }
	public BigDecimal getLatitude() { return latitude; }
	public BigDecimal getLongitude() { return longitude; }
	public BigDecimal getMapX() { return mapX; }
	public BigDecimal getMapY() { return mapY; }
	public String getFloorLabel() { return floorLabel; }
}
