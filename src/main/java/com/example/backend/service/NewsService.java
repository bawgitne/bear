package com.example.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.backend.dto.NewsDtos.NewsDetailResponse;
import com.example.backend.dto.NewsDtos.NewsListResponse;
import com.example.backend.exception.NotFoundException;
import com.example.backend.repository.NewsArticleRepository;

@Service
public class NewsService {

	private final NewsArticleRepository articles;

	public NewsService(NewsArticleRepository articles) {
		this.articles = articles;
	}

	public List<NewsListResponse> published() {
		return articles.findByStatusOrderByPublishedAtDesc("published").stream().map(NewsListResponse::from).toList();
	}

	public NewsDetailResponse detail(String slug) {
		return articles.findBySlugAndStatus(slug, "published").map(NewsDetailResponse::from)
				.orElseThrow(() -> new NotFoundException("News article not found"));
	}
}
