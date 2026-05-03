CREATE TABLE app_users (
  id CHAR(36) PRIMARY KEY,
  auth_provider_id VARCHAR(190) NOT NULL UNIQUE,
  email VARCHAR(190) UNIQUE,
  phone VARCHAR(40) UNIQUE,
  role VARCHAR(30) NOT NULL,
  full_name VARCHAR(190) NOT NULL,
  avatar_url VARCHAR(500),
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  deleted_at DATETIME(6)
);

CREATE TABLE student_profiles (
  user_id CHAR(36) PRIMARY KEY,
  student_code VARCHAR(80) NOT NULL UNIQUE,
  major VARCHAR(190),
  cohort VARCHAR(80),
  class_name VARCHAR(120),
  faculty VARCHAR(190),
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  CONSTRAINT fk_student_profiles_user FOREIGN KEY (user_id) REFERENCES app_users(id)
);

CREATE TABLE campuses (
  id CHAR(36) PRIMARY KEY,
  name VARCHAR(190) NOT NULL,
  code VARCHAR(80) NOT NULL UNIQUE,
  address VARCHAR(500),
  city VARCHAR(120),
  country VARCHAR(120),
  center_latitude DECIMAL(10,7),
  center_longitude DECIMAL(10,7),
  map_image_url VARCHAR(500),
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL
);

CREATE TABLE user_preferences (
  user_id CHAR(36) PRIMARY KEY,
  dark_mode BOOLEAN NOT NULL DEFAULT FALSE,
  language_code VARCHAR(10) NOT NULL DEFAULT 'vi',
  default_campus_id CHAR(36),
  enable_class_notifications BOOLEAN NOT NULL DEFAULT TRUE,
  enable_community_notifications BOOLEAN NOT NULL DEFAULT TRUE,
  enable_route_history BOOLEAN NOT NULL DEFAULT TRUE,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  CONSTRAINT fk_user_preferences_user FOREIGN KEY (user_id) REFERENCES app_users(id),
  CONSTRAINT fk_user_preferences_campus FOREIGN KEY (default_campus_id) REFERENCES campuses(id)
);

CREATE TABLE onboarding_states (
  user_id CHAR(36) PRIMARY KEY,
  completed BOOLEAN NOT NULL DEFAULT FALSE,
  completed_at DATETIME(6),
  last_slide_index INT NOT NULL DEFAULT 0,
  updated_at DATETIME(6) NOT NULL,
  CONSTRAINT fk_onboarding_states_user FOREIGN KEY (user_id) REFERENCES app_users(id)
);

CREATE TABLE campus_places (
  id CHAR(36) PRIMARY KEY,
  campus_id CHAR(36) NOT NULL,
  parent_place_id CHAR(36),
  type VARCHAR(40) NOT NULL,
  name VARCHAR(190) NOT NULL,
  code VARCHAR(80),
  floor_label VARCHAR(40),
  description TEXT,
  latitude DECIMAL(10,7),
  longitude DECIMAL(10,7),
  map_x DECIMAL(8,6),
  map_y DECIMAL(8,6),
  icon_name VARCHAR(80),
  open_time TIME,
  close_time TIME,
  is_accessible BOOLEAN NOT NULL DEFAULT TRUE,
  is_searchable BOOLEAN NOT NULL DEFAULT TRUE,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  CONSTRAINT fk_campus_places_campus FOREIGN KEY (campus_id) REFERENCES campuses(id),
  CONSTRAINT fk_campus_places_parent FOREIGN KEY (parent_place_id) REFERENCES campus_places(id)
);
CREATE INDEX idx_campus_places_campus_name ON campus_places(campus_id, name);
CREATE INDEX idx_campus_places_search ON campus_places(name);

CREATE TABLE route_nodes (
  id CHAR(36) PRIMARY KEY,
  campus_id CHAR(36) NOT NULL,
  place_id CHAR(36),
  type VARCHAR(40) NOT NULL,
  label VARCHAR(190),
  floor_label VARCHAR(40),
  latitude DECIMAL(10,7),
  longitude DECIMAL(10,7),
  map_x DECIMAL(8,6),
  map_y DECIMAL(8,6),
  is_accessible BOOLEAN NOT NULL DEFAULT TRUE,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  CONSTRAINT fk_route_nodes_campus FOREIGN KEY (campus_id) REFERENCES campuses(id),
  CONSTRAINT fk_route_nodes_place FOREIGN KEY (place_id) REFERENCES campus_places(id)
);
CREATE INDEX idx_route_nodes_campus ON route_nodes(campus_id);
CREATE INDEX idx_route_nodes_place ON route_nodes(place_id);

CREATE TABLE route_edges (
  id CHAR(36) PRIMARY KEY,
  campus_id CHAR(36) NOT NULL,
  from_node_id CHAR(36) NOT NULL,
  to_node_id CHAR(36) NOT NULL,
  mode VARCHAR(40) NOT NULL,
  distance_meters INT NOT NULL,
  estimated_seconds INT NOT NULL,
  is_bidirectional BOOLEAN NOT NULL DEFAULT TRUE,
  is_indoor BOOLEAN NOT NULL DEFAULT FALSE,
  is_accessible BOOLEAN NOT NULL DEFAULT TRUE,
  accessibility_notes TEXT,
  created_at DATETIME(6) NOT NULL,
  CONSTRAINT fk_route_edges_campus FOREIGN KEY (campus_id) REFERENCES campuses(id),
  CONSTRAINT fk_route_edges_from FOREIGN KEY (from_node_id) REFERENCES route_nodes(id),
  CONSTRAINT fk_route_edges_to FOREIGN KEY (to_node_id) REFERENCES route_nodes(id)
);
CREATE INDEX idx_route_edges_from ON route_edges(from_node_id);
CREATE INDEX idx_route_edges_to ON route_edges(to_node_id);

CREATE TABLE route_edge_points (
  edge_id CHAR(36) NOT NULL,
  point_order INT NOT NULL,
  latitude DECIMAL(10,7),
  longitude DECIMAL(10,7),
  map_x DECIMAL(8,6),
  map_y DECIMAL(8,6),
  floor_label VARCHAR(40),
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (edge_id, point_order),
  CONSTRAINT fk_route_edge_points_edge FOREIGN KEY (edge_id) REFERENCES route_edges(id)
);
CREATE INDEX idx_route_edge_points_order ON route_edge_points(edge_id, point_order);

CREATE TABLE saved_places (
  user_id CHAR(36) NOT NULL,
  place_id CHAR(36) NOT NULL,
  label VARCHAR(190),
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (user_id, place_id),
  CONSTRAINT fk_saved_places_user FOREIGN KEY (user_id) REFERENCES app_users(id),
  CONSTRAINT fk_saved_places_place FOREIGN KEY (place_id) REFERENCES campus_places(id)
);

CREATE TABLE navigation_history (
  id CHAR(36) PRIMARY KEY,
  user_id CHAR(36) NOT NULL,
  campus_id CHAR(36) NOT NULL,
  origin_place_id CHAR(36),
  destination_place_id CHAR(36),
  query_text VARCHAR(500),
  mode VARCHAR(40),
  distance_meters INT,
  estimated_seconds INT,
  started_at DATETIME(6) NOT NULL,
  ended_at DATETIME(6),
  CONSTRAINT fk_navigation_history_user FOREIGN KEY (user_id) REFERENCES app_users(id),
  CONSTRAINT fk_navigation_history_campus FOREIGN KEY (campus_id) REFERENCES campuses(id),
  CONSTRAINT fk_navigation_history_origin FOREIGN KEY (origin_place_id) REFERENCES campus_places(id),
  CONSTRAINT fk_navigation_history_destination FOREIGN KEY (destination_place_id) REFERENCES campus_places(id)
);
CREATE INDEX idx_navigation_history_user_started ON navigation_history(user_id, started_at);

CREATE TABLE manual_schedule_items (
  id CHAR(36) PRIMARY KEY,
  user_id CHAR(36) NOT NULL,
  subject_name VARCHAR(190) NOT NULL,
  room_text VARCHAR(190),
  address_text VARCHAR(500),
  place_id CHAR(36),
  starts_at DATETIME(6) NOT NULL,
  ends_at DATETIME(6) NOT NULL,
  reminder_minutes_before INT,
  note TEXT,
  color_hex VARCHAR(7),
  is_cancelled BOOLEAN NOT NULL DEFAULT FALSE,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  deleted_at DATETIME(6),
  CONSTRAINT fk_manual_schedule_items_user FOREIGN KEY (user_id) REFERENCES app_users(id),
  CONSTRAINT fk_manual_schedule_items_place FOREIGN KEY (place_id) REFERENCES campus_places(id)
);
CREATE INDEX idx_manual_schedule_items_user_starts ON manual_schedule_items(user_id, starts_at);

CREATE TABLE manual_schedule_reminders (
  id CHAR(36) PRIMARY KEY,
  schedule_item_id CHAR(36) NOT NULL,
  user_id CHAR(36) NOT NULL,
  scheduled_for DATETIME(6) NOT NULL,
  status VARCHAR(40) NOT NULL,
  sent_at DATETIME(6),
  failure_count INT NOT NULL DEFAULT 0,
  last_error TEXT,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  CONSTRAINT fk_manual_schedule_reminders_item FOREIGN KEY (schedule_item_id) REFERENCES manual_schedule_items(id),
  CONSTRAINT fk_manual_schedule_reminders_user FOREIGN KEY (user_id) REFERENCES app_users(id)
);
CREATE INDEX idx_manual_schedule_reminders_due ON manual_schedule_reminders(status, scheduled_for);

CREATE TABLE news_categories (
  id CHAR(36) PRIMARY KEY,
  name VARCHAR(190) NOT NULL,
  slug VARCHAR(190) NOT NULL UNIQUE,
  color_hex VARCHAR(7),
  created_at DATETIME(6) NOT NULL
);

CREATE TABLE news_articles (
  id CHAR(36) PRIMARY KEY,
  category_id CHAR(36),
  author_user_id CHAR(36),
  title VARCHAR(250) NOT NULL,
  slug VARCHAR(190) NOT NULL UNIQUE,
  summary TEXT,
  body TEXT,
  image_url VARCHAR(500),
  status VARCHAR(40) NOT NULL,
  view_count INT NOT NULL DEFAULT 0,
  published_at DATETIME(6),
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  CONSTRAINT fk_news_articles_category FOREIGN KEY (category_id) REFERENCES news_categories(id),
  CONSTRAINT fk_news_articles_author FOREIGN KEY (author_user_id) REFERENCES app_users(id)
);
CREATE INDEX idx_news_articles_status_published ON news_articles(status, published_at);

CREATE TABLE news_article_reads (
  user_id CHAR(36) NOT NULL,
  article_id CHAR(36) NOT NULL,
  read_at DATETIME(6) NOT NULL,
  PRIMARY KEY (user_id, article_id),
  CONSTRAINT fk_news_article_reads_user FOREIGN KEY (user_id) REFERENCES app_users(id),
  CONSTRAINT fk_news_article_reads_article FOREIGN KEY (article_id) REFERENCES news_articles(id)
);

CREATE TABLE notifications (
  id CHAR(36) PRIMARY KEY,
  user_id CHAR(36) NOT NULL,
  type VARCHAR(40) NOT NULL,
  title VARCHAR(190) NOT NULL,
  body TEXT,
  deep_link VARCHAR(500),
  payload JSON,
  read_at DATETIME(6),
  created_at DATETIME(6) NOT NULL,
  CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES app_users(id)
);
CREATE INDEX idx_notifications_user_created ON notifications(user_id, created_at);
CREATE INDEX idx_notifications_user_unread ON notifications(user_id, read_at, created_at);
