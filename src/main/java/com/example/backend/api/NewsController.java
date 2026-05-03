package com.example.backend.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.backend.dto.NewsDtos.NewsDetailResponse;
import com.example.backend.dto.NewsDtos.NewsListResponse;
import com.example.backend.service.NewsService;

@RestController
@RequestMapping("/api/news")
public class NewsController {

	private final NewsService newsService;

	public NewsController(NewsService newsService) {
		this.newsService = newsService;
	}

	@GetMapping
	public List<NewsListResponse> published() {
		return newsService.published();
	}

	@GetMapping("/{slug}")
	public NewsDetailResponse detail(@PathVariable String slug) {
		return newsService.detail(slug);
	}
}
