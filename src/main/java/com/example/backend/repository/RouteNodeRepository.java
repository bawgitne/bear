package com.example.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.domain.RouteNode;

public interface RouteNodeRepository extends JpaRepository<RouteNode, String> {
	List<RouteNode> findByCampusId(String campusId);
	List<RouteNode> findByPlaceId(String placeId);
}
