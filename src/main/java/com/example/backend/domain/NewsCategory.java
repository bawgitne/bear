package com.example.backend.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "news_categories")
public class NewsCategory extends UuidEntity {
	private String name;
	private String slug;
	@Column(name = "color_hex")
	private String colorHex;

	public String getName() { return name; }
	public String getSlug() { return slug; }
	public String getColorHex() { return colorHex; }
}
