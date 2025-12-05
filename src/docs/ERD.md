# RoomMap ERD 명세서

이 문서는 **RoomMap (지도 기반 자취방/원룸 후기 관리 프로그램)** 의
데이터 구조를 ERD 관점에서 정리한 문서입니다.  
JSON 파일을 사용하지만, 구조 이해를 위해 관계형 ERD 형태로 설명합니다.

---

## 1. 엔티티 개요

### 1.1. User

후기 작성자 정보를 담는 엔티티입니다.

| 필드명    | 타입    | 제약조건                         | 설명                         |
|----------|---------|----------------------------------|------------------------------|
| id       | String | PK, 4자리 숫자 문자열            | 사용자 ID (예: `"8347"`)   |
| nickname | String | NOT NULL                         | 화면에 표시할 닉네임        |
| createdAt| String | ISO 날짜 `"YYYY-MM-DD"`        | 계정 생성일(간단 용도)      |

> 실제 저장 파일: `data/users.json`  
> 구조: User 객체 배열

---

### 1.2. Zone

지도에서 표시되는 **구역(Zone)** 에 대한 엔티티입니다.

| 필드명        | 타입    | 제약조건        | 설명                                      |
|---------------|---------|-----------------|-------------------------------------------|
| id            | int     | PK              | 구역 ID                                   |
| name          | String  | NOT NULL        | 구역 이름 (예: "정문 원룸촌")          |
| description   | String  | NULL 허용       | 구역에 대한 한 줄 설명                   |
| averageRating | float   | 계산 필드(옵션) | 해당 구역의 평균 평점 (캐시 용도)        |
| reviewCount   | int     | 계산 필드(옵션) | 해당 구역에 속한 후기 수 (캐시 용도)     |

> 실제 저장 파일: `data/zones.json`

---

### 1.3. Review

각 방/구역에 대한 실제 후기 정보를 담는 엔티티입니다.

| 필드명               | 타입       | 제약조건                            | 설명                                       |
|----------------------|------------|-------------------------------------|--------------------------------------------|
| id                   | int        | PK                                  | 후기 고유 ID                              |
| zoneId               | int        | FK → Zone.id, NOT NULL              | 어느 구역에 대한 후기인지                 |
| userId               | String     | FK → User.id, NOT NULL              | 작성자 사용자 ID (4자리 문자열)          |
| nickname             | String     | NOT NULL                            | 작성자 닉네임 (User와 중복 저장)         |
| rating               | int        | 1~5                                 | 평점                                      |
| deposit              | int        | 0 이상                              | 보증금 (단위: 만원)                       |
| monthly              | int        | 0 이상                              | 월세 (단위: 만원)                         |
| maintenanceIncluded  | boolean    | NOT NULL                            | 관리비 포함 여부 (`true` / `false`)       |
| content              | String     | NOT NULL                            | 후기 본문                                 |
| date                 | String     | ISO 날짜 `"YYYY-MM-DD"`           | 작성 날짜                                 |
| imagePaths           | String[]   | 빈 배열 허용                        | 이미지 파일 상대 경로 리스트              |

> 실제 저장 파일: `data/reviews.json`

---

## 2. 관계(Relationships)

### 2.1. 관계 설명

- **User 1 : N Review**
  - 한 사용자는 여러 개의 후기를 작성할 수 있다.
- **Zone 1 : N Review**
  - 하나의 구역에는 여러 개의 후기가 속할 수 있다.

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
imagePaths (JSON 배열)
```

---

## 3. JSON 파일 예시

### 3.1. users.json

```json
[
  {
    "id": "8347",
    "nickname": "컴공21",
    "createdAt": "2025-11-25"
  },
  {
    "id": "1290",
    "nickname": "고양이좋아",
    "createdAt": "2025-11-26"
  }
]
```

### 3.2. zones.json

```json
[
  {
    "id": 1,
    "name": "정문 원룸촌",
    "description": "정문 근처 원룸 밀집 지역",
    "averageRating": 4.2,
    "reviewCount": 5
  },
  {
    "id": 2,
    "name": "후문 고시원/원룸",
    "description": "조용하지만 오래된 건물 많음",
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
    "nickname": "컴공21",
    "rating": 4,
    "deposit": 500,
    "monthly": 45,
    "maintenanceIncluded": true,
    "content": "방음은 약하지만 학교랑 진짜 가까워요.",
    "date": "2025-11-25",
    "imagePaths": ["images/room_101_1.jpg"]
  },
  {
    "id": 102,
    "zoneId": 1,
    "userId": "1290",
    "nickname": "고양이좋아",
    "rating": 5,
    "deposit": 300,
    "monthly": 40,
    "maintenanceIncluded": false,
    "content": "집주인 친절하고 채광 좋아요. 관리비는 별도예요.",
    "date": "2025-11-26",
    "imagePaths": []
  }
]
```

---

## 4. 요약

- **User** : 후기 작성자 정보
- **Zone** : 지도 구역 정보
- **Review** : 구역/사용자에 연결된 후기 정보
- 데이터는 모두 **JSON 파일**로 저장되며, ERD 구조를 그대로 반영한다.
