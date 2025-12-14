바로 문서 형태로 정리해볼게.
이 문서만 있으면 Codex가 백엔드/서비스 레이어 + JSON 저장 구조까지 충분히 구현할 수 있게 설계해둘게.

---

# 1. 시스템 개요

## 1.1. 프로젝트 이름(가칭)

**RoomFinder** – 지도 기반 자취방/원룸 후기 관리 프로그램

## 1.2. 주요 기능

* 캠퍼스 주변을 **구역(Zone)** 으로 나눠서 지도에 표시
* 각 구역별 **원룸/자취방 후기(Review)** 목록 조회
* 특정 후기를 클릭하면 **상세 정보** 보기
* 후기에는 다음 정보가 포함됨:

  * 평점(1–5)
  * 보증금, 월세, 관리비 포함 여부
  * 방에 대한 텍스트 후기
  * 작성자 닉네임 & 사용자 ID
  * 작성 날짜
  * 선택적 사진 경로(0개 이상)
* 데이터는 **JSON 파일(reviews.json, users.json, zones.json)** 로 저장/불러오기
  (별도 DBMS 설치 없이 동작)

---

# 2. ERD (논리 데이터 모델)

JSON 파일을 쓰지만, 구조 설계를 위해 **관계형 ERD** 로 기술한다.

## 2.1. 엔티티 목록

* `User` : 후기 작성자
* `Zone` : 지도 상의 구역(예: 정문 앞, 후문 원룸촌 등)
* `Review` : 방/구역에 대한 후기

## 2.2. 관계

* **User 1 : N Review**

  * 한 사용자는 여러 개의 후기를 작성할 수 있다.
* **Zone 1 : N Review**

  * 하나의 구역에는 여러 개의 후기가 속할 수 있다.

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
imagePaths (JSON 배열)
```

---

## 2.3. 엔티티 상세 정의

### 2.3.1. User

| 필드명       | 타입     | 제약조건                  | 설명                   |
| --------- | ------ | --------------------- | -------------------- |
| id        | String | PK, 4자리 숫자 문자열        | 사용자 ID (예: `"8347"`) |
| nickname  | String | NOT NULL              | 화면에 보여줄 닉네임          |
| createdAt | String | ISO 날짜 `"YYYY-MM-DD"` | 계정 생성일(간단용)          |

> 실제 저장 위치: `data/users.json`
> JSON 형태: User 객체 배열

예시 (`users.json`):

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

---

### 2.3.2. Zone

| 필드명           | 타입     | 제약조건      | 설명                   |
| ------------- | ------ | --------- | -------------------- |
| id            | int    | PK        | 구역 ID                |
| name          | String | NOT NULL  | 구역 이름 (예: "정문 원룸촌")  |
| description   | String | NULL 허용   | 한 줄 설명               |
| averageRating | float  | 계산 필드(옵션) | 해당 구역의 평균 평점 (캐시용)   |
| reviewCount   | int    | 계산 필드(옵션) | 해당 구역에 속한 후기 수 (캐시용) |

> 실제 저장 위치: `data/zones.json`

예시 (`zones.json`):

```json
[
  { "id": 1, "name": "정문 원룸촌", "description": "정문 근처 원룸 밀집 지역", "averageRating": 4.2, "reviewCount": 5 },
  { "id": 2, "name": "후문 고시원/원룸", "description": "조용하지만 오래된 건물 많음", "averageRating": 3.8, "reviewCount": 3 }
]
```

---

### 2.3.3. Review

| 필드명                 | 타입       | 제약조건                   | 설명                         |
| ------------------- | -------- | ---------------------- | -------------------------- |
| id                  | int      | PK                     | 후기 고유 ID                   |
| zoneId              | int      | FK → Zone.id, NOT NULL | 어느 구역에 대한 후기인지             |
| userId              | String   | FK → User.id, NOT NULL | 작성자 사용자 ID (4자리 문자열)       |
| nickname            | String   | NOT NULL               | 작성자 닉네임(중복 저장, User와 별개)   |
| rating              | int      | 1~5                    | 평점                         |
| deposit             | int      | 0 이상                   | 보증금 (단위: 만원)               |
| monthly             | int      | 0 이상                   | 월세 (단위: 만원)                |
| maintenanceIncluded | boolean  | NOT NULL               | 관리비 포함 여부 (`true`/`false`) |
| content             | String   | NOT NULL               | 후기 본문                      |
| date                | String   | ISO 날짜 `"YYYY-MM-DD"`  | 작성 날짜                      |
| imagePaths          | String[] | 빈 배열 허용                | 이미지 파일 상대 경로 리스트           |

> 실제 저장 위치: `data/reviews.json`

예시 (`reviews.json`):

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

# 3. API 명세서 (논리적 REST / 서비스 레이어)

> ⚠ 실제 구현은 HTTP 서버가 아니라 **서비스 클래스 메서드** 로 매핑해도 됨.
> 아래 명세는 *REST 스타일* 로 작성했지만, “어떤 입력을 받으면 어떤 JSON을 리턴해야 하는지”를 규정한 것이라고 보면 됨.

예:

* `GET /zones` → `ZoneService.getAllZones()`
* `POST /zones/{zoneId}/reviews` → `ReviewService.createReview(zoneId, ReviewCreateRequest req)`

---

## 3.1. Zone 관련 API

### 3.1.1. GET /zones

**설명**: 모든 구역 리스트 조회

* **요청 파라미터**: 없음
* **응답 200 OK**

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

---

### 3.1.2. GET /zones/{zoneId}

**설명**: 특정 구역 정보 조회

* **요청 경로 변수**

  * `zoneId` (int) – 구역 ID
* **응답 200 OK**

```json
{
  "id": 1,
  "name": "정문 원룸촌",
  "description": "정문 근처 원룸 밀집 지역",
  "averageRating": 4.2,
  "reviewCount": 5
}
```

* **응답 404 Not Found**: zoneId에 해당하는 구역이 없을 때

---

### 3.1.3. GET /zones/{zoneId}/reviews

**설명**: 특정 구역에 속한 후기 리스트 조회

* **요청 경로 변수**

  * `zoneId` (int)
* **옵션 쿼리 파라미터**

  * `sort` = `"date"`(기본) / `"rating"`
  * `order` = `"asc"` / `"desc"` (기본: `"desc"`)
* **응답 200 OK**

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

## 3.2. Review 관련 API

### 3.2.1. POST /zones/{zoneId}/reviews

**설명**: 특정 구역에 후기 작성

* **요청 경로 변수**

  * `zoneId` (int)
* **요청 바디 (JSON)**

```json
{
  "userId": "8347",
  "nickname": "컴공21",
  "rating": 4,
  "deposit": 500,
  "monthly": 45,
  "maintenanceIncluded": true,
  "content": "방음은 약하지만 학교랑 진짜 가까워요.",
  "date": "2025-11-25",
  "imagePaths": ["images/room_101_1.jpg"]
}
```

* **검증 규칙**

  * `rating` : 1~5 이내 정수
  * `deposit`, `monthly`: 0 이상 정수
  * `userId` : 존재하는 User.id 여야 함
  * `nickname` : 빈 문자열 금지

* **처리 로직**

  1. `reviews.json` 을 읽어서 마지막 `id` 이후 값으로 새 `id` 부여
  2. 새 Review 객체를 JSON 배열에 추가
  3. `zones.json` 의 `averageRating`, `reviewCount` 업데이트(선택)
  4. 저장 후 생성된 Review를 응답

* **응답 201 Created**

```json
{
  "id": 103,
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
}
```

---

### 3.2.2. GET /reviews/{reviewId}

**설명**: 후기 상세 조회

* **요청 경로 변수**

  * `reviewId` (int)
* **응답 200 OK**

```json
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
}
```

* **응답 404 Not Found**: 없는 후기 ID

---

### 3.2.3. PUT /reviews/{reviewId}

**설명**: 후기 수정

* **요청 경로 변수**

  * `reviewId` (int)
* **요청 바디 (JSON)** – 수정 가능한 필드만 포함

```json
{
  "rating": 5,
  "deposit": 500,
  "monthly": 45,
  "maintenanceIncluded": true,
  "content": "소음은 괜찮고 위치도 최고라서 별 5개 줍니다.",
  "imagePaths": ["images/room_101_1.jpg", "images/room_101_2.jpg"]
}
```

* **처리 로직**

  1. `reviews.json` 에서 해당 `reviewId` 를 가진 객체 검색
  2. 존재하지 않으면 404
  3. 전달된 필드만 덮어쓰기
  4. `zones.json` 의 평균 평점 다시 계산(선택)
* **응답 200 OK** – 수정된 전체 Review 객체

---

### 3.2.4. DELETE /reviews/{reviewId}

**설명**: 후기 삭제

* **요청 경로 변수**

  * `reviewId` (int)
* **처리 로직**

  1. `reviews.json` 에서 해당 ID 제거
  2. `zones.json` 의 평균 평점, 리뷰 수 재계산(선택)
* **응답 204 No Content** – 바디 없음

---

## 3.3. User 관련 API

### 3.3.1. POST /users

**설명**: 새 사용자 생성 (간단한 닉네임 등록 용도)

* **요청 바디**

```json
{
  "nickname": "컴공21"
}
```

* **처리 로직**

  1. 랜덤한 4자리 숫자 문자열 생성 (중복 방지)
  2. `users.json` 에 새 User 객체 추가
  3. `createdAt` 는 오늘 날짜로 설정
* **응답 201 Created**

```json
{
  "id": "8347",
  "nickname": "컴공21",
  "createdAt": "2025-11-25"
}
```

---

### 3.3.2. GET /users/{userId}

* **요청 경로 변수**

  * `userId` (String, 예: `"8347"`)
* **응답 200 OK**

```json
{
  "id": "8347",
  "nickname": "컴공21",
  "createdAt": "2025-11-25"
}
```

* **응답 404 Not Found**: 존재하지 않는 userId

---

### 3.3.3. GET /users/{userId}/reviews

**설명**: 특정 사용자가 작성한 모든 후기 조회

* **요청 경로 변수**

  * `userId` (String)
* **응답 200 OK**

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
  }
]
```

---

## 3.4. 통계/검색 API (선택 구현)

### 3.4.1. GET /search/reviews

**설명**: 키워드로 후기 검색

* **쿼리 파라미터**

  * `keyword` (String, 필수) – content, nickname 에 포함되는 문자열
* **응답 200 OK**

```json
[
  {
    "id": 102,
    "zoneId": 1,
    "userId": "1290",
    "nickname": "고양이좋아",
    "rating": 5,
    "deposit": 300,
    "monthly": 40,
    "maintenanceIncluded": false,
    "content": "채광 좋아요. 고양이가 햇볕 쬐기 좋아함.",
    "date": "2025-11-26",
    "imagePaths": []
  }
]
```

---

# 4. 파일 구조 제안

Codex가 참고하기 좋게 기본 디렉터리 구조도 같이 적어둘게.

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

* `repository` 계층은 위 API 명세를 기준으로 JSON 파일을 읽고/쓰는 책임을 지고,
* `service` 계층은 검증, 정렬, 평균 평점 계산 등의 비즈니스 로직을 수행,
* `controller` 계층은 Swing 화면 이벤트와 service를 연결하는 역할.


