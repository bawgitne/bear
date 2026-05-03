package com.example.backend.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "campuses")
public class Campus extends UuidEntity {

	private String name;
	private String code;
	private String address;
	private String city;
	private String country;
	@Column(name = "center_latitude")
	private BigDecimal centerLatitude;
	@Column(name = "center_longitude")
	private BigDecimal centerLongitude;
	@Column(name = "map_image_url")
	private String mapImageUrl;
	@Column(name = "is_active")
	private boolean active;
	@Column(name = "created_at")
	private LocalDateTime createdAt;
	@Column(name = "updated_at")
	private LocalDateTime updatedAt;

	public String getName() { return name; }
	public String getCode() { return code; }
	public String getAddress() { return address; }
	public String getCity() { return city; }
	public String getCountry() { return country; }
	public BigDecimal getCenterLatitude() { return centerLatitude; }
	public BigDecimal getCenterLongitude() { return centerLongitude; }
	public String getMapImageUrl() { return mapImageUrl; }
	public boolean isActive() { return active; }
}
