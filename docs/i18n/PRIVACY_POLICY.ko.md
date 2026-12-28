# 개인정보 처리방침 — CornerBell

**시행일:** 2026년 12월 28일  
**개발사:** Northfield Software LTD (Maani Singh)  
**문의:** `support@northfieldsoftware.co.uk`  
**주소:** 89 Queens Head Road, Birmingham, United Kingdom

## 1. 오프라인 우선 아키텍처
CornerBell은 라운드 타이머, 황동 벨 합성, 오디오 더킹, 마르코프 콤보 콜아웃, Room 캠프 로그를 **기기에서 100% 로컬로 실행**하며 강제 계정 가입이나 서드파티 광고 트래커가 전혀 없습니다.

## 2. 선택적 클라우드 동기화 및 AI 코치
- **Google 로그인 및 클라우드 Firestore (선택 사항):** 설정에서 로그인을 선택하면 커스텀 라운드 프리셋, 콤보 덱, 캠프 로그가 기기 간 동기화 목적으로만 Firebase Firestore(`fleet-04-maani`, 데이터베이스 `corner-bell`) 내의 테넌트 격리된 사용자 레코드(`/users/{uid}/...`)에 저장됩니다.
- **Firebase AI 로직 (선택 사항):** "코치 플랜 생성"을 탭하면 구조화된 운동 계획을 생성하기 위해 트레이닝 프롬프트가 Gemini 2.5 Flash로 전송됩니다. 프롬프트는 판매되거나 광고에 사용되지 않습니다.

## 3. 사용되는 권한
- `FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_MEDIA_PLAYBACK`: 화면이 꺼져 있는 동안에도 라운드 벨과 음성 콜아웃이 안정적으로 작동하도록 유지합니다.
- `POST_NOTIFICATIONS`: 잠금 화면 라운드 컨트롤(일시정지, 건너뛰기, 중지)을 표시합니다.

## 4. 데이터 삭제
앱 내에서 언제든지 로컬 캠프 로그, 커스텀 프리셋, 콤보 덱을 삭제하거나 로그아웃한 후 `support@northfieldsoftware.co.uk`으로 이메일을 보내 전체 계정 데이터 삭제를 요청할 수 있습니다.
