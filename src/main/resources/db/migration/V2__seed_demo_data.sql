SET @now = CURRENT_TIMESTAMP(6);

INSERT INTO app_users (id, auth_provider_id, email, role, full_name, is_active, created_at, updated_at)
VALUES ('11111111-1111-1111-1111-111111111111', 'demo-user', 'demo@campusmap.local', 'student', 'Demo Student', TRUE, @now, @now);

INSERT INTO student_profiles (user_id, student_code, major, cohort, class_name, faculty, created_at, updated_at)
VALUES ('11111111-1111-1111-1111-111111111111', 'SV-DEMO-001', 'Software Engineering', 'K2026', 'SE-DEMO', 'Information Technology', @now, @now);

INSERT INTO campuses (id, name, code, address, city, country, center_latitude, center_longitude, map_image_url, is_active, created_at, updated_at)
VALUES ('22222222-2222-2222-2222-222222222222', 'CampusMap Demo Campus', 'DEMO', '1 Demo Street', 'Ho Chi Minh City', 'Vietnam', 10.7626220, 106.6601720, 'https://example.com/demo-campus-map.png', TRUE, @now, @now);

INSERT INTO user_preferences (user_id, dark_mode, language_code, default_campus_id, enable_class_notifications, enable_community_notifications, enable_route_history, created_at, updated_at)
VALUES ('11111111-1111-1111-1111-111111111111', FALSE, 'vi', '22222222-2222-2222-2222-222222222222', TRUE, TRUE, TRUE, @now, @now);

INSERT INTO onboarding_states (user_id, completed, completed_at, last_slide_index, updated_at)
VALUES ('11111111-1111-1111-1111-111111111111', TRUE, @now, 3, @now);

INSERT INTO campus_places (id, campus_id, type, name, code, floor_label, description, latitude, longitude, map_x, map_y, icon_name, is_accessible, is_searchable, created_at, updated_at)
VALUES
('33333333-3333-3333-3333-333333333331', '22222222-2222-2222-2222-222222222222', 'building', 'Building D', 'D', NULL, 'Main learning building', 10.7626000, 106.6601000, 0.120000, 0.420000, 'building', TRUE, TRUE, @now, @now),
('33333333-3333-3333-3333-333333333332', '22222222-2222-2222-2222-222222222222', 'room', 'Room D204', 'D204', '2', 'Demo classroom', 10.7626500, 106.6601500, 0.180000, 0.460000, 'door-open', TRUE, TRUE, @now, @now),
('33333333-3333-3333-3333-333333333333', '22222222-2222-2222-2222-222222222222', 'library', 'Central Library', 'LIB', NULL, 'Library and self-study area', 10.7629000, 106.6605000, 0.640000, 0.520000, 'library', TRUE, TRUE, @now, @now);

INSERT INTO route_nodes (id, campus_id, place_id, type, label, floor_label, latitude, longitude, map_x, map_y, is_accessible, created_at, updated_at)
VALUES
('44444444-4444-4444-4444-444444444441', '22222222-2222-2222-2222-222222222222', '33333333-3333-3333-3333-333333333332', 'place_anchor', 'Door of Room D204', '2', 10.7626500, 106.6601500, 0.180000, 0.460000, TRUE, @now, @now),
('44444444-4444-4444-4444-444444444442', '22222222-2222-2222-2222-222222222222', NULL, 'stairs', 'Building D stairs', '1', 10.7626800, 106.6601800, 0.250000, 0.470000, TRUE, @now, @now),
('44444444-4444-4444-4444-444444444443', '22222222-2222-2222-2222-222222222222', NULL, 'intersection', 'Main yard intersection', NULL, 10.7627600, 106.6602600, 0.420000, 0.500000, TRUE, @now, @now),
('44444444-4444-4444-4444-444444444444', '22222222-2222-2222-2222-222222222222', '33333333-3333-3333-3333-333333333333', 'place_anchor', 'Library entrance', NULL, 10.7629000, 106.6605000, 0.640000, 0.520000, TRUE, @now, @now);

INSERT INTO route_edges (id, campus_id, from_node_id, to_node_id, mode, distance_meters, estimated_seconds, is_bidirectional, is_indoor, is_accessible, accessibility_notes, created_at)
VALUES
('55555555-5555-5555-5555-555555555551', '22222222-2222-2222-2222-222222222222', '44444444-4444-4444-4444-444444444441', '44444444-4444-4444-4444-444444444442', 'walk', 40, 60, TRUE, TRUE, TRUE, NULL, @now),
('55555555-5555-5555-5555-555555555552', '22222222-2222-2222-2222-222222222222', '44444444-4444-4444-4444-444444444442', '44444444-4444-4444-4444-444444444443', 'walk', 120, 100, TRUE, FALSE, TRUE, NULL, @now),
('55555555-5555-5555-5555-555555555553', '22222222-2222-2222-2222-222222222222', '44444444-4444-4444-4444-444444444443', '44444444-4444-4444-4444-444444444444', 'walk', 180, 160, TRUE, FALSE, TRUE, NULL, @now);

INSERT INTO route_edge_points (edge_id, point_order, map_x, map_y, created_at)
VALUES
('55555555-5555-5555-5555-555555555551', 1, 0.180000, 0.460000, @now),
('55555555-5555-5555-5555-555555555551', 2, 0.250000, 0.470000, @now),
('55555555-5555-5555-5555-555555555552', 1, 0.250000, 0.470000, @now),
('55555555-5555-5555-5555-555555555552', 2, 0.420000, 0.500000, @now),
('55555555-5555-5555-5555-555555555553', 1, 0.420000, 0.500000, @now),
('55555555-5555-5555-5555-555555555553', 2, 0.640000, 0.520000, @now);

INSERT INTO manual_schedule_items (id, user_id, subject_name, room_text, address_text, place_id, starts_at, ends_at, reminder_minutes_before, note, color_hex, is_cancelled, created_at, updated_at)
VALUES ('66666666-6666-6666-6666-666666666666', '11111111-1111-1111-1111-111111111111', 'Mobile Backend', 'D204', NULL, '33333333-3333-3333-3333-333333333332', '2026-05-01 09:00:00', '2026-05-01 11:00:00', 15, 'Seed demo class', '#2F80ED', FALSE, @now, @now);

INSERT INTO news_categories (id, name, slug, color_hex, created_at)
VALUES ('77777777-7777-7777-7777-777777777777', 'Campus News', 'campus-news', '#27AE60', @now);

INSERT INTO news_articles (id, category_id, author_user_id, title, slug, summary, body, image_url, status, view_count, published_at, created_at, updated_at)
VALUES ('88888888-8888-8888-8888-888888888888', '77777777-7777-7777-7777-777777777777', '11111111-1111-1111-1111-111111111111', 'Welcome to CampusMap', 'welcome-to-campusmap', 'Demo article for the CampusMap backend.', 'This article is seeded so clients can test the news API immediately.', NULL, 'published', 0, @now, @now, @now);

INSERT INTO notifications (id, user_id, type, title, body, deep_link, payload, created_at)
VALUES ('99999999-9999-9999-9999-999999999999', '11111111-1111-1111-1111-111111111111', 'class_alert', 'Class reminder', 'Mobile Backend starts today in D204.', 'campusmap://schedule/66666666-6666-6666-6666-666666666666', JSON_OBJECT('scheduleItemId', '66666666-6666-6666-6666-666666666666'), @now);
