package com.example.backend.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.domain.RouteEdgePoint;
import com.example.backend.domain.RouteEdgePointId;

public interface RouteEdgePointRepository extends JpaRepository<RouteEdgePoint, RouteEdgePointId> {
	List<RouteEdgePoint> findByEdgeIdInOrderByEdgeIdAscPointOrderAsc(Collection<String> edgeIds);
}
