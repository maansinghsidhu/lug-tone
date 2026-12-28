# LugTone — 드럼 러그 피치 튜너 & 오버톤 이퀄라이저

**LugTone** (`com.northfield.lugtone`)은 Kotlin, Jetpack Compose, Material 3로 구축된 정밀 어쿠스틱 드럼헤드 튜닝 작업대입니다.

## 주요 특징
- **방사형 원형 드럼헤드 러그맵 작업대:** 4/6/8/10/12러그 폴리곤 레이더를 통해 각 텐션로드의 실시간 Hz, 목표 링, 애니메이션 스타패턴 토크 화살표를 시각화합니다.
- **트랜전트 게이트 베셀 모드 DSP:** 파라볼릭 보간 FFT + 고르첼 개선을 통해 원형 막 `(0,1)` 중앙 기본음과 `(1,1)` 러그 엣지 피치를 사용자 잠금 주파수 대역 내에서 분리하여 텐션로드 부근의 주파수 휜 현상을 방지합니다.
- **정밀 햅틱 잠금 진동 및 앱 숏컷:** 러그가 목표 `±0.5 Hz` 내에 도달할 때 촉각적 진동을 제공하며, 스네어, 톰, 킥용 빠른 실행 숏컷과 젯팩 글랜스 홈 화면 위젯을 지원합니다.
- **킷 매트릭스 및 음정 간격 스페이싱:** 스네어, 킥, 톰 전반에 걸친 배터 대 레조넌트 Hz 비율, 반음 델타, 킷 전체 인터벌 스페이싱을 지원하며 CSV 및 브랜드 PDF 튜닝 카드 내보내기를 제공합니다.
- **선택적 Pro 기능:** Play Billing v8 (`$3.99/월`, `$24.99/년`, `$49.99` 평생), Firebase AI Logic (`gemini-2.5-flash`) 멀티모달 드럼헤드 및 버즈 어드바이저, 테넌트 격리형 클라우드 Firestore 킷 볼트 동기화 지원.

## 빌드 및 검증
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew bundleRelease
```

## 개인정보 보호 및 라이선스
- 광고 없음, 강제 로그인 없음, 마이크 오디오 저장 없음. [PRIVACY_POLICY.ko.md](PRIVACY_POLICY.ko.md) 참조.
- [Apache License 2.0](LICENSE)에 따라 라이선스됨.