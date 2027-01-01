# 🍎 과일상점 (5M-realtime-chat)

과일을 검색하고 주문, 결제, 환불까지 할 수 있는 온라인 과일 쇼핑몰입니다.
관리자는 상품, 주문, 회원, 매출을 한곳에서 관리합니다.

이 프로젝트는 기능 구현에 그치지 않고 **동시에 주문이 몰릴 때의 재고 정확성**과 **데이터가 많을 때의 조회 속도**를 개선하는 데 집중했습니다.

## 📌 목차

1. [주요 기능](#1-주요-기능)
2. [기술 스택](#2-기술-스택)
3. [시스템 구조](#3-시스템-구조)
4. [ERD](#4-erd)
5. [API 목록](#5-api-목록)
6. [핵심 문제 해결](#6-핵심-문제-해결)
7. [실행 방법](#7-실행-방법)
8. [프로젝트 구조](#8-프로젝트-구조)
9. [협업 방식](#9-협업-방식)
10. [팀원](#10-팀원)

## 1. 주요 기능

### 회원

| 기능 | 설명 |
| --- | --- |
| 회원가입, 로그인 | 비밀번호는 BCrypt로 암호화하고, 로그인하면 1시간 동안 쓸 수 있는 JWT를 발급합니다. |
| 상품 조회, 검색 | 목록, 상세, 상품명 검색을 로그인 없이 쓸 수 있습니다. |
| 검색 기록, 인기 검색어 | 내 최근 검색어를 보고 지울 수 있고, 인기 검색어 10개를 보여 줍니다. |
| 장바구니 | 상품 담기, 수량 변경, 삭제를 할 수 있습니다. |
| 주문 | 장바구니 상품을 한 번에 주문하고 주문 내역을 조회합니다. |
| 결제, 환불 | 포트원 V2로 결제하고, 서버가 금액과 주문자를 다시 확인합니다. |

### 관리자

| 기능 | 설명 |
| --- | --- |
| 대시보드 | 기간별 매출, 주문 건수, 환불 건수, 날짜별 매출을 조회합니다. |
| 상품 관리 | 상품을 등록, 수정, 삭제하고 판매 상태와 판매 유형으로 조회합니다. |
| 주문 관리 | 전체 주문을 이메일, 주문번호, 상태로 조회하고 상태를 바꿉니다. |
| 회원 관리 | 회원을 조회합니다. 최고 관리자는 관리자 승인, 거부, 해제를 할 수 있습니다. |

## 2. 기술 스택

| 분류 | 기술 |
| --- | --- |
| 언어, 프레임워크 | Java 17, Spring Boot 4.2.1 |
| 데이터 | Spring Data JPA, MySQL 8.4 |
| 캐시 | Caffeine(인기 검색어), Spring Data Redis(공통 설정) |
| 보안 | Spring Security, JWT(jjwt 0.12.5) |
| 결제 | 포트원 V2 |
| 실시간 통신 | Spring WebSocket |
| 화면 | HTML, CSS, JavaScript |
| 인프라 | AWS EC2, RDS, ECR, Systems Manager |
| 배포 | Docker, GitHub Actions |
| 테스트 | JUnit 5 |

## 3. 시스템 구조

```mermaid
flowchart LR
    user[사용자 브라우저] -->|HTTP 요청| server[EC2<br/>Docker + Spring Boot]
    server --> db[(RDS MySQL)]
    server -->|결제 조회, 취소| portone[포트원]
    user -->|결제창| portone
```

### 자동 배포

```mermaid
flowchart LR
    M[main에 머지] --> B[빌드, 테스트]
    B --> I[Docker 이미지 생성]
    I --> C[ECR에 저장]
    C --> D[SSM으로 EC2에 배포]
    D --> H{상태 확인}
    H -->|정상| O[배포 완료]
    H -->|실패| X[이전 버전으로 복구]
```

- GitHub Actions는 OIDC로 임시 권한을 받아 AWS에 접속합니다. AWS 접근 키를 저장소에 저장하지 않습니다.
- DB 비밀번호와 JWT 키 같은 운영 값은 AWS Parameter Store에서 읽습니다.
- 새 버전이 2분 안에 정상 상태가 되지 않으면 이전 버전을 다시 켭니다.

### 주문과 결제 흐름

```mermaid
sequenceDiagram
    participant U as 회원
    participant S as 서버
    participant D as MySQL
    participant P as 포트원
    U->>S: 주문 요청
    S->>D: 상품 행 잠금 후 재고 확인
    S->>D: 재고 차감, 주문과 결제 대기 저장
    S-->>U: 주문 번호, 결제 ID
    U->>P: 결제창에서 결제
    U->>S: 결제 확인 요청
    S->>P: 실제 결제 상태와 금액 조회
    S->>D: 주문자, 금액 확인 후 결제 완료로 변경
    S-->>U: 결제 완료
```

주문 상태는 다음과 같이 바뀝니다.

- `PENDING`(결제 대기) → `PAID`(결제 완료) → `REFUNDED`(환불 완료)
- `PENDING`(결제 대기) → `CANCELLED`(주문 취소)

## 4. ERD

```mermaid
erDiagram
    USERS ||--o| ADMINS : "관리자 권한"
    USERS ||--o| CARTS : "장바구니"
    USERS ||--o{ ORDERS : "주문"
    USERS ||--o{ SEARCH_HISTORIES : "검색"
    ADMINS ||--o{ PRODUCTS : "등록"
    CARTS ||--o{ CART_ITEMS : "담기"
    PRODUCTS ||--o{ CART_ITEMS : "담긴 상품"
    ORDERS ||--|{ ORDER_ITEMS : "주문 항목"
    PRODUCTS ||--o{ ORDER_ITEMS : "주문된 상품"
    ORDERS ||--o| PAYMENTS : "결제"
    ORDERS ||--o| REFUNDS : "환불"

    USERS {
        bigint id PK
        varchar email
        varchar password
        varchar name
        varchar phone
        varchar birth_date
    }
    ADMINS {
        bigint id PK
        bigint user_id FK
        varchar status
        varchar role
        varchar reject_reason
    }
    PRODUCTS {
        bigint id PK
        bigint admin_id FK
        varchar name
        int price
        int stock
        varchar status
        varchar sale_type
    }
    CARTS {
        bigint id PK
        bigint user_id FK
    }
    CART_ITEMS {
        bigint id PK
        bigint cart_id FK
        bigint user_id FK
        bigint product_id FK
        int quantity
    }
    ORDERS {
        bigint id PK
        bigint user_id FK
        varchar order_number
        varchar status
        int total_amount
        varchar shipping_address
    }
    ORDER_ITEMS {
        bigint id PK
        bigint order_id FK
        bigint product_id FK
        varchar product_name
        int unit_price
        int quantity
    }
    PAYMENTS {
        bigint id PK
        bigint order_id FK
        varchar payment_id
        int amount
        varchar status
    }
    REFUNDS {
        bigint id PK
        bigint order_id FK
        varchar reason
    }
    SEARCH_HISTORIES {
        bigint id PK
        bigint user_id FK
        varchar keyword
    }
```

위 테이블에는 `created_at`, `updated_at`, `deleted_at`이 공통으로 있습니다.
이 밖에 채팅용 `chat_rooms`, `chat_messages`와 웹훅 기록용 `payment_webhook_logs` 테이블이 있습니다.

## 5. API 목록

권한: 🌐 누구나 / 🔐 로그인 회원 / 🛠️ 관리자 / 👑 최고 관리자

### 회원

| 메서드 | 주소 | 설명 | 권한 |
| --- | --- | --- | --- |
| POST | `/auth/signup` | 회원가입 | 🌐 |
| POST | `/auth/login` | 로그인 | 🌐 |
| GET | `/users/me/search-histories` | 내 검색 기록 조회 | 🔐 |
| DELETE | `/users/me/search-histories?keyword=` | 검색 기록 삭제 | 🔐 |
| DELETE | `/users/me/search-histories/all` | 검색 기록 전체 삭제 | 🔐 |
| POST | `/users/me/admin-request` | 관리자 권한 요청 | 🔐 |

### 상품, 검색

| 메서드 | 주소 | 설명 | 권한 |
| --- | --- | --- | --- |
| GET | `/products` | 상품 목록 조회, 검색 | 🌐 |
| GET | `/products/{productId}` | 상품 상세 조회 | 🌐 |
| GET | `/search/popular` | 인기 검색어 조회 | 🌐 |

### 장바구니

| 메서드 | 주소 | 설명 | 권한 |
| --- | --- | --- | --- |
| GET | `/carts` | 장바구니 조회 | 🔐 |
| POST | `/carts/items` | 상품 담기 | 🔐 |
| PATCH | `/carts/items/{cartItemId}` | 수량 변경 | 🔐 |
| DELETE | `/carts/items/{cartItemId}` | 상품 삭제 | 🔐 |

### 주문, 결제

| 메서드 | 주소 | 설명 | 권한 |
| --- | --- | --- | --- |
| POST | `/orders` | 주문 생성 | 🔐 |
| GET | `/orders` | 내 주문 목록 조회 | 🔐 |
| GET | `/orders/{orderId}` | 내 주문 상세 조회 | 🔐 |
| POST | `/payments/confirm` | 결제 확인 | 🔐 |
| POST | `/orders/{orderId}/refunds` | 환불 | 🔐 |

### 관리자

| 메서드 | 주소 | 설명 | 권한 |
| --- | --- | --- | --- |
| GET | `/admin/dashboard?from=&to=` | 대시보드 조회 | 🛠️ |
| GET | `/admin/products` | 상품 목록 조회 | 🛠️ |
| GET | `/admin/products/{productId}` | 상품 상세 조회 | 🛠️ |
| POST | `/admin/products` | 상품 등록 | 🛠️ |
| PATCH | `/admin/products/{productId}` | 상품 수정 | 🛠️ |
| DELETE | `/admin/products/{productId}` | 상품 삭제 | 🛠️ |
| GET | `/admin/orders` | 전체 주문 조회 | 🛠️ |
| PATCH | `/admin/orders/{orderId}/status` | 주문 상태 변경 | 🛠️ |
| GET | `/admin/users` | 회원 목록 조회 | 🛠️ |
| PATCH | `/admin/users/{userId}/admin-status` | 관리자 승인, 거부 | 👑 |
| DELETE | `/admin/users/{userId}/admin` | 관리자 해제 | 👑 |

### 공통 에러 응답

```json
{
  "code": "P002",
  "message": "품절된 상품입니다.",
  "timestamp": "2027-01-01T19:00:00"
}
```

## 6. 핵심 문제 해결

### 6-1. 동시에 주문해도 재고가 맞도록: 비관적 락

- **문제**: 여러 명이 같은 재고를 동시에 읽고 주문하면, 가진 재고보다 많이 팔릴 수 있습니다.
- **해결**: 주문할 때 상품 행을 비관적 락(`PESSIMISTIC_WRITE`)으로 잠가 한 명씩 재고를 확인하고 줄입니다. 상품이 여러 개면 상품 ID 순서로 잠가 데드락 위험을 줄였습니다.
- **결과**: 재고 2,000개인 상품을 1,000명이 5개씩 동시에 주문하는 테스트를 통과했습니다.

| 주문 성공 | 품절 처리 | 판매 수량 | 최종 재고 |
| --- | --- | --- | --- |
| 400명 | 600명 | 2,000개 | 0개 |

### 6-2. 관리자 상품 조회 속도 개선: 복합 인덱스

- **문제**: 상품이 100만 개일 때 관리자가 조건을 골라 조회하면 1초 이상 걸렸습니다.
- **해결**: 정렬 기준이 재고와 등록일로 달라서 복합 인덱스를 2개로 나누었습니다. 고른 조건만 쿼리에 들어가도록 동적 쿼리(`Specification`)도 적용했습니다.
  - `(status, deleted_at, stock, sale_type)`
  - `(status, deleted_at, created_at, sale_type)`
- **결과**: 로컬 DB에 상품 100만 개를 넣고 Postman으로 측정했습니다.

| 조회 조건 | 개선 전 | 개선 후 |
| --- | --- | --- |
| 판매중, 재고 적은 순 | 1,490ms | 303ms |
| 판매중 + 특가, 재고 적은 순 | 약 1,000ms | 268ms |
| 판매 대기, 최근 등록순 | 1,260ms | 197ms |

### 6-3. 인기 검색어 조회 속도 개선: 로컬 캐시

- **문제**: 검색 기록이 약 100만 건일 때 요청마다 DB에서 집계해 느렸고, 동시 요청이 많으면 DB 연결 시간 초과로 실패하는 요청도 있었습니다.
- **해결**: Caffeine 로컬 캐시에 결과를 10분 동안 저장했습니다.
- **결과**: 스레드 100개로 1,000번 요청했을 때 전체 시간이 **86,600ms → 20ms**로 줄고, 실패는 9건에서 0건이 됐습니다. (적용 후 값은 캐시가 저장된 상태에서 측정)

### 6-4. 캐시가 비었을 때 몰리는 요청 막기: 캐시 동기화

- **문제**: 캐시가 비어 있는 순간에 요청이 몰리면 모두 DB를 조회했습니다.
- **해결**: `@Cacheable(sync = true)`로 한 요청만 DB를 조회하고, 나머지는 그 결과를 기다렸다가 함께 쓰게 했습니다.
- **결과**: 스레드 100개로 동시에 요청해 측정했습니다.

| 항목 | 적용 전 | 적용 후 |
| --- | --- | --- |
| DB 조회 횟수 | 80회 | 1회 |
| 전체 소요 시간 | 32,785ms | 2,689ms |
| 실패한 요청 | 20건 | 0건 |

### 6-5. 결제 금액과 주문자 확인

- **문제**: 화면에서 보낸 값만 믿으면 금액을 바꾸거나 다른 회원의 주문을 환불할 수 있습니다.
- **해결**: 서버가 포트원에서 실제 결제 금액을 조회해 주문 금액과 비교하고, 주문한 본인인지 확인합니다. 다른 회원의 주문이면 주문이 있다는 사실도 알 수 없도록 404로 응답합니다.
- **중복 요청**: 주문과 결제 행을 잠그고 처리하며, 이미 끝난 결제나 환불을 다시 요청하면 기존 결과를 돌려줍니다.

## 7. 실행 방법

### 준비물

- Java 17
- Docker Desktop

### 1) 저장소 받기

```bash
git clone https://github.com/Ruka-won/5M-realtime-chat.git
cd 5M-realtime-chat
```

### 2) MySQL, Redis 켜기

프로젝트 폴더에 `.env` 파일을 만들고 사용할 비밀번호를 적습니다. `.env`는 Git에 올리지 않습니다.

```
MYSQL_ROOT_PASSWORD=사용할_비밀번호
```

```bash
docker compose up -d
```

MySQL은 `3307`, Redis는 `6379` 포트를 사용합니다.

### 3) 환경 변수 설정

| 이름 | 필수 | 설명 |
| --- | --- | --- |
| `DB_URL` | O | MySQL 주소 |
| `DB_USERNAME` | O | DB 사용자 이름 |
| `DB_PASSWORD` | O | DB 비밀번호 |
| `JWT_SECRET_KEY` | O | JWT 서명 키 (Base64) |
| `JPA_DDL_AUTO` | 첫 실행 | 테이블을 만들려면 `update` (기본값 `validate`) |
| `ADMIN_SEED_EMAIL` | X | 처음 만들 최고 관리자 이메일 |
| `ADMIN_SEED_PASSWORD` | X | 처음 만들 최고 관리자 비밀번호 |
| `PORTONE_API_SECRET` | 운영 | 포트원 API Secret |

```bash
export DB_URL='jdbc:mysql://localhost:3307/realtime_chat?serverTimezone=Asia/Seoul&characterEncoding=UTF-8&allowPublicKeyRetrieval=true&useSSL=false'
export DB_USERNAME=root
export DB_PASSWORD='사용할_비밀번호'
export JWT_SECRET_KEY="$(openssl rand -base64 48 | tr -d '\r\n')"
export JPA_DDL_AUTO=update
```

### 4) 실행

```bash
./gradlew bootRun
```

브라우저에서 `http://localhost:8080`에 접속합니다.

> 로컬에서는 실제 돈이 나가지 않도록 서버가 가짜 포트원 응답을 사용합니다. 결제 금액이 항상 10,000원으로 응답되므로, 결제 확인은 총액이 10,000원인 주문으로 테스트합니다.

### 5) 테스트

MySQL이 켜져 있고 위 환경 변수가 설정된 상태에서 실행합니다.

```bash
./gradlew test
```

성능 측정 테스트는 많은 데이터가 필요해 기본 실행에서 제외했습니다.

## 8. 프로젝트 구조

```
src/main
├─ java/com/realtimechat
│  ├─ admin      관리자 권한, 대시보드
│  ├─ cart       장바구니
│  ├─ chat       실시간 채팅 (WebSocket)
│  ├─ common     공통 응답, 예외 처리, 보안, 캐시 설정
│  ├─ order      주문
│  ├─ payment    결제, 환불, 포트원 연동
│  ├─ product    상품, 검색 기록, 인기 검색어
│  └─ user       회원가입, 로그인, 회원 조회
└─ resources
   ├─ static                 화면 (HTML, CSS, JavaScript)
   ├─ application.yml        공통 설정
   └─ application-prod.yml   운영 설정
```

## 9. 협업 방식

### 브랜치

`기능 브랜치` → `develop` → `release/x.y` → `main`(자동 배포)

| 브랜치 | 용도 |
| --- | --- |
| `feat/*`, `fix/*`, `refactor/*`, `test/*` | 이슈별 작업 |
| `develop` | 완성된 기능을 모으는 곳 |
| `release/x.y` | 배포 준비 |
| `main` | 운영 서버에 배포된 코드 |

### 작업 순서

1. GitHub 이슈에 할 일을 적습니다.
2. 이슈 번호로 브랜치를 만들어 작업합니다.
3. `develop`으로 PR을 올리면 빌드와 테스트가 자동으로 실행됩니다.
4. 팀원의 리뷰와 승인을 받은 뒤 머지합니다.

## 10. 팀원

| GitHub | 주요 담당 |
| --- | --- |
| [원주호](https://github.com/Ruka-won) | 공통 응답과 예외 처리, 화면, AWS와 CI/CD, 관리자 상품 조회 인덱스 |
| [정재원](https://github.com/ApprendistaKR) | 상품, 장바구니, 주문, 재고 동시성 제어 |
| [이건명](https://github.com/Leegunmyeong) | 관리자 권한, 대시보드, 상품 검색, 검색 기록, Redis 캐시 설정 |
| [손현식](https://github.com/a01090462896-web) | 회원가입과 로그인, JWT 인증, 인기 검색어 캐시, 검색 기록 자동 삭제 |
| [문성제](https://github.com/seongjemoon) | 포트원 결제와 환불, 실시간 채팅 기본 기능 |

