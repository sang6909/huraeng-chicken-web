# Database Schema (Oracle)

후랭크치킨(호프) 웹사이트 포트폴리오 프로젝트의 DB 스키마입니다.

## DBMS
- Oracle (OCI / Local 모두 사용 가능)

## 실행 파일
- `ddl.sql` : 전체 테이블/제약조건/코멘트 생성 스크립트

## 실행 순서
1. (선택) ADMIN 스키마 준비
2. `ddl.sql` 실행
3. (선택) 시퀀스/초기데이터는 환경에 맞게 추가

## 설계 포인트
- 게시판은 공지/QnA/리뷰를 공용 구조로 설계 (BOARD / BOARD_POST / BOARD_COMMENT / BOARD_FILE)
- 회원은 개인정보(이메일/전화)를 암호문 + 해시로 분리 저장 (TB_USER)
- 로그인 보안 및 남용 방지를 위한 로그 테이블 분리
  - 로그인 실패 추적: `TB_LOGIN_FAIL_LOG`
  - 메일 발송 제한: `TB_MAIL_SEND_LOG`
  - QnA 도배 방지 레이트리밋: `TB_QNA_RATE_LOG`
- 운영 편의 기능
  - 휴무일: `TB_HOLIDAY`
  - 공휴일: `TB_PUBLIC_HOLIDAY`
  - 메인 한줄공지/배너: `SITE_BANNER`
  - 메뉴/카테고리: `MENU`, `MENU_CATEGORY`

## 참고
- 날짜 기본값은 `CURRENT_DATE` 기준(세션 타임존 기준)으로 사용했습니다.
- 성능 인덱스(튜닝 목적)는 포트폴리오 ddl에서는 최소화했습니다.
