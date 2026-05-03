# CampusMap Database Schema

Tài liệu này mô tả schema database và ý nghĩa nghiệp vụ để dev backend có thể build API cho app CampusMap/Camapus.

Phạm vi hiện tại:

- Tài khoản sinh viên và hồ sơ cá nhân.
- Campus, địa điểm, bản đồ và dẫn đường.
- Lịch học thủ công đơn giản: sinh viên nhập tên môn, phòng/địa chỉ, giờ học.
- QR, tin tức, cộng đồng, thông báo, thiết bị và widget trang chủ.

Database đề xuất: PostgreSQL hoặc Supabase. Nếu dùng Firebase/Firestore thì có thể chuyển mỗi nhóm bảng thành collection tương ứng, nhưng quan hệ vẫn nên giữ theo logic trong tài liệu này.

## Cách Đọc Schema

Các bảng dùng `UUID` làm primary key để dễ đồng bộ giữa client, backend và Supabase/Firebase. Các field `created_at`, `updated_at`, `deleted_at` phục vụ audit, sync và soft delete.

Với các bảng có dữ liệu riêng tư theo user, backend phải filter theo `user_id`. Nếu dùng Supabase nên bật Row Level Security cho các bảng như `manual_schedule_items`, `saved_places`, `navigation_history`, `notifications`, `user_devices`, `home_widgets`.

## Tổng Quan Nhóm Dữ Liệu

| Nhóm | Bảng chính | Ý nghĩa |
|---|---|---|
| Identity / Account | `app_users`, `student_profiles`, `user_preferences`, `onboarding_states` | Quản lý user, hồ sơ sinh viên, cài đặt cá nhân |
| Campus / Map | `campuses`, `campus_places`, `route_nodes`, `route_edges`, `route_edge_points` | Dữ liệu bản đồ, địa điểm và graph dẫn đường |
| Manual Schedule | `manual_schedule_items`, `manual_schedule_reminders` | Lịch học do user tự nhập, không import TKB phức tạp |
| QR | `qr_passes`, `qr_scan_events` | QR sinh viên/thư viện/check-in và lịch sử quét |
| News | `news_categories`, `news_articles`, `news_article_reads` | Tin tức và trạng thái đã đọc |
| Community | `community_posts`, `community_comments`, `community_reactions` | Bài đăng, bình luận, lượt thích |
| Notifications | `notifications` | Inbox thông báo trong app |
| Device / Widget | `user_devices`, `home_widgets` | Push token và cấu hình widget/trang chủ |

## Identity / Account

### `app_users`

Lưu tài khoản chính của người dùng. Bảng này là gốc cho hầu hết dữ liệu cá nhân.

| Field | Type | Giải thích |
|---|---|---|
| `id` | UUID | Primary key nội bộ |
| `auth_provider_id` | Text | ID từ Supabase Auth/Firebase Auth, unique |
| `email` | Text | Email đăng nhập, unique, nullable |
| `phone` | Text | Số điện thoại, unique, nullable |
| `role` | Enum | `student`, `lecturer`, `staff`, `admin` |
| `full_name` | Text | Tên hiển thị trong app |
| `avatar_url` | Text | Ảnh đại diện |
| `is_active` | Boolean | Có cho phép đăng nhập/sử dụng không |
| `created_at` | Timestamp | Thời điểm tạo |
| `updated_at` | Timestamp | Thời điểm cập nhật |
| `deleted_at` | Timestamp | Soft delete |

Backend dùng bảng này để map user từ hệ thống auth sang dữ liệu app. Không nên để client tự sửa `role`.

### `student_profiles`

Lưu thông tin riêng của sinh viên. Quan hệ 1-1 với `app_users`.

| Field | Type | Giải thích |
|---|---|---|
| `user_id` | UUID | PK, FK tới `app_users.id` |
| `student_code` | Text | Mã sinh viên, unique |
| `major` | Text | Ngành học |
| `cohort` | Text | Khóa |
| `class_name` | Text | Lớp niên chế |
| `faculty` | Text | Khoa |
| `created_at` | Timestamp | Thời điểm tạo |
| `updated_at` | Timestamp | Thời điểm cập nhật |

### `user_preferences`

Lưu cài đặt cá nhân của user.

| Field | Type | Giải thích |
|---|---|---|
| `user_id` | UUID | PK, FK tới `app_users.id` |
| `dark_mode` | Boolean | Bật/tắt dark mode |
| `language_code` | Text | Ngôn ngữ, mặc định `vi` |
| `default_campus_id` | UUID | Campus mặc định của user |
| `enable_class_notifications` | Boolean | Bật nhắc lịch học thủ công |
| `enable_community_notifications` | Boolean | Bật thông báo cộng đồng |
| `enable_route_history` | Boolean | Cho phép lưu lịch sử dẫn đường |
| `created_at` | Timestamp | Thời điểm tạo |
| `updated_at` | Timestamp | Thời điểm cập nhật |

### `onboarding_states`

Lưu trạng thái onboarding để biết user đã xem màn giới thiệu chưa.

| Field | Type | Giải thích |
|---|---|---|
| `user_id` | UUID | PK, FK tới `app_users.id` |
| `completed` | Boolean | Đã hoàn thành onboarding |
| `completed_at` | Timestamp | Thời điểm hoàn thành |
| `last_slide_index` | Integer | Slide cuối đã xem |
| `updated_at` | Timestamp | Thời điểm cập nhật |

## Campus / Map

### `campuses`

Lưu từng campus/trường/cơ sở.

| Field | Type | Giải thích |
|---|---|---|
| `id` | UUID | Primary key |
| `name` | Text | Tên campus |
| `code` | Text | Mã campus, unique |
| `address` | Text | Địa chỉ |
| `city` | Text | Thành phố |
| `country` | Text | Quốc gia |
| `center_latitude` | Decimal | Tọa độ trung tâm |
| `center_longitude` | Decimal | Tọa độ trung tâm |
| `map_image_url` | Text | Ảnh/sơ đồ nền của campus |
| `is_active` | Boolean | Campus còn hoạt động |
| `created_at` | Timestamp | Thời điểm tạo |
| `updated_at` | Timestamp | Thời điểm cập nhật |

### `campus_places`

Lưu địa điểm người dùng có thể tìm kiếm hoặc chọn làm điểm đến: tòa nhà, phòng học, thư viện, canteen, bãi xe, hội trường.

| Field | Type | Giải thích |
|---|---|---|
| `id` | UUID | Primary key |
| `campus_id` | UUID | FK tới `campuses.id` |
| `parent_place_id` | UUID | Địa điểm cha, ví dụ phòng thuộc tòa nhà |
| `type` | Enum | `building`, `room`, `hall`, `canteen`, `library`, `parking`, ... |
| `name` | Text | Tên địa điểm |
| `code` | Text | Mã phòng/tòa nhà |
| `floor_label` | Text | Tầng |
| `description` | Text | Mô tả |
| `latitude` | Decimal | Tọa độ GPS |
| `longitude` | Decimal | Tọa độ GPS |
| `map_x` | Decimal | Tọa độ X trên ảnh map, từ 0 đến 1 |
| `map_y` | Decimal | Tọa độ Y trên ảnh map, từ 0 đến 1 |
| `icon_name` | Text | Icon app dùng để hiển thị |
| `open_time` | Time | Giờ mở cửa |
| `close_time` | Time | Giờ đóng cửa |
| `is_accessible` | Boolean | Có hỗ trợ tiếp cận |
| `is_searchable` | Boolean | Có xuất hiện trong search |
| `created_at` | Timestamp | Thời điểm tạo |
| `updated_at` | Timestamp | Thời điểm cập nhật |

Backend dùng `campus_places` cho API search địa điểm, chi tiết địa điểm, và liên kết lịch học thủ công với phòng học có sẵn.

### Routing Graph: `route_nodes`, `route_edges`, `route_edge_points`

Phần dẫn đường không nên nối trực tiếp `campus_places` với nhau, vì một tuyến đi thật thường gồm nhiều điểm nối: cổng tòa nhà, ngã rẽ, hành lang, cầu thang, thang máy, lối qua đường.

Mô hình đúng:

- `campus_places` là địa điểm người dùng thấy: Phòng A101, Thư viện, Canteen.
- `route_nodes` là các điểm nối trên graph: cửa vào, ngã rẽ, cầu thang, waypoint.
- `route_edges` là đoạn đường nối 2 `route_nodes`.
- `route_edge_points` là các điểm chi tiết theo thứ tự để vẽ hình dạng của một edge trên bản đồ.
- Tuyến đường backend trả về cho app là một danh sách `route_edges` đã sắp thứ tự. Mỗi edge có thể kèm `route_edge_points` để app vẽ polyline.

Ví dụ: đi từ `Phòng D204` tới `Thư viện` có thể là:

`place D204 -> node cửa phòng -> edge hành lang -> node cầu thang -> edge sân trường -> node cửa thư viện -> place Thư viện`

### `route_nodes`

Lưu điểm nối trong graph dẫn đường.

| Field | Type | Giải thích |
|---|---|---|
| `id` | UUID | Primary key |
| `campus_id` | UUID | FK tới `campuses.id` |
| `place_id` | UUID | Optional, FK tới `campus_places.id` nếu node là điểm neo của một địa điểm |
| `type` | Enum | `place_anchor`, `intersection`, `entrance`, `door`, `stairs`, `elevator`, `waypoint`, `crosswalk`, `other` |
| `label` | Text | Tên nội bộ, ví dụ `Cửa chính nhà D` |
| `floor_label` | Text | Tầng, hữu ích cho indoor map |
| `latitude` | Decimal | Tọa độ GPS |
| `longitude` | Decimal | Tọa độ GPS |
| `map_x` | Decimal | Tọa độ X trên ảnh map, từ 0 đến 1 |
| `map_y` | Decimal | Tọa độ Y trên ảnh map, từ 0 đến 1 |
| `is_accessible` | Boolean | Node có phù hợp đường accessible không |
| `created_at` | Timestamp | Thời điểm tạo |
| `updated_at` | Timestamp | Thời điểm cập nhật |

Ý nghĩa backend: thuật toán tìm đường như Dijkstra/A* chạy trên `route_nodes` và `route_edges`. Khi user chọn một `campus_place`, backend tìm node `place_anchor` gần nhất hoặc node có `place_id` tương ứng để bắt đầu/kết thúc route.

### `route_edges`

Lưu đoạn đường nối giữa 2 node.

| Field | Type | Giải thích |
|---|---|---|
| `id` | UUID | Primary key |
| `campus_id` | UUID | FK tới `campuses.id` |
| `from_node_id` | UUID | Node bắt đầu |
| `to_node_id` | UUID | Node kết thúc |
| `mode` | Enum | `walk`, `bike`, `shuttle`, `accessible` |
| `distance_meters` | Integer | Độ dài đoạn đường |
| `estimated_seconds` | Integer | Thời gian đi đoạn này |
| `is_bidirectional` | Boolean | Có đi được hai chiều không |
| `is_indoor` | Boolean | Đoạn này nằm trong nhà |
| `is_accessible` | Boolean | Có phù hợp route accessible |
| `accessibility_notes` | Text | Ghi chú như có dốc, cầu thang, thang máy |
| `created_at` | Timestamp | Thời điểm tạo |

Ý nghĩa backend: mỗi edge là một cạnh của graph. Nếu `is_bidirectional = true`, backend có thể đi cả `from -> to` và `to -> from`. Nếu `false`, chỉ đi theo chiều `from -> to`.

### `route_edge_points`

Lưu hình dạng chi tiết của edge để vẽ lên bản đồ. Đây không phải node tìm đường, chỉ là điểm polyline.

| Field | Type | Giải thích |
|---|---|---|
| `edge_id` | UUID | FK tới `route_edges.id` |
| `point_order` | Integer | Thứ tự điểm trong edge |
| `latitude` | Decimal | Tọa độ GPS |
| `longitude` | Decimal | Tọa độ GPS |
| `map_x` | Decimal | Tọa độ X trên ảnh map |
| `map_y` | Decimal | Tọa độ Y trên ảnh map |
| `floor_label` | Text | Tầng nếu cần vẽ indoor |
| `created_at` | Timestamp | Thời điểm tạo |

Primary key: `edge_id + point_order`.

Nếu một edge là đường thẳng thì có thể không cần nhiều `route_edge_points`. Nếu edge uốn cong quanh sân/tòa nhà, thêm nhiều point để app vẽ đẹp hơn.

### `saved_places`

Địa điểm user đã lưu.

| Field | Type | Giải thích |
|---|---|---|
| `user_id` | UUID | FK tới `app_users.id` |
| `place_id` | UUID | FK tới `campus_places.id` |
| `label` | Text | Tên gợi nhớ |
| `created_at` | Timestamp | Thời điểm lưu |

Primary key: `user_id + place_id`.

### `navigation_history`

Lưu lịch sử dẫn đường của user.

| Field | Type | Giải thích |
|---|---|---|
| `id` | UUID | Primary key |
| `user_id` | UUID | Người dùng |
| `campus_id` | UUID | Campus |
| `origin_place_id` | UUID | Địa điểm bắt đầu |
| `destination_place_id` | UUID | Địa điểm đến |
| `query_text` | Text | Từ khóa nếu đi từ search |
| `mode` | Enum | Kiểu di chuyển |
| `distance_meters` | Integer | Tổng khoảng cách |
| `estimated_seconds` | Integer | Tổng thời gian |
| `started_at` | Timestamp | Thời điểm bắt đầu |
| `ended_at` | Timestamp | Thời điểm kết thúc |

Backend nên chỉ lưu bảng này nếu `user_preferences.enable_route_history = true`.

### `search_history`

Lưu lịch sử tìm kiếm địa điểm.

| Field | Type | Giải thích |
|---|---|---|
| `id` | UUID | Primary key |
| `user_id` | UUID | Người dùng |
| `campus_id` | UUID | Campus |
| `query_text` | Text | Từ khóa |
| `selected_place_id` | UUID | Địa điểm được chọn |
| `searched_at` | Timestamp | Thời điểm tìm kiếm |

## Manual Schedule

Schedule là tính năng phụ. User tự nhập môn học và phòng/địa chỉ, không có import Excel/PDF/API, không quản lý lớp học phần.

### `manual_schedule_items`

Lưu từng lịch học user nhập thủ công.

| Field | Type | Giải thích |
|---|---|---|
| `id` | UUID | Primary key |
| `user_id` | UUID | Chủ lịch |
| `subject_name` | Text | Tên môn |
| `room_text` | Text | Phòng nhập tự do, ví dụ `D204` |
| `address_text` | Text | Địa chỉ/mô tả nếu không chọn place |
| `place_id` | UUID | Optional, FK tới `campus_places.id` |
| `starts_at` | Timestamp | Giờ bắt đầu |
| `ends_at` | Timestamp | Giờ kết thúc |
| `reminder_minutes_before` | Integer | Nhắc trước bao nhiêu phút |
| `note` | Text | Ghi chú |
| `color_hex` | Text | Màu hiển thị |
| `is_cancelled` | Boolean | User đánh dấu hủy |
| `created_at` | Timestamp | Thời điểm tạo |
| `updated_at` | Timestamp | Thời điểm cập nhật |
| `deleted_at` | Timestamp | Soft delete |

Use case backend:

- TKB hôm nay: query theo `user_id`, `starts_at`, `deleted_at is null`.
- Lớp tiếp theo: lấy item có `starts_at > now()` gần nhất.
- Locate phòng: nếu có `place_id`, join `campus_places`; nếu không thì chỉ hiển thị text.

### `manual_schedule_reminders`

Queue nhắc lịch đơn giản. Có thể bỏ nếu chỉ dùng local notification trên máy.

| Field | Type | Giải thích |
|---|---|---|
| `id` | UUID | Primary key |
| `schedule_item_id` | UUID | FK tới `manual_schedule_items.id` |
| `user_id` | UUID | Người nhận |
| `scheduled_for` | Timestamp | Thời điểm cần nhắc |
| `status` | Enum/Text | `pending`, `sent`, `failed`, `cancelled`, `skipped` |
| `sent_at` | Timestamp | Đã gửi lúc nào |
| `failure_count` | Integer | Số lần lỗi |
| `last_error` | Text | Lỗi gần nhất |
| `created_at` | Timestamp | Thời điểm tạo |
| `updated_at` | Timestamp | Thời điểm cập nhật |

Backend có thể tạo reminder khi user tạo/sửa lịch: `scheduled_for = starts_at - reminder_minutes_before`.

## QR

### `qr_passes`

Lưu QR của user. Không lưu raw token, chỉ lưu hash để giảm rủi ro lộ mã.

| Field | Type | Giải thích |
|---|---|---|
| `id` | UUID | Primary key |
| `user_id` | UUID | Chủ QR |
| `type` | Enum | `student_id`, `library`, `event_checkin`, `monthly_pass`, `visitor` |
| `status` | Enum | `active`, `used`, `expired`, `revoked` |
| `token_hash` | Text | Hash token QR |
| `display_code` | Text | Mã hiển thị |
| `valid_from` | Timestamp | Bắt đầu hiệu lực |
| `valid_until` | Timestamp | Hết hạn |
| `metadata` | JSON | Dữ liệu mở rộng |
| `created_at` | Timestamp | Thời điểm tạo |
| `updated_at` | Timestamp | Thời điểm cập nhật |

### `qr_scan_events`

Lưu lịch sử quét QR.

| Field | Type | Giải thích |
|---|---|---|
| `id` | UUID | Primary key |
| `qr_pass_id` | UUID | QR được quét |
| `scanned_by_user_id` | UUID | Người quét |
| `place_id` | UUID | Nơi quét |
| `scanned_at` | Timestamp | Thời điểm quét |
| `success` | Boolean | Quét thành công không |
| `failure_reason` | Text | Lý do lỗi |
| `device_info` | JSON | Thông tin thiết bị |

## News

### `news_categories`

Danh mục tin tức.

| Field | Type | Giải thích |
|---|---|---|
| `id` | UUID | Primary key |
| `name` | Text | Tên danh mục |
| `slug` | Text | Slug unique |
| `color_hex` | Text | Màu hiển thị |
| `created_at` | Timestamp | Thời điểm tạo |

### `news_articles`

Bài tin tức/thông báo.

| Field | Type | Giải thích |
|---|---|---|
| `id` | UUID | Primary key |
| `category_id` | UUID | Danh mục |
| `author_user_id` | UUID | Tác giả |
| `title` | Text | Tiêu đề |
| `slug` | Text | Slug unique |
| `summary` | Text | Tóm tắt |
| `body` | Text | Nội dung |
| `image_url` | Text | Ảnh |
| `status` | Enum | `draft`, `published`, `archived` |
| `view_count` | Integer | Lượt xem |
| `published_at` | Timestamp | Thời điểm đăng |
| `created_at` | Timestamp | Thời điểm tạo |
| `updated_at` | Timestamp | Thời điểm cập nhật |

### `news_article_reads`

Lưu bài user đã đọc.

| Field | Type | Giải thích |
|---|---|---|
| `user_id` | UUID | User |
| `article_id` | UUID | Bài viết |
| `read_at` | Timestamp | Thời điểm đọc |

Primary key: `user_id + article_id`.

## Community

### `community_posts`

Bài đăng cộng đồng.

| Field | Type | Giải thích |
|---|---|---|
| `id` | UUID | Primary key |
| `author_user_id` | UUID | Tác giả |
| `type` | Enum | `question`, `review`, `lost_found`, `announcement`, `general` |
| `title` | Text | Tiêu đề |
| `body` | Text | Nội dung |
| `is_pinned` | Boolean | Ghim |
| `is_locked` | Boolean | Khóa bình luận |
| `like_count` | Integer | Số like cache |
| `comment_count` | Integer | Số bình luận cache |
| `created_at` | Timestamp | Thời điểm tạo |
| `updated_at` | Timestamp | Thời điểm cập nhật |
| `deleted_at` | Timestamp | Soft delete |

### `community_comments`

Bình luận trong bài cộng đồng.

| Field | Type | Giải thích |
|---|---|---|
| `id` | UUID | Primary key |
| `post_id` | UUID | Bài viết |
| `author_user_id` | UUID | Người bình luận |
| `parent_comment_id` | UUID | Reply bình luận cha |
| `body` | Text | Nội dung |
| `like_count` | Integer | Số like cache |
| `created_at` | Timestamp | Thời điểm tạo |
| `updated_at` | Timestamp | Thời điểm cập nhật |
| `deleted_at` | Timestamp | Soft delete |

### `community_reactions`

Lưu lượt thích bài viết hoặc bình luận.

| Field | Type | Giải thích |
|---|---|---|
| `user_id` | UUID | Người react |
| `post_id` | UUID | Bài viết, nullable |
| `comment_id` | UUID | Bình luận, nullable |
| `reaction` | Text | Loại reaction |
| `created_at` | Timestamp | Thời điểm tạo |

Quy tắc: một reaction chỉ thuộc về bài viết hoặc bình luận, không thuộc cả hai.

## Notifications

### `notifications`

Inbox thông báo trong app.

| Field | Type | Giải thích |
|---|---|---|
| `id` | UUID | Primary key |
| `user_id` | UUID | Người nhận |
| `type` | Enum | `class_alert`, `room_change`, `event`, `system`, `community` |
| `title` | Text | Tiêu đề |
| `body` | Text | Nội dung |
| `deep_link` | Text | Link mở trong app |
| `payload` | JSON | Dữ liệu mở rộng |
| `read_at` | Timestamp | Thời điểm đã đọc |
| `created_at` | Timestamp | Thời điểm tạo |

Với lịch học thủ công, notification có thể được tạo từ `manual_schedule_reminders` hoặc local notification trên thiết bị.

## Device / Widget

### `user_devices`

Lưu thiết bị đăng nhập để gửi push notification.

| Field | Type | Giải thích |
|---|---|---|
| `id` | UUID | Primary key |
| `user_id` | UUID | Chủ thiết bị |
| `platform` | Text | Android/iOS/Web |
| `device_name` | Text | Tên thiết bị |
| `push_token` | Text | Token FCM/APNs |
| `last_seen_at` | Timestamp | Lần cuối hoạt động |
| `created_at` | Timestamp | Thời điểm tạo |

### `home_widgets`

Cài đặt widget/trang chủ của từng user.

| Field | Type | Giải thích |
|---|---|---|
| `id` | UUID | Primary key |
| `user_id` | UUID | User |
| `widget_key` | Text | Mã widget |
| `is_enabled` | Boolean | Bật/tắt |
| `sort_order` | Integer | Thứ tự hiển thị |
| `settings` | JSON | Cài đặt riêng |
| `created_at` | Timestamp | Thời điểm tạo |
| `updated_at` | Timestamp | Thời điểm cập nhật |

## Quan Hệ Chính

- `app_users` 1-1 `student_profiles`.
- `app_users` 1-1 `user_preferences`.
- `campuses` 1-n `campus_places`.
- `campus_places` self-reference qua `parent_place_id`.
- `campus_places` 1-n `route_nodes` qua `route_nodes.place_id` nếu node là điểm neo của địa điểm.
- `route_nodes` n-n `route_nodes` qua `route_edges`.
- `route_edges` 1-n `route_edge_points`.
- `app_users` n-n `campus_places` qua `saved_places`.
- `app_users` 1-n `manual_schedule_items`.
- `manual_schedule_items` n-1 `campus_places` qua `place_id` nếu user chọn địa điểm có sẵn.
- `manual_schedule_items` 1-n `manual_schedule_reminders`.
- `app_users` 1-n `qr_passes`.
- `qr_passes` 1-n `qr_scan_events`.
- `news_categories` 1-n `news_articles`.
- `community_posts` 1-n `community_comments`.
- `app_users` 1-n `notifications`.

## API Gợi Ý Cho Backend

Các endpoint tối thiểu:

- `GET /campuses`: lấy danh sách campus.
- `GET /campuses/:id/places?query=`: search địa điểm.
- `GET /places/:id`: chi tiết địa điểm.
- `POST /routes`: body gồm `origin_place_id`, `destination_place_id`, `mode`; backend trả danh sách edge đã sắp thứ tự và polyline points.
- `GET /me/schedule?date=`: lịch học thủ công theo ngày.
- `POST /me/schedule`: tạo lịch thủ công.
- `PATCH /me/schedule/:id`: sửa lịch thủ công.
- `DELETE /me/schedule/:id`: soft delete lịch thủ công.
- `GET /news`, `GET /news/:slug`: danh sách và chi tiết tin.
- `GET /community/posts`, `POST /community/posts`: cộng đồng.
- `GET /me/notifications`: inbox thông báo.
- `PATCH /me/preferences`: cập nhật cài đặt cá nhân.

Response route nên có dạng:

```json
{
  "distance_meters": 420,
  "estimated_seconds": 360,
  "edges": [
    {
      "edge_id": "uuid",
      "from_node_id": "uuid",
      "to_node_id": "uuid",
      "instruction": "Đi thẳng tới cửa chính nhà D",
      "points": [
        { "map_x": 0.12, "map_y": 0.42 },
        { "map_x": 0.18, "map_y": 0.46 }
      ]
    }
  ]
}
```

## Index Nên Có

- Tìm địa điểm: `campus_places.name` full-text index.
- Tìm node theo campus: `route_nodes(campus_id)`.
- Tìm node neo theo place: `route_nodes(place_id)`.
- Tìm edge từ node: `route_edges(from_node_id)`.
- Tìm edge tới node: `route_edges(to_node_id)`.
- Lấy point của edge theo thứ tự: `route_edge_points(edge_id, point_order)`.
- Lịch sử route theo user: `navigation_history(user_id, started_at)`.
- Lịch thủ công hôm nay: `manual_schedule_items(user_id, starts_at)`.
- Reminder đến hạn: `manual_schedule_reminders(status, scheduled_for) where status = pending`.
- Tin tức đã publish: `news_articles(status, published_at)`.
- Bài cộng đồng: `community_posts(created_at)`, `community_posts(type, created_at)`.
- Thông báo chưa đọc: `notifications(user_id, created_at) where read_at is null`.

## Ghi Chú Thiết Kế

- Schedule chỉ là tính năng phụ nên dùng `manual_schedule_items`, không cần import/sync TKB.
- Nếu user nhập phòng tự do, lưu `room_text/address_text`.
- Nếu user chọn phòng có trong map, lưu `place_id` để locate và dẫn đường.
- Dẫn đường dùng graph `route_nodes` + `route_edges`; không nối trực tiếp place với place.
- `route_edge_points` chỉ dùng để vẽ đường, không phải điểm bắt buộc trong thuật toán tìm đường.
- QR chỉ lưu `token_hash`, không lưu raw token.
- `metadata`, `payload`, `settings` dùng JSON cho dữ liệu linh hoạt.
- Các bảng user-generated nên dùng `deleted_at` để soft delete.
- `map_x` và `map_y` giúp vẽ trên ảnh/sơ đồ campus mà chưa cần GIS phức tạp.
- Khi lên production, nên thêm RLS theo `user_id`, audit log cho admin, và migration versioning.
