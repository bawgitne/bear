package com.example.backend.domain;

import java.io.Serializable;
import java.util.Objects;

public class RouteEdgePointId implements Serializable {
	private String edgeId;
	private int pointOrder;

	public RouteEdgePointId() {
	}

	public RouteEdgePointId(String edgeId, int pointOrder) {
		this.edgeId = edgeId;
		this.pointOrder = pointOrder;
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof RouteEdgePointId that)) {
			return false;
		}
		return pointOrder == that.pointOrder && Objects.equals(edgeId, that.edgeId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(edgeId, pointOrder);
	}
}
