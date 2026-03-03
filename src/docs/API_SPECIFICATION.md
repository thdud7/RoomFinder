# Document Purpose
This specification collects everything needed to implement the backend/service layer plus the JSON storage layout for the project.

---

# 1. System Overview

## 1.1. Working Name

**RoomFinder** – map-based studio/off-campus housing review manager

## 1.2. Core Features

* Divide the campus neighborhood into **zones** highlighted on a map.
* Display the **review list** per zone.
* Show **detailed information** when a review is selected.
* Review fields include:
  * Rating (1–5)
  * Deposit, monthly rent, and maintenance-included flag
  * Free-form text content
  * Author nickname & user ID
  * Written date
  * Optional image paths (zero or more)
* All data is loaded from and persisted to **JSON files (`reviews.json`, `users.json`, `zones.json`)** so the app runs with no extra DBMS.

---

# 2. ERD (Logical Data Model)

Even though JSON files are used, the structures are described as a **relational ERD** for clarity.

## 2.1. Entities

* `User`: review author
* `Zone`: geographical area on the map (Main Gate, Back Gate, etc.)
* `Review`: feedback for a room/zone

## 2.2. Relationships

* **User 1 : N Review**
  * One user may write multiple reviews.
* **Zone 1 : N Review**
  * Each zone can hold multiple reviews.

ASCII ERD:

```text
User                     Zone
------------------       ------------------
id (PK)           ──┐    id (PK)       ──┐
nickname              └──< name           └──< Review
...                       ...

Review
------------------
id (PK)
zoneId (FK → Zone.id)
userId (FK → User.id)
nickname (denormalized)
rating
deposit
monthly
maintenanceIncluded
content
date
imagePaths (JSON array)
```

## 2.3. Entity Details

### 2.3.1. User

| Field   | Type   | Constraints                | Notes                             |
|---------|--------|---------------------------|-----------------------------------|
| id      | String | PK, 4-digit numeric text  | Example: `"8347"`                |
| nickname| String | NOT NULL                  | Shown on the UI                   |
| createdAt| String| ISO date `"YYYY-MM-DD"`  | Account creation date             |

> Stored in `data/users.json` as an array of User objects.

Example:

```json
[
  {
    "id": "8347",
    "nickname": "CS21",
    "createdAt": "2025-11-25"
  },
  {
    "id": "1290",
    "nickname": "CatLover",
    "createdAt": "2025-11-26"
  }
]
```

### 2.3.2. Zone

| Field         | Type   | Constraints        | Notes                                   |
|---------------|--------|--------------------|-----------------------------------------|
| id            | int    | PK                  | Zone ID                                 |
| name          | String | NOT NULL            | Zone name (example: "Side Gate")       |
| description   | String | NULL allowed        | One-line description                    |
| averageRating | float  | Derived/optional    | Cached average rating                   |
| reviewCount   | int    | Derived/optional    | Cached review count                     |

> Stored in `data/zones.json`.

Example:

```json
[
  { "id": 1, "name": "Side Gate", "description": "Cluster of studio apartments near the main gate", "averageRating": 4.2, "reviewCount": 5 },
  { "id": 2, "name": "Yaksa", "description": "Quiet area with plenty of older buildings", "averageRating": 3.8, "reviewCount": 3 }
]
```

### 2.3.3. Review

| Field                | Type     | Constraints                     | Notes                                      |
|----------------------|----------|---------------------------------|--------------------------------------------|
| id                   | int      | PK                              | Review ID                                  |
| zoneId               | int      | FK → Zone.id, NOT NULL          | Zone reference                             |
| userId               | String   | FK → User.id, NOT NULL          | Author user ID                             |
| nickname             | String   | NOT NULL                        | Author nickname (denormalized)             |
| rating               | int      | 1–5                             | Rating                                     |
| deposit              | int      | ≥ 0                             | Deposit (units of ten-thousand KRW)        |
| monthly              | int      | ≥ 0                             | Monthly rent (units of ten-thousand KRW)   |
| maintenanceIncluded  | boolean  | NOT NULL                        | Maintenance cost bundled?                  |
| content              | String   | NOT NULL                        | Review body                                |
| date                 | String   | ISO `"YYYY-MM-DD"`             | Written date                               |
| imagePaths           | String[] | Allow empty array               | Relative paths to uploaded images          |

> Stored in `data/reviews.json`.

Example:

```json
[
  {
    "id": 101,
    "zoneId": 1,
    "userId": "8347",
    "nickname": "CS21",
    "rating": 4,
    "deposit": 500,
    "monthly": 45,
    "maintenanceIncluded": true,
    "content": "Soundproofing is weak but it is incredibly close to campus.",
    "date": "2025-11-25",
    "imagePaths": ["images/room_101_1.jpg"]
  },
  {
    "id": 102,
    "zoneId": 1,
    "userId": "1290",
    "nickname": "CatLover",
    "rating": 5,
    "deposit": 300,
    "monthly": 40,
    "maintenanceIncluded": false,
    "content": "Great sunlight and my cat loves basking in it.",
    "date": "2025-11-26",
    "imagePaths": []
  }
]
```

---

# 3. API Specification (Logical REST / Service Layer)

> ⚠ Implementation can map these endpoints to service-class methods instead of a real HTTP server.

Example mappings:

* `GET /zones` → `ZoneService.getAllZones()`
* `POST /zones/{zoneId}/reviews` → `ReviewService.createReview(zoneId, request)`

## 3.1. Zone APIs

### 3.1.1. GET /zones

*Purpose*: fetch every zone.

* Request params: none  
* Response `200 OK`

```json
[
  {
    "id": 1,
    "name": "Side Gate",
    "description": "Cluster of studio apartments near the main gate",
    "averageRating": 4.2,
    "reviewCount": 5
  },
  {
    "id": 2,
    "name": "Yaksa",
    "description": "Quiet area with plenty of older buildings",
    "averageRating": 3.8,
    "reviewCount": 3
  }
]
```

### 3.1.2. GET /zones/{zoneId}

*Purpose*: fetch a single zone.

* Path variable: `zoneId` (int)
* Response `200 OK`

```json
{
  "id": 1,
  "name": "Side Gate",
  "description": "Cluster of studio apartments near the main gate",
  "averageRating": 4.2,
  "reviewCount": 5
}
```

* `404 Not Found` if the zone does not exist.

### 3.1.3. GET /zones/{zoneId}/reviews

*Purpose*: list reviews for a zone.

* Path variable: `zoneId` (int)  
* Optional query params:
  * `sort` = `"date"` (default) or `"rating"`
  * `order` = `"asc"` or `"desc"` (default `"desc"`)
* Response `200 OK`

```json
[
  {
    "id": 101,
    "zoneId": 1,
    "userId": "8347",
    "nickname": "CS21",
    "rating": 4,
    "deposit": 500,
    "monthly": 45,
    "maintenanceIncluded": true,
    "content": "Soundproofing is weak but it is incredibly close to campus.",
    "date": "2025-11-25",
    "imagePaths": ["images/room_101_1.jpg"]
  },
  {
    "id": 102,
    "zoneId": 1,
    "userId": "1290",
    "nickname": "CatLover",
    "rating": 5,
    "deposit": 300,
    "monthly": 40,
    "maintenanceIncluded": false,
    "content": "Great sunlight and my cat loves basking in it.",
    "date": "2025-11-26",
    "imagePaths": []
  }
]
```

## 3.2. Review APIs

### 3.2.1. POST /zones/{zoneId}/reviews

*Purpose*: create a review for a zone.

* Path variable: `zoneId` (int)
* Request body:

```json
{
  "userId": "8347",
  "nickname": "CS21",
  "rating": 4,
  "deposit": 500,
  "monthly": 45,
  "maintenanceIncluded": true,
  "content": "Soundproofing is weak but it is incredibly close to campus.",
  "date": "2025-11-25",
  "imagePaths": ["images/room_101_1.jpg"]
}
```

* Validation:
  * `rating`: integer 1–5
  * `deposit`, `monthly`: integers ≥ 0
  * `userId`: must exist in `users.json`
  * `nickname`: required/non-empty
* Processing steps:
  1. Read `reviews.json`, generate next ID (last ID + 1).
  2. Append the new review.
  3. Optionally recalc and update the zone’s `averageRating`/`reviewCount`.
  4. Persist, then return the created review.
* Response `201 Created`

```json
{
  "id": 103,
  "zoneId": 1,
  "userId": "8347",
  "nickname": "CS21",
  "rating": 4,
  "deposit": 500,
  "monthly": 45,
  "maintenanceIncluded": true,
  "content": "Soundproofing is weak but it is incredibly close to campus.",
  "date": "2025-11-25",
  "imagePaths": ["images/room_101_1.jpg"]
}
```

### 3.2.2. GET /reviews/{reviewId}

*Purpose*: fetch review details.

* Path variable: `reviewId` (int)
* Response `200 OK` with the review JSON (same schema as above)
* `404 Not Found` if the review does not exist.

### 3.2.3. PUT /reviews/{reviewId}

*Purpose*: update a review (partial updates allowed).

* Path variable: `reviewId` (int)
* Request body (only include the fields to update):

```json
{
  "rating": 5,
  "deposit": 500,
  "monthly": 45,
  "maintenanceIncluded": true,
  "content": "Noise is acceptable and the location is amazing, so I’m giving it five stars.",
  "imagePaths": ["images/room_101_1.jpg", "images/room_101_2.jpg"]
}
```

* Processing:
  1. Look up the review in `reviews.json`.
  2. If absent → 404.
  3. Overwrite only the provided fields.
  4. Optionally recalc the zone’s stats.
* Response `200 OK` with the fully updated review.

### 3.2.4. DELETE /reviews/{reviewId}

*Purpose*: remove a review.

* Path variable: `reviewId` (int)
* Processing:
  1. Delete the entry from `reviews.json`.
  2. Optionally recalc zone averages/counts.
* Response `204 No Content`

## 3.3. User APIs

### 3.3.1. POST /users

*Purpose*: create a user (minimal nickname registration flow).

* Request body:

```json
{
  "nickname": "CS21"
}
```

* Processing:
  1. Generate a random 4-digit ID that is not already used.
  2. Append the new user to `users.json`.
  3. Set `createdAt` to today’s date.
* Response `201 Created`

```json
{
  "id": "8347",
  "nickname": "CS21",
  "createdAt": "2025-11-25"
}
```

### 3.3.2. GET /users/{userId}

* Path variable: `userId` (String, e.g., `"8347"`)
* Response `200 OK` with the user JSON
* `404 Not Found` if the user does not exist

### 3.3.3. GET /users/{userId}/reviews

*Purpose*: list every review written by a user.

* Path variable: `userId` (String)
* Response `200 OK`

```json
[
  {
    "id": 101,
    "zoneId": 1,
    "userId": "8347",
    "nickname": "CS21",
    "rating": 4,
    "deposit": 500,
    "monthly": 45,
    "maintenanceIncluded": true,
    "content": "Soundproofing is weak but it is incredibly close to campus.",
    "date": "2025-11-25",
    "imagePaths": ["images/room_101_1.jpg"]
  }
]
```

## 3.4. Optional Search / Stats APIs

### 3.4.1. GET /search/reviews

*Purpose*: search reviews by keyword.

* Query parameter: `keyword` (String, required) – matches against `content` and `nickname`
* Response `200 OK`

```json
[
  {
    "id": 102,
    "zoneId": 1,
    "userId": "1290",
    "nickname": "CatLover",
    "rating": 5,
    "deposit": 300,
    "monthly": 40,
    "maintenanceIncluded": false,
    "content": "Great sunlight and my cat loves basking in it.",
    "date": "2025-11-26",
    "imagePaths": []
  }
]
```

---

# 4. Suggested File Layout

To make navigation easier, here is the recommended directory structure:

```text
project-root/
  src/main/java/
    Main.java
    controller/
      ZoneController.java
      ReviewController.java
      UserController.java
    service/
      ZoneService.java
      ReviewService.java
      UserService.java
    repository/
      ZoneRepository.java
      ReviewRepository.java
      UserRepository.java
    model/
      Zone.java
      Review.java
      User.java
  src/main/resources/
    data/
      zones.json
      reviews.json
      users.json
    images/
      map.png
      ...
```

* The **repository** layer reads/writes the JSON files described above.
* The **service** layer implements validation, sorting, average rating calculations, and other business rules.
* The **controller** layer wires Swing events to the relevant services.
