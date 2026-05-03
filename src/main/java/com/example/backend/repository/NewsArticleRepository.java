package com.example.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.domain.NewsArticle;

public interface NewsArticleRepository extends JpaRepository<NewsArticle, String> {
	List<NewsArticle> findByStatusOrderByPublishedAtDesc(String status);
	Optional<NewsArticle> findBySlugAndStatus(String slug, String status);
}
