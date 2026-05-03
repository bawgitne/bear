# CampusMap Backend API Documentation

Tai lieu nay mo ta cac REST API hien co trong project Spring Boot backend. Tat ca endpoint chinh dang nam duoi prefix `/api`.

Base URL khi chay local:

```text
http://localhost:8080
```

## Xac Thuc

Backend dung Spring Security OAuth2 Resource Server voi JWT ky bang `HS256`.

- Header cho cac API can dang nhap:

```http
Authorization: Bearer <jwt>
```

- Cac API public:
  - `GET /api/campuses`
  - `GET /api/campuses/{id}/places`
  - `GET /api/places/{id}`
  - `POST /api/routes`
  - `GET /api/news`
  - `GET /api/news/{slug}`
  - `GET /actuator/health`
  - `GET /actuator/info`

- Cac API con lai can JWT hop le.
- Backend tim user hien tai bang `sub` trong JWT. `sub` co the trung `app_users.auth_provider_id` hoac `app_users.id`.
- Seed data co user demo voi `auth_provider_id = demo-user`.

## Dinh Dang Chung

Request va response dung JSON.

```http
Content-Type: application/json
```

Ngay gio:

- `LocalDate`: `YYYY-MM-DD`, vi du `2026-05-01`
- `LocalDateTime`: `YYYY-MM-DDTHH:mm:ss`, vi du `2026-05-01T09:00:00`

ID trong he thong la UUID dang string.

## Error Response

Khi loi, backend tra ve response co dang:

```json
{
  "timestamp": "2026-05-01T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "endsAt must be after startsAt",
  "path": "/api/me/schedule"
}
```

Status hay gap:

| Status | Y nghia |
|---|---|
| `400` | Request sai validation hoac sai logic nghiep vu |
| `401` | Thieu hoac sai JWT voi API can dang nhap |
| `404` | Khong tim thay tai nguyen |

## Health

### `GET /actuator/health`

Kiem tra trang thai app.

Response mau:

```json
{
  "status": "UP"
}
```

## Campus API

### `GET /api/campuses`

Lay danh sach campus dang active, sap xep theo ten.

Auth: khong can.

Response `200 OK`:

```json
[
  {
    "id": "22222222-2222-2222-2222-222222222222",
    "name": "CampusMap Demo Campus",
    "code": "DEMO",
    "address": "1 Demo Street",
    "city": "Ho Chi Minh City",
    "country": "Vietnam",
    "centerLatitude": 10.7626220,
    "centerLongitude": 106.6601720,
    "mapImageUrl": "https://example.com/demo-campus-map.png"
  }
]
```

### `GET /api/campuses/{id}/places`

Lay danh sach dia diem searchable trong mot campus.

Auth: khong can.

Path params:

| Ten | Kieu | Bat buoc | Mo ta |
|---|---|---|---|
| `id` | string | Co | Campus ID |

Query params:

| Ten | Kieu | Bat buoc | Mo ta |
|---|---|---|---|
| `query` | string | Khong | Tim dia diem theo ten, khong phan biet hoa thuong |

Vi du:

```http
GET /api/campuses/22222222-2222-2222-2222-222222222222/places?query=Room
```

Response `200 OK`:

```json
[
  {
    "id": "33333333-3333-3333-3333-333333333332",
    "campusId": "22222222-2222-2222-2222-222222222222",
    "parentPlaceId": null,
    "type": "room",
    "name": "Room D204",
    "code": "D204",
    "floorLabel": "2",
    "description": "Demo classroom",
    "latitude": 10.7626500,
    "longitude": 106.6601500,
    "mapX": 0.180000,
    "mapY": 0.460000,
    "iconName": "door-open",
    "openTime": null,
    "closeTime": null,
    "accessible": true,
    "searchable": true
  }
]
```

### `GET /api/places/{id}`

Lay chi tiet mot dia diem.

Auth: khong can.

Path params:

| Ten | Kieu | Bat buoc | Mo ta |
|---|---|---|---|
| `id` | string | Co | Place ID |

Response `200 OK`: object `PlaceResponse`.

Loi:

- `404`: `Place not found`

## Route API

### `POST /api/routes`

Tim duong di ngan nhat giua hai place trong cung campus. Backend tim node neo `place_anchor`, loc edge theo `mode`, sau do chay shortest path theo `distanceMeters`.

Auth: khong can.

Request body:

| Field | Kieu | Bat buoc | Mo ta |
|---|---|---|---|
| `originPlaceId` | string | Co | Place bat dau |
| `destinationPlaceId` | string | Co | Place ket thuc |
| `mode` | string | Co | Mode cua route edge, seed hien co dung `walk` |

Request mau:

```json
{
  "originPlaceId": "33333333-3333-3333-3333-333333333332",
  "destinationPlaceId": "33333333-3333-3333-3333-333333333333",
  "mode": "walk"
}
```

Response `200 OK`:

```json
{
  "distanceMeters": 340,
  "estimatedSeconds": 320,
  "edges": [
    {
      "edgeId": "55555555-5555-5555-5555-555555555551",
      "fromNodeId": "44444444-4444-4444-4444-444444444441",
      "toNodeId": "44444444-4444-4444-4444-444444444442",
      "instruction": "Follow route edge 55555555-5555-5555-5555-555555555551",
      "points": [
        {
          "latitude": null,
          "longitude": null,
          "mapX": 0.180000,
          "mapY": 0.460000,
          "floorLabel": null
        }
      ]
    }
  ]
}
```

Loi:

- `400`: origin va destination khong cung campus
- `404`: khong tim thay origin, destination, route anchor hoac route

## News API

### `GET /api/news`

Lay danh sach bai viet co `status = published`, sap xep theo `publishedAt` giam dan.

Auth: khong can.

Response `200 OK`:

```json
[
  {
    "id": "88888888-8888-8888-8888-888888888888",
    "title": "Welcome to CampusMap",
    "slug": "welcome-to-campusmap",
    "summary": "Demo article for the CampusMap backend.",
    "imageUrl": null,
    "publishedAt": "2026-05-01T12:00:00"
  }
]
```

### `GET /api/news/{slug}`

Lay chi tiet bai viet published theo slug.

Auth: khong can.

Path params:

| Ten | Kieu | Bat buoc | Mo ta |
|---|---|---|---|
| `slug` | string | Co | Slug bai viet |

Response `200 OK`:

```json
{
  "id": "88888888-8888-8888-8888-888888888888",
  "title": "Welcome to CampusMap",
  "slug": "welcome-to-campusmap",
  "summary": "Demo article for the CampusMap backend.",
  "body": "This article is seeded so clients can test the news API immediately.",
  "imageUrl": null,
  "viewCount": 0,
  "publishedAt": "2026-05-01T12:00:00"
}
```

Loi:

- `404`: `News article not found`

## Schedule API

Tat ca endpoint schedule can JWT.

### `GET /api/me/schedule`

Lay lich hoc thu cong cua user theo ngay. Neu khong gui `date`, backend dung ngay hien tai cua server.

Auth: can.

Query params:

| Ten | Kieu | Bat buoc | Mo ta |
|---|---|---|---|
| `date` | date | Khong | Ngay can lay lich, format `YYYY-MM-DD` |

Vi du:

```http
GET /api/me/schedule?date=2026-05-01
```

Response `200 OK`:

```json
[
  {
    "id": "66666666-6666-6666-6666-666666666666",
    "subjectName": "Mobile Backend",
    "roomText": "D204",
    "addressText": null,
    "placeId": "33333333-3333-3333-3333-333333333332",
    "startsAt": "2026-05-01T09:00:00",
    "endsAt": "2026-05-01T11:00:00",
    "reminderMinutesBefore": 15,
    "note": "Seed demo class",
    "colorHex": "#2F80ED",
    "cancelled": false
  }
]
```

### `POST /api/me/schedule`

Tao lich hoc thu cong cho user hien tai.

Auth: can.

Request body:

| Field | Kieu | Bat buoc | Rule |
|---|---|---|---|
| `subjectName` | string | Co | Khong rong, toi da 190 ky tu |
| `roomText` | string | Khong | Toi da 190 ky tu |
| `addressText` | string | Khong | Toi da 500 ky tu |
| `placeId` | string | Khong | Place lien ket, neu user chon dia diem co san |
| `startsAt` | datetime | Co | Format `YYYY-MM-DDTHH:mm:ss` |
| `endsAt` | datetime | Co | Phai sau `startsAt` |
| `reminderMinutesBefore` | integer | Khong | Lon hon hoac bang 0 |
| `note` | string | Khong | Ghi chu |
| `colorHex` | string | Khong | Dinh dang `#RRGGBB` |
| `cancelled` | boolean | Khong | Mac dinh `false` neu null |

Request mau:

```json
{
  "subjectName": "Mobile Backend",
  "roomText": "D204",
  "addressText": null,
  "placeId": "33333333-3333-3333-3333-333333333332",
  "startsAt": "2026-05-01T09:00:00",
  "endsAt": "2026-05-01T11:00:00",
  "reminderMinutesBefore": 15,
  "note": "Bring laptop",
  "colorHex": "#2F80ED",
  "cancelled": false
}
```

Response `201 Created`: object `ScheduleResponse`.

Loi:

- `400`: validation sai, vi du `endsAt must be after startsAt`

### `PATCH /api/me/schedule/{id}`

Cap nhat lich hoc. Endpoint hien tai nhan cung body voi create va cac field bat buoc van phai gui du.

Auth: can.

Path params:

| Ten | Kieu | Bat buoc | Mo ta |
|---|---|---|---|
| `id` | string | Co | Schedule item ID |

Request body: giong `POST /api/me/schedule`.

Response `200 OK`: object `ScheduleResponse`.

Loi:

- `400`: validation sai
- `404`: `Schedule item not found`

### `DELETE /api/me/schedule/{id}`

Soft delete lich hoc cua user hien tai bang cach set `deletedAt`.

Auth: can.

Response:

```http
204 No Content
```

Loi:

- `404`: `Schedule item not found`

## Notification API

Tat ca endpoint notification can JWT.

### `GET /api/me/notifications`

Lay danh sach notification cua user hien tai, sap xep theo `createdAt` giam dan.

Auth: can.

Response `200 OK`:

```json
[
  {
    "id": "99999999-9999-9999-9999-999999999999",
    "type": "class_alert",
    "title": "Class reminder",
    "body": "Mobile Backend starts today in D204.",
    "deepLink": "campusmap://schedule/66666666-6666-6666-6666-666666666666",
    "payload": "{\"scheduleItemId\": \"66666666-6666-6666-6666-666666666666\"}",
    "readAt": null,
    "createdAt": "2026-05-01T12:00:00"
  }
]
```

### `PATCH /api/me/notifications/{id}/read`

Danh dau notification la da doc. Neu notification da co `readAt`, backend giu nguyen gia tri cu.

Auth: can.

Path params:

| Ten | Kieu | Bat buoc | Mo ta |
|---|---|---|---|
| `id` | string | Co | Notification ID |

Response `200 OK`: object `NotificationResponse`.

Loi:

- `404`: `Notification not found`

## Preferences API

Tat ca endpoint preferences can JWT.

### `GET /api/me/preferences`

Lay cai dat cua user hien tai.

Auth: can.

Response `200 OK`:

```json
{
  "darkMode": false,
  "languageCode": "vi",
  "defaultCampusId": "22222222-2222-2222-2222-222222222222",
  "enableClassNotifications": true,
  "enableCommunityNotifications": true,
  "enableRouteHistory": true
}
```

Loi:

- `404`: `Preferences not found`

### `PATCH /api/me/preferences`

Cap nhat cai dat cua user hien tai. Cac field boolean/null khong gui se giu nguyen gia tri cu.

Auth: can.

Request body:

| Field | Kieu | Bat buoc | Rule |
|---|---|---|---|
| `darkMode` | boolean | Khong | Bat/tat dark mode |
| `languageCode` | string | Co theo validation hien tai | Khong rong, toi da 10 ky tu |
| `defaultCampusId` | string | Khong | Campus mac dinh |
| `enableClassNotifications` | boolean | Khong | Bat/tat thong bao lich hoc |
| `enableCommunityNotifications` | boolean | Khong | Bat/tat thong bao cong dong |
| `enableRouteHistory` | boolean | Khong | Bat/tat luu lich su dan duong |

Request mau:

```json
{
  "darkMode": true,
  "languageCode": "vi",
  "defaultCampusId": "22222222-2222-2222-2222-222222222222",
  "enableClassNotifications": true,
  "enableCommunityNotifications": false,
  "enableRouteHistory": true
}
```

Response `200 OK`: object `PreferencesResponse`.

Loi:

- `400`: validation sai
- `404`: `Preferences not found`

## Curl Mau

Lay danh sach campus:

```bash
curl http://localhost:8080/api/campuses
```

Tim place:

```bash
curl "http://localhost:8080/api/campuses/22222222-2222-2222-2222-222222222222/places?query=Room"
```

Tim route:

```bash
curl -X POST http://localhost:8080/api/routes \
  -H "Content-Type: application/json" \
  -d '{
    "originPlaceId": "33333333-3333-3333-3333-333333333332",
    "destinationPlaceId": "33333333-3333-3333-3333-333333333333",
    "mode": "walk"
  }'
```

Lay lich cua user dang dang nhap:

```bash
curl "http://localhost:8080/api/me/schedule?date=2026-05-01" \
  -H "Authorization: Bearer <jwt>"
```

Cap nhat preferences:

```bash
curl -X PATCH http://localhost:8080/api/me/preferences \
  -H "Authorization: Bearer <jwt>" \
  -H "Content-Type: application/json" \
  -d '{
    "darkMode": true,
    "languageCode": "vi",
    "defaultCampusId": "22222222-2222-2222-2222-222222222222",
    "enableClassNotifications": true,
    "enableCommunityNotifications": false,
    "enableRouteHistory": true
  }'
```

## Seed Data Quan Trong

Project co migration seed demo de client test nhanh:

| Loai | ID/Gia tri |
|---|---|
| Demo user auth subject | `demo-user` |
| Demo user ID | `11111111-1111-1111-1111-111111111111` |
| Campus ID | `22222222-2222-2222-2222-222222222222` |
| Room D204 place ID | `33333333-3333-3333-3333-333333333332` |
| Library place ID | `33333333-3333-3333-3333-333333333333` |
| News slug | `welcome-to-campusmap` |

