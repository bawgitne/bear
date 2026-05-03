package com.example.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.domain.NewsCategory;

public interface NewsCategoryRepository extends JpaRepository<NewsCategory, String> {
}
