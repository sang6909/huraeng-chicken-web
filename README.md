# 🍗 후랭크치킨 호프 홈페이지 (Huraeng Chicken Web)

실제 매장 운영을 가정하여  
메뉴 · 공지 · 휴무 · 회원 · 관리자 기능까지 포함한  
**Java 기반 웹 서비스**를 직접 설계·구현한 프로젝트입니다.

단순 화면 구현이 아닌,  
실제 운영 환경에서 필요한 **관리자 기능 · 보안 · 데이터 관리 구조**를 중심으로 개발했습니다.

---

## 🔗 프로젝트 주소
- 사용자 페이지: https://huraengk.shop  
- 관리자 페이지: `/admin` (관리자 권한 필요)

---

## 🛠 기술 스택

### Backend
- Java 8  
- Spring MVC  
- MyBatis  
- Oracle DB (OCI Autonomous DB)

### Frontend
- JSP / JSTL  
- JavaScript (Vanilla)  
- HTML5 / CSS3  

### Infra / Tool
- Apache Tomcat  
- Git / GitHub  
- eGovFrame 3.10  

---

## 📌 주요 기능

### 👤 회원 / 인증
- 회원가입 및 이메일 인증
- 로그인 실패 횟수 기반 계정 잠금
- 비밀번호 재설정 메일 발송
- 관리자 / 일반회원 권한 분리

### 🧑‍💼 관리자 기능
- **회원 관리**
  - 회원 조회
  - 권한 변경 (USER / ADMIN)
  - 상태 변경 및 로그인 잠금 해제
- **메뉴 관리**
  - 카테고리별 메뉴 등록/수정
  - 노출 여부 / 품절 처리
  - 시그니처 메뉴 관리
- **공지 및 배너**
  - 메인 한줄 공지 관리
  - 노출 기간 설정
- **휴무 관리**
  - 매장 휴무일 캘린더 관리
  - 공휴일 자동 등록 (공공 API 연동)

### 📝 게시판
- 공지사항 / Q&A 게시판
- 비회원 Q&A 작성
- 답변 여부 관리
- 첨부파일 업로드

---

## 🔐 보안 및 안정성 설계
- 비밀번호 단방향 해시 저장
- 이메일 / 연락처 암호화 + 해시 분리 저장
- 로그인 실패 로그 기록
- Q&A 도배 방지 (IP 해시 기반)
- Soft Delete 정책 적용 (USE_YN / DEL_YN)

---

## 🗂 DB 설계
- 20여 개 테이블 직접 설계
- 모든 테이블 및 컬럼에 COMMENT 작성
- 소프트 삭제 및 이력 보존 구조
- 날짜 컬럼 `CURRENT_DATE` 기준 통일

📁 DB 스크립트 위치  
- /db/ddl.sql


---

## ⚙️ 실행 방법

### 1. 환경 설정
`globals.sample.properties` 파일을 참고하여  
`globals.properties` 파일을 생성 후 DB 정보를 설정합니다.

Globals.DriverClassName=
Globals.Url=
Globals.UserName=
Globals.Password=


※ 실제 정보는 Git에 포함되지 않습니다.

---

### 2. 데이터베이스
- Oracle DB 사용
- `/db/ddl.sql` 실행

---

### 3. 실행
- Apache Tomcat 8.5 이상
- Context Path: `/hoprestaurant`

---

## 📁 프로젝트 구조
hoprestaurant
├─ src
├─ db
│ └─ ddl.sql
├─ README.md
└─ pom.xml


---

## 🎯 프로젝트 목적
- 실제 매장 운영 기준의 웹 서비스 설계 경험
- 관리자 관점의 기능 및 보안 고려
- CRUD를 넘어선 운영 및 유지보수 관점 개발

---

## 👤 개발자
- 이름: 윤상권  
- GitHub: https://github.com/sang6909  

---

## 📌 참고 사항
- 포트폴리오 목적의 프로젝트입니다.
- 민감 정보는 샘플 파일로 대체되어 있습니다.

---