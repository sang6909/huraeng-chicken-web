# 후랭크치킨(호프) 웹사이트 - JSP/Spring/MyBatis

후랭크치킨 매장용 웹사이트(사용자 페이지 + 관리자 페이지) 포트폴리오 프로젝트입니다.  
JSP 기반 화면과 Spring MVC, MyBatis(Oracle)를 사용해 CRUD/운영 기능을 구현했습니다.

## 주요 기능
### 사용자
- 메뉴 리스트/상세(카드형 UI)
- 공지 안내(메인 노출)
- 휴무 달력 조회
- Q&A 게시판(회원/비회원 작성 흐름)
- 회원가입/로그인/마이페이지(문의 내역 등)

### 관리자
- 관리자 대시보드
- 메뉴 관리(등록/수정/노출/품절/이미지 업로드)
- 카테고리 관리
- 한줄 공지 관리(기간/링크 포함)
- 휴무 관리(달력 클릭 등록/해제)
- 공휴일 관리(연도별 관리/ 공휴일 API 적용)
- 회원 관리(권한/상태 변경, 로그인 잠금 해제)

## 기술 스택
- Java 1.8
- Spring MVC
- MyBatis
- JSP/JSTL, jQuery
- Oracle DB

## 실행 방법(로컬)
1) Oracle DB 준비 후 스키마/테이블 생성  
2) `globals.sample.properties`를 복사해 `globals.properties` 생성
3) `globals.properties`에서 DB 접속 정보/메일 정보/업로드 경로/키 값을 환경에 맞게 설정
4) Tomcat 실행 후 접속

> 보안상 `globals.properties`는 Git에 포함하지 않습니다.

## 설정 파일
- `globals.sample.properties` : 샘플(커밋됨)
- `globals.properties` : 실제 환경 설정(커밋 제외)

## 보안/운영 고려사항
- 관리자 페이지는 로그인/권한(ADMIN) 체크 후 접근 가능
- 개인정보는 암호화/해시 저장을 고려한 구조(TB_USER)
- 관리자 회원 목록은 개인정보 최소 노출 원칙으로 상태/권한 중심으로 설계
