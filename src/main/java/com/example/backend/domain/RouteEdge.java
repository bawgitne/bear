package com.example.backend.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "route_edges")
public class RouteEdge extends UuidEntity {

	@Column(name = "campus_id", columnDefinition = "CHAR(36)")
	private String campusId;
	@Column(name = "from_node_id", columnDefinition = "CHAR(36)")
	private String fromNodeId;
	@Column(name = "to_node_id", columnDefinition = "CHAR(36)")
	private String toNodeId;
	private String mode;
	@Column(name = "distance_meters")
	private int distanceMeters;
	@Column(name = "estimated_seconds")
	private int estimatedSeconds;
	@Column(name = "is_bidirectional")
	private boolean bidirectional;
	@Column(name = "is_indoor")
	private boolean indoor;
	@Column(name = "is_accessible")
	private boolean accessible;
	@Column(name = "accessibility_notes")
	private String accessibilityNotes;

	public String getCampusId() { return campusId; }
	public String getFromNodeId() { return fromNodeId; }
	public String getToNodeId() { return toNodeId; }
	public String getMode() { return mode; }
	public int getDistanceMeters() { return distanceMeters; }
	public int getEstimatedSeconds() { return estimatedSeconds; }
	public boolean isBidirectional() { return bidirectional; }
	public boolean isIndoor() { return indoor; }
	public boolean isAccessible() { return accessible; }
	public String getAccessibilityNotes() { return accessibilityNotes; }
}
