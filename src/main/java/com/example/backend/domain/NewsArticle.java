package com.example.backend.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "news_articles")
public class NewsArticle extends UuidEntity {
	@Column(name = "category_id", columnDefinition = "CHAR(36)")
	private String categoryId;
	@Column(name = "author_user_id", columnDefinition = "CHAR(36)")
	private String authorUserId;
	private String title;
	private String slug;
	private String summary;
	private String body;
	@Column(name = "image_url")
	private String imageUrl;
	private String status;
	@Column(name = "view_count")
	private int viewCount;
	@Column(name = "published_at")
	private LocalDateTime publishedAt;

	public String getCategoryId() { return categoryId; }
	public String getTitle() { return title; }
	public String getSlug() { return slug; }
	public String getSummary() { return summary; }
	public String getBody() { return body; }
	public String getImageUrl() { return imageUrl; }
	public String getStatus() { return status; }
	public int getViewCount() { return viewCount; }
	public LocalDateTime getPublishedAt() { return publishedAt; }
}
