# 📱 RecyclingHelper 실제 핸드폰 테스트 가이드

## ✅ 앱 설정 확인

### **지원 기기**
```
minSdk: 26 (Android 8.0 Oreo)
targetSdk: 34 (Android 14)

지원 기기:
✅ Android 8.0 이상 모든 기기
✅ 2018년 이후 출시된 대부분의 스마트폰
```

### **필요 권한**
```xml
✅ CAMERA - 카메라 촬영
✅ READ_MEDIA_IMAGES - 갤러리 접근
✅ INTERNET - TensorFlow Lite 모델
✅ ACCESS_NETWORK_STATE - 네트워크 상태
```

---

## 1️⃣ 핸드폰 설정

### **개발자 옵션 활성화**

**삼성 갤럭시:**
```
설정 → 휴대전화 정보 → 소프트웨어 정보 
→ 빌드 번호 7번 탭! 👆👆👆👆👆👆👆
```

**일반 안드로이드 (Pixel, LG 등):**
```
설정 → 휴대전화 정보 → 빌드 번호 7번 탭!
```

**"개발자가 되었습니다!" 메시지 표시 ✅**

### **USB 디버깅 켜기**

```
설정 → 개발자 옵션 → USB 디버깅 ON ✅
```

---

## 2️⃣ Android Studio 연결

### **USB 케이블 연결**

1. **USB 케이블**로 핸드폰 ↔ 컴퓨터 연결
2. 핸드폰 화면에 **"USB 디버깅 허용하시겠습니까?"** 팝업
3. ✅ **허용** 클릭
4. ✅ **이 컴퓨터를 항상 허용** 체크

### **Android Studio에서 기기 확인**

**상단 툴바:**
```
┌──────────────────────────────────────────┐
│ app ▼  │  SM-G991N (Android 14) ▼  │ ▶  │
│        │  ← 연결된 핸드폰!          │    │
└──────────────────────────────────────────┘
```

**기기가 안 보이면:**
```bash
# Android Studio → Terminal
adb kill-server
adb start-server
adb devices

출력:
List of devices attached
R3CN30ABCDE    device    ← 연결됨! ✅
```

---

## 3️⃣ 앱 실행

### **Run 버튼 클릭**

1. **상단 툴바**에서 연결된 기기 선택
2. **▶ Run** 버튼 클릭 (또는 `Shift + F10`)
3. 앱 빌드 → 설치 → 자동 실행!

### **빌드 과정**
```
┌─────────────────────────────────────┐
│ Build Output                        │
├─────────────────────────────────────┤
│ > Task :app:compileDebugKotlin      │
│ > Task :app:processDebugResources   │
│ > Task :app:packageDebug            │
│ > Task :app:installDebug            │
│                                     │
│ BUILD SUCCESSFUL in 45s             │
│ 87 actionable tasks: 87 executed    │
└─────────────────────────────────────┘

앱이 핸드폰에 설치되었습니다! 🎉
```

---

## 4️⃣ 첫 실행 (권한 요청)

### **카메라 권한**
```
┌───────────────────────────────────┐
│  🎉 RecyclingHelper               │
├───────────────────────────────────┤
│                                   │
│  카메라 권한이 필요합니다          │
│                                   │
│  사진을 촬영하여 재활용품을        │
│  분석할 수 있습니다                │
│                                   │
│  [ 거부 ]        [ 허용 ]  ✅     │
└───────────────────────────────────┘
```

**✅ 허용** 클릭!

### **갤러리 권한**
```
┌───────────────────────────────────┐
│  🎉 RecyclingHelper               │
├───────────────────────────────────┤
│                                   │
│  사진 접근 권한이 필요합니다       │
│                                   │
│  [ 거부 ]        [ 허용 ]  ✅     │
└───────────────────────────────────┘
```

**✅ 허용** 클릭!

---

## 5️⃣ 다중 객체 탐지 테스트

### **테스트 시나리오 1: 책상 위 쓰레기**

**준비물:**
- 플라스틱 병
- 종이박스
- 캔

**테스트:**
```
1. 앱 실행
2. 메인 화면 → 📷 카메라 버튼 클릭
3. 카메라 화면 → 3개 물건을 한 화면에 배치
4. 촬영 버튼 클릭! 📸
5. AI 분석 중... (1.5초)
6. 결과 확인!

━━━━━━━━━━━━━━━━━━━━━━
✓ 분석 완료!

[사진]

감지된 물품: 3개

[플라스틱]  89%
[종이]      82%
[금속]      75%

재활용 가능: 3개
일반쓰레기: 0개
━━━━━━━━━━━━━━━━━━━━━━

[재촬영]  [홈으로]
```

**✅ 성공!** 3개 모두 인식됨!

### **테스트 시나리오 2: 통계 확인**

```
1. 홈 화면 → 📊 통계 버튼 클릭
2. 통계 화면 확인

━━━━━━━━━━━━━━━━━━━━━━
📊 오늘의 재활용 통계

📷 총 촬영: 1회
🔍 탐지 객체: 3개
📈 평균: 3.0개/회

카테고리별:
  플라스틱: 1개 (33%)
  종이: 1개 (33%)
  금속: 1개 (33%)

♻️ 재활용: 3개
🗑️ 일반쓰레기: 0개

재활용률: 100%
━━━━━━━━━━━━━━━━━━━━━━
```

**✅ 통계 정상 작동!**

---

## 6️⃣ Logcat으로 디버깅

### **Logcat 열기**

**Android Studio 하단:**
```
┌─────────────────────────────────────────┐
│ Logcat                                  │
├─────────────────────────────────────────┤
│ [필터] [Debug ▼] [com.recycling.helper] │
├─────────────────────────────────────────┤
│ 12:05:23.456  D/AnalysisScreen: ✅ 저장  │
│ 12:05:23.457  D/MultiDetection: 탐지: 3  │
│ 12:05:23.458  D/MultiDetection:  - 플라  │
│ 12:05:23.459  D/MultiDetection:  - 종이  │
│ 12:05:23.460  D/MultiDetection:  - 금속  │
└─────────────────────────────────────────┘
```

**필터 설정:**
- Package: `com.recycling.helper` 선택
- Log Level: `Debug` 선택
- Tag: `MultiDetectionRecorder` 검색

**주요 로그 메시지:**
```
D/MultiDetectionRecorder: ✅ 저장 완료!
D/MultiDetectionRecorder:    세션 ID: session_xxx
D/MultiDetectionRecorder:    탐지 객체: 3개
D/MultiDetectionRecorder:    - 플라스틱: 89%
D/MultiDetectionRecorder:    - 종이: 82%
D/MultiDetectionRecorder:    - 금속: 75%
```

---

## 7️⃣ 문제 해결

### **❌ "기기가 안 보여요!"**

**해결 방법:**
```bash
# 1. ADB 재시작
adb kill-server
adb start-server

# 2. 연결 확인
adb devices
```

### **❌ "unauthorized"**

**해결 방법:**
1. 핸드폰 잠금 해제
2. USB 디버깅 허용 팝업 다시 확인
3. 개발자 옵션 → USB 디버깅 인증 취소 → 재연결

### **❌ "Installation failed"**

**해결 방법:**
```
1. 기존 앱 삭제 (핸드폰에서)
2. Clean Project (Build → Clean Project)
3. Rebuild Project (Build → Rebuild Project)
4. 다시 Run
```

### **❌ "카메라가 안 열려요!"**

**해결 방법:**
1. 설정 → 앱 → RecyclingHelper
2. 권한 → 카메라 → 허용
3. 앱 재시작

---

## 8️⃣ Release APK 생성 (배포용)

### **APK 빌드**

```
1. Android Studio 메뉴
   → Build → Build Bundle(s) / APK(s)
   → Build APK(s)

2. 빌드 완료 후 locate 클릭

3. 경로:
   RecyclingHelper/app/build/outputs/apk/release/
   app-release.apk ← 이 파일!

4. APK 파일을 핸드폰으로 전송
   (이메일, USB, 클라우드 등)

5. 핸드폰에서 APK 설치
```

---

## 🎯 체크리스트

### **연결 전**
- ✅ USB 디버깅 활성화
- ✅ 개발자 옵션 ON
- ✅ USB 케이블 정상
- ✅ Android Studio 실행

### **연결 후**
- ✅ adb devices로 기기 확인
- ✅ 상단 툴바에 기기 표시
- ✅ 빌드 성공
- ✅ 앱 자동 실행

### **테스트 후**
- ✅ 카메라 권한 허용
- ✅ 다중 객체 인식 성공
- ✅ 통계 저장 확인
- ✅ Logcat 로그 확인

---

## 📊 테스트 결과 예시

### **성공적인 테스트**
```
✅ 물건 3개 촬영
✅ AI 분석 완료 (1.5초)
✅ 3개 모두 인식됨
✅ Database 저장 성공
✅ 통계 화면 정상 표시
✅ 재활용률 계산 정확

로그:
D/MultiDetectionRecorder: ✅ 저장 완료!
D/MultiDetectionRecorder:    세션 ID: session_1734323456_1234
D/MultiDetectionRecorder:    탐지 객체: 3개
```

---

**이제 실제 핸드폰으로 완벽하게 테스트할 수 있습니다!** 📱🎉✨
