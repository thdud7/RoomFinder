# RoomMap – 지도 기반 자취방/원룸 후기 관리 프로그램

> Java Swing 과제용 프로젝트  
> 추가 설치 없이, **JDK + IntelliJ** 만 있으면 실행 가능한 형태로 설계됨.

---

## 1. 프로젝트 소개

**RoomMap** 은 캠퍼스 주변 원룸/자취방 후기를 지도 기반으로 조회하는 GUI 프로그램입니다.  
지도에서 구역(Zone)을 선택하면, 해당 구역에 대한 후기(Review) 목록과 상세 정보를 볼 수 있습니다.

모든 데이터는 **JSON 파일**로 로컬에 저장되며, 별도의 DB 서버나 환경 설정이 필요 없습니다.  
교수님이 과제를 검사할 때, **프로젝트를 그대로 Import 하고 `Main` 실행만 하면 동작하는 것**을 목표로 합니다.

---

## 2. 주요 기능

- 캠퍼스 주변을 **여러 구역(Zone)** 으로 나눠서 관리
- 각 구역별 **후기(Review) 목록** 조회
- 후기 선택 시 **상세 정보** 표시
- 후기 정보:
  - 평점(1–5)
  - 보증금, 월세, 관리비 포함 여부
  - 텍스트 후기
  - 작성자 닉네임 & 사용자 ID
  - 작성 날짜
  - 선택적 사진 경로(0개 이상)
- 모든 데이터는 다음 JSON 파일들에 저장
  - `zones.json`
  - `reviews.json`
  - `users.json`

---

## 3. 과제 조건을 만족하기 위한 제약 사항

이 프로젝트는 **자바 기반 응용 프로그래밍 / Java Swing 과제**의 조건을 만족하도록 설계되었습니다.

### 3.1. 환경 / 실행 관련 제약

- **추가 설치 금지** 조건을 고려하여:
  - MySQL, MariaDB, Oracle, PostgreSQL, MongoDB 등 **외부 DBMS 설치 금지**
  - Tomcat, Spring Boot 등 **별도 서버 실행 금지**
  - Docker, 별도 개발 환경 세팅 금지
- 실행 방법은 다음과 같아야 합니다.
  - IntelliJ에서 프로젝트 Import
  - `Main` 클래스 실행
  - 별도의 DB 설정, 포트 설정, 계정 설정 없이 동작

### 3.2. 데이터 저장 방식 제약

- **데이터베이스는 “파일 기반(JSON)” 방식만 사용**
  - `src/main/resources/data/` 폴더에 `users.json`, `zones.json`, `reviews.json` 파일 저장
  - 자바의 파일 I/O로 직접 읽고 쓰기
- **외부 DB 서버와의 네트워크 통신 없음**
- JSON은 **“데이터베이스 역할을 하는 로컬 파일”** 로 사용

### 3.3. 라이브러리 / API 사용 제약

- 기본적으로 **Java 표준 라이브러리 + Swing** 중심으로 구현
- JSON 처리 방법:
  - 가능하면 간단한 문자열 파싱 또는 `java.util` / `java.io` 기반 직접 구현
  - 만약 Gson/Jackson 등을 사용한다면:
    - JAR 파일을 프로젝트에 직접 포함시키고
    - **별도의 설치/환경설정 없이** 바로 실행되도록 구성
- 외부 웹 API, 클라우드 서비스, 온라인 DB 등 **네트워크 의존 기능은 사용하지 않음**

### 3.4. 네트워크 / 스레드 관련

- 과제에서 네트워크/스레드가 필수는 아니지만,
  - 사용한다면 **로컬에서만 동작**하고
  - 추가 포트/서버 설치가 필요 없는 수준으로 제한
- 이 프로젝트의 핵심 기능(후기 CRUD, 화면 전환)은 **순수 로컬 GUI + 파일 I/O** 로 구현

---

## 4. 기술 스택

- 언어: **Java**
- GUI: **Java Swing**
- 빌드 도구: IntelliJ 기본 Gradle/Maven 또는 일반 프로젝트 (강의 스타일에 맞게 선택)
- 데이터 저장: **JSON 파일 (파일 기반 “데이터베이스”)**
- 배포/실행:  
  - `Main` 클래스 실행만으로 전체 기능 사용 가능

---

## 5. 프로젝트 구조 (예시)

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
      users.json
      zones.json
      reviews.json
    images/
      map.png
      ...
  README.md
  RoomMap_ERD.md
```

- `model`: 순수 데이터 클래스 (User, Zone, Review)
- `repository`: JSON 파일을 읽고/쓰는 계층
- `service`: 비즈니스 로직 (검증, 정렬, 평균 평점 계산 등)
- `controller`: Swing 화면 이벤트 → Service 호출을 연결
- `resources/data`: 실제 JSON “데이터베이스” 파일
- `images`: 지도 이미지, 후기 사진 등 리소스

---

## 6. 데이터 모델 (요약)

자세한 내용은 **`ERD.md`** 문서 참고.

- `User` – 후기 작성자
- `Zone` – 지도상의 구역
- `Review` – 특정 구역/사용자에 연결된 후기

관계:

- `User 1 : N Review`
- `Zone 1 : N Review`

---

## 7. 실행 방법 (IntelliJ 기준)

1. IntelliJ에서 **Open Project** 또는 **Import Project** 선택
2. 이 프로젝트 루트 폴더 선택
3. JDK 설정 (수업에서 지정한 버전 – 예: Java 8/11/17)
4. `Main` 클래스 열기
5. 우측 상단 Run ▶ 버튼 클릭

추가 설정(DB 설치, 서버 실행 등) 없이 바로 GUI가 떠야 합니다.

---

## 8. 앞으로 구현 시 주의할 점 정리

- **절대 외부 DB 서버를 붙이지 말 것**
- **반드시 JSON 파일만으로 데이터 영속화** 할 것
- Swing 외에 다른 GUI 프레임워크(예: JavaFX)를 섞지 말 것 (수업이 Swing 중심이므로)
- 실행 전에 사용자가 해야 할 추가 환경 설정이 없도록 유지할 것
  - 예: 환경 변수 설정, 시스템 PATH 수정 등 금지
- 코드 상에서도:
  - DB 접속 URL, 계정 정보 등 등장하지 않도록
  - 네트워크를 쓴다면 과제 조건을 다시 확인하고, **핵심 기능은 오프라인에서도 동작**하게 만들 것

---

이 README와 `ERD.md` 를 같이 사용하면,
다른 사람이 이 프로젝트 구조와 제약을 이해하고,
과제 조건을 어기지 않는 선에서 코드를 작성할 수 있습니다.

---

## 9. 로그인 기능

- 프로그램 실행 시 `LoginFrame` 이 먼저 열리며, JSON 파일(`src/main/resources/data/users.json`)에 미리 정의된 계정만 사용할 수 있다.
- 각 사용자 엔트리는 `id`, `password`, `nickname`, `createdAt` 필드를 포함한다.
- 기본 제공 계정 예시:
  - `아이디 8347 / 비밀번호 pass8347`
  - `아이디 1290 / 비밀번호 catlover`
- 로그인에 성공하면 `HomeFrame` (메인 지도)으로 이동하며, 이후 모든 후기 작성 시 현재 로그인한 계정 정보가 자동으로 입력된다.
