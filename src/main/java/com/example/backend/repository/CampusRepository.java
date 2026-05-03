package com.example.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.domain.Campus;

public interface CampusRepository extends JpaRepository<Campus, String> {
	List<Campus> findByActiveTrueOrderByNameAsc();
}
