# 개인정보 처리방침 — LugTone

**시행일:** 2026년 12월 28일  
**개발사:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**주소:** 89 Queens Head Road, Birmingham, UK  
**패키지 ID:** `com.northfield.lugtone`

## 1. 로컬 우선 어쿠스틱 처리 (오디오 녹음 저장 없음)
LugTone은 방사형 드럼헤드 작업대에서 듣기를 시작할 때 기기 마이크(`android.permission.RECORD_AUDIO`)에 실시간으로 독점 접근합니다. 오디오 샘플은 트랜전트 게이트 FFT 및 고르첼 DSP 엔진을 사용하여 기본음 `(0,1)` 및 러그 엣지 `(1,1)` 주파수를 계산하기 위해 기기의 휘발성 메모리에서만 엄격하게 처리됩니다. **LugTone은 원본 마이크 오디오를 절대 녹음, 저장 또는 업로드하지 않습니다.**

## 2. 오프라인 스토리지
모든 드럼 킷 프로필, 배터 및 레조넌트 Hz 목표, 러그 측정값, 헤드 마모 장력 편차 로그는 Android Room과 DataStore를 사용하여 기기에 로컬로 저장됩니다. 언제든지 로컬 데이터를 내보내거나 삭제할 수 있습니다.

## 3. 선택적 Google 로그인 및 클라우드 킷 볼트 동기화 (Pro)
Android Credential Manager와 Firebase 인증(`fleet-04-maani` 하위의 테넌트 격리)을 통한 Google 로그인은 **100% 선택 사항**이며 드럼을 오프라인에서 조율하는 데 전혀 필요하지 않습니다. 로그인하여 클라우드 킷 볼트 동기화를 활성화하면 사용자 ID, 표시 메타데이터, 저장된 킷/쉘/편차 레코드가 비공개 테넌트 범위의 클라우드 Firestore 경로(`/users/{uid}/...`)에 저장됩니다.

## 4. 선택적 AI 드럼헤드 및 스네어 어드바이저 (Pro)
Android 사진 선택기에서 선택한 사진과 측정된 쉘 Hz JSON을 Pro AI 어쿠스틱 어드바이저에 전달하면, 해당 이미지와 구조화된 쉘 튜닝 요약이 튜닝 목표와 버즈 진단을 생성할 목적으로만 Firebase AI Logic(`gemini-2.5-flash`)으로 HTTPS를 통해 안전하게 전송됩니다. 사진은 백그라운드에서 절대 접근되지 않습니다.

## 5. Google Play 빌링
인앱 구독 및 평생 이용권(`lugtone_pro_monthly`, `lugtone_pro_yearly`, `lugtone_pro_lifetime`)은 Google Play Billing을 통해서만 독점 처리됩니다. Northfield Software LTD는 결제 카드 세부 정보를 수집하거나 저장하지 않습니다.

## 6. 연락처 및 삭제 요청
클라우드 계정 또는 동기화된 데이터 삭제를 요청하려면 `maanindersinghsidhu@gmail.com`으로 `LugTone Data Deletion` 제목의 이메일을 보내주세요.