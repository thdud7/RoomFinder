# RoomMap ERD Specification

This document explains the **RoomMap (map-based studio/off-campus review manager)** data structures from an ERD perspective.  
Even though the project persists to JSON files, the relationships are easier to understand when described like a relational ERD.

---

## 1. Entity Overview

### 1.1. User

Stores information about review authors.

| Field     | Type   | Constraints                        | Description                               |
|-----------|--------|------------------------------------|-------------------------------------------|
| id        | String | PK, 4-digit numeric string         | User ID (example: `"8347"`)               |
| nickname  | String | NOT NULL                           | Nickname shown on the UI                  |
| createdAt | String | ISO date `"YYYY-MM-DD"`            | Account creation date (simple metadata)   |

> Storage: `data/users.json`  
> Structure: array of User objects

---

### 1.2. Zone

Represents a highlighted area on the campus map.

| Field         | Type   | Constraints        | Description                                         |
|---------------|--------|--------------------|-----------------------------------------------------|
| id            | int    | PK                  | Zone identifier                                     |
| name          | String | NOT NULL            | Zone name (example: "Main Gate Studios")            |
| description   | String | NULL allowed        | Short description of the neighborhood               |
| averageRating | float  | Derived/optional    | Cached average rating for the zone                  |
| reviewCount   | int    | Derived/optional    | Cached number of reviews for the zone               |

> Storage: `data/zones.json`

---

### 1.3. Review

Contains each actual housing review tied to a user and a zone.

| Field                | Type     | Constraints                           | Description                                    |
|----------------------|----------|---------------------------------------|------------------------------------------------|
| id                   | int      | PK                                    | Review identifier                              |
| zoneId               | int      | FK → Zone.id, NOT NULL                | Zone associated with the review                |
| userId               | String   | FK → User.id, NOT NULL                | Author's user ID (4-digit string)              |
| nickname             | String   | NOT NULL                              | Author nickname (denormalized copy)            |
| rating               | int      | 1–5                                   | Rating                                         |
| deposit              | int      | ≥ 0                                   | Deposit (units of ten-thousand KRW)            |
| monthly              | int      | ≥ 0                                   | Monthly rent (units of ten-thousand KRW)       |
| maintenanceIncluded  | boolean  | NOT NULL                              | Whether maintenance is included (`true/false`) |
| content              | String   | NOT NULL                              | Body of the review                             |
| date                 | String   | ISO date `"YYYY-MM-DD"`               | Created date                                   |
| imagePaths           | String[] | Allow empty array                     | Relative paths to any uploaded images          |

> Storage: `data/reviews.json`

---

## 2. Relationships

### 2.1. Relationship Summary

- **User 1 : N Review**
  - One user can author many reviews.
- **Zone 1 : N Review**
  - A single zone can contain many reviews.

### 2.2. ASCII ERD

```text
User                     Zone
------------------       ------------------
id (PK)           ──┐    id (PK)       ──┐
nickname              └──< name           └──< Review
createdAt                 description
                         ...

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

---

## 3. JSON File Examples

### 3.1. users.json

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

### 3.2. zones.json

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

### 3.3. reviews.json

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

## 4. Summary

- **User**: who wrote the review
- **Zone**: where on the map the review belongs
- **Review**: housing feedback tied to both a zone and a user
- Every dataset is stored as a **JSON file** that mirrors the ERD structure.
