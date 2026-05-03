package com.example.backend.dto;

import java.time.LocalDateTime;

import com.example.backend.domain.NewsArticle;

public final class NewsDtos {
	private NewsDtos() {
	}

	public record NewsListResponse(String id, String title, String slug, String summary, String imageUrl,
			LocalDateTime publishedAt) {
		public static NewsListResponse from(NewsArticle article) {
			return new NewsListResponse(article.getId(), article.getTitle(), article.getSlug(), article.getSummary(),
					article.getImageUrl(), article.getPublishedAt());
		}
	}

	public record NewsDetailResponse(String id, String title, String slug, String summary, String body, String imageUrl,
			int viewCount, LocalDateTime publishedAt) {
		public static NewsDetailResponse from(NewsArticle article) {
			return new NewsDetailResponse(article.getId(), article.getTitle(), article.getSlug(), article.getSummary(),
					article.getBody(), article.getImageUrl(), article.getViewCount(), article.getPublishedAt());
		}
	}
}
