# CornerBell — 음악 안전 복싱, 무에타이 및 MMA 콤보 타이머

**CornerBell**(`com.northfield.cornerbell`)은 Kotlin, Jetpack Compose, Material 3, Room, DataStore, Glance로 구축된 다크룸 스튜디오 안드로이드 인터벌 콘솔입니다.

## 주요 기능
- **음악 안전 오디오 포커스 더킹 (`AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK`)**: Spotify 재생을 중단시키거나 충돌시키지 않고 황동 라운드 벨, 10초 나무 클라퍼 경고, 템포 벨, 음성 콤보 콜아웃을 안내합니다.
- **글러브 친화적 방사형 링 Canvas**: 박자 동기화 템포 벨 아크가 있는 동심원 텔레메트리 다이얼, 실시간 마르코프 체인 타격 텔레프롬프터  ticker, 어디서나 탭 가능한 글러브 컨트롤.
- **라운드 타임라인 매트릭스**: 복싱, 무에타이, MMA, 헤비백, 섀도우복싱 프리셋을 위한 커스텀 라운드 빌더.
- **AI 파이트 캠프 코치 (`gemini-2.5-flash`)**: 스파링 노트에서 구조화된 라운드 타이머 및 스탠스 가중치 콤보 덱 생성 (오프라인 결정론적 폴백 포함).
- **캠프 로그 & 컨디션 리포트**: 오프라인 Room 기록, CSV 수출(수식 안전), JSON 백업/복원, 코치용 컨디션 PDF 리포트.
- **네이티브 안드로이드 슈퍼파워**: 잠금 화면 미디어 알림 컨트롤이 포함된 포그라운드 서비스, 빠른 설정 타일, 앱 바로가기, Glance 홈 위젯.

## 소스에서 빌드하기
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## 개인정보 보호 및 라이선스
- 광고 없음, 서드파티 광고 트래커 없음, 100% 오프라인 코어 타이머.
- Apache-2.0 라이선스 — Northfield Software LTD (`support@northfieldsoftware.co.uk`).
