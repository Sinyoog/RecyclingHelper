# RecyclingHelper (재활용 도우미)

AI 기반 재활용 분류 도우미 애플리케이션

## 📱 프로젝트 소개

RecyclingHelper는 TensorFlow Lite를 활용한 AI 기반 재활용 쓰레기 분류 애플리케이션입니다.
카메라로 물체를 촬영하면 AI가 자동으로 재활용 카테고리를 분석하고 올바른 분리배출 방법을 안내합니다.

## ✨ 주요 기능

### 1. AI 기반 재활용 분류
- TensorFlow Lite 모델을 사용한 실시간 물체 인식
- 6가지 카테고리 분류: 종이, 플라스틱, 유리, 금속, 일반쓰레기, 음식물

### 2. 카메라 촬영
- CameraX를 활용한 고품질 사진 촬영
- 사진 회전 자동 보정 (EXIF 정보 활용)

### 3. 상세 정보 제공
- 각 재활용 카테고리별 상세 설명
- 올바른 분리배출 방법 안내
- 주의사항 및 팁 제공

### 4. 분류 기록 관리
- Room Database를 활용한 로컬 저장
- 분류 기록 조회 및 통계
- 검색 기능

### 5. 검색 기능
- 재활용 품목 검색
- 검색 기록 저장 및 관리

### 6. 통계 및 분석
- 카테고리별 분류 통계
- 월별/일별 분류 현황
- 시각적 차트 제공

### 7. 설정
- 언어 설정 (한국어/영어)
- 개인정보 처리방침
- 이용약관

## 🏗️ 기술 스택

### Architecture
- **Clean Architecture**: 계층 분리를 통한 유지보수성 향상
- **MVVM Pattern**: ViewModel을 통한 UI와 비즈니스 로직 분리

### Android
- **Language**: Kotlin 1.9.20
- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 34 (Android 14)

### UI
- **Jetpack Compose**: 선언형 UI 프레임워크
- **Material Design 3**: 최신 디자인 시스템
- **Navigation Compose**: 화면 전환 관리

### Database
- **Room**: 로컬 데이터베이스
- **Flow**: 반응형 데이터 스트림

### AI/ML
- **TensorFlow Lite**: 온디바이스 AI 모델 실행
- **Custom Model**: TrashNet 데이터셋 기반 학습

### Camera
- **CameraX**: 최신 카메라 API
- **EXIF**: 사진 메타데이터 처리

### Async
- **Coroutines**: 비동기 처리
- **Flow**: 반응형 프로그래밍

### Build
- **Gradle Version Catalog**: 의존성 중앙 관리
- **KSP**: Kotlin Symbol Processing

## 📦 프로젝트 구조

```
RecyclingHelper/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/recycling/helper/
│   │   │   │   ├── data/                    # Data Layer
│   │   │   │   │   ├── local/
│   │   │   │   │   │   ├── dao/            # Room DAO
│   │   │   │   │   │   ├── entity/         # Room Entity
│   │   │   │   │   │   └── ml/             # TensorFlow Lite Helper
│   │   │   │   │   └── LanguageManager.kt
│   │   │   │   ├── domain/                 # Domain Layer
│   │   │   │   │   └── model/             # Domain Models
│   │   │   │   ├── ml/                     # ML Layer
│   │   │   │   │   ├── ObjectDetector.kt
│   │   │   │   │   └── ObjectDetectorReal.kt
│   │   │   │   ├── presentation/           # Presentation Layer
│   │   │   │   │   ├── analysis/          # 분석 화면
│   │   │   │   │   ├── camera/            # 카메라 화면
│   │   │   │   │   ├── common/            # 공통 컴포넌트
│   │   │   │   │   ├── detail/            # 상세 화면
│   │   │   │   │   ├── guide/             # 가이드 화면
│   │   │   │   │   ├── main/              # 메인 화면
│   │   │   │   │   ├── result/            # 결과 화면
│   │   │   │   │   ├── search/            # 검색 화면
│   │   │   │   │   ├── settings/          # 설정 화면
│   │   │   │   │   ├── statistics/        # 통계 화면
│   │   │   │   │   └── theme/             # 테마
│   │   │   │   ├── navigation/            # Navigation
│   │   │   │   ├── MainActivity.kt
│   │   │   │   └── RecyclingHelperApp.kt
│   │   │   ├── res/                        # Resources
│   │   │   │   ├── drawable/
│   │   │   │   ├── mipmap/
│   │   │   │   ├── values/
│   │   │   │   └── xml/
│   │   │   ├── assets/                     # Assets
│   │   │   │   ├── trashnet_model.tflite  # AI 모델
│   │   │   │   ├── labels.txt             # 라벨 파일
│   │   │   │   ├── privacy_policy.txt
│   │   │   │   └── terms_of_service.txt
│   │   │   └── AndroidManifest.xml
│   │   └── build.gradle.kts
├── gradle/
│   ├── libs.versions.toml                  # Version Catalog
│   └── wrapper/
├── build.gradle.kts                        # Project level build
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

## 🚀 시작하기

### 필수 요구사항
- Android Studio Hedgehog (2023.1.1) 이상
- JDK 17
- Android SDK 34
- Gradle 8.5

### 설치 방법

1. 저장소 클론
```bash
git clone [repository-url]
cd RecyclingHelper
```

2. Android Studio에서 프로젝트 열기
- `File` > `Open` > 프로젝트 폴더 선택

3. Gradle 동기화
- Android Studio가 자동으로 의존성을 다운로드합니다

4. 빌드 및 실행
- 실제 기기 또는 에뮬레이터에서 실행
- `Run` > `Run 'app'`

### 권한 설정
앱 실행 시 다음 권한이 필요합니다:
- 카메라 권한 (CAMERA)
- 저장소 접근 권한 (READ_MEDIA_IMAGES)

## 📊 AI 모델 정보

### 모델 아키텍처
- **Base Model**: MobileNetV2
- **Input Size**: 224 x 224 x 3
- **Output**: 6개 클래스 확률

### 분류 카테고리
1. 종이 (Paper)
2. 플라스틱 (Plastic)
3. 유리 (Glass)
4. 금속 (Metal)
5. 일반쓰레기 (Trash)
6. 음식물 (Food Waste)

### 모델 성능
- Accuracy: ~85%
- Inference Time: ~100ms (CPU)

## 🎨 UI/UX 디자인

### 디자인 시스템
- Material Design 3 적용
- 다크 모드 지원
- 반응형 레이아웃

### 색상 팔레트
- Primary: Green (재활용 테마)
- Secondary: Blue
- Background: White/Dark

## 🔧 주요 컴포넌트

### Data Layer
- `RecyclingDatabase`: Room Database
- `RecyclingRecordDao`: 분류 기록 DAO
- `SearchHistoryDao`: 검색 기록 DAO
- `TensorFlowLiteHelper`: TF Lite 헬퍼

### Domain Layer
- `RecyclingCategory`: 재활용 카테고리 모델
- `RecyclingItem`: 재활용 품목 모델
- `DetectionResult`: 탐지 결과 모델

### Presentation Layer
- `MainScreen`: 메인 화면
- `CameraScreen`: 카메라 화면
- `AnalysisScreen`: 분석 화면
- `ResultScreen`: 결과 화면
- `DetailScreen`: 상세 화면
- `SearchScreen`: 검색 화면
- `StatisticsScreen`: 통계 화면
- `SettingsScreen`: 설정 화면

- ### 동영상
- ![KakaoTalk_20251217_030032316-ezgif com-video-to-gif-converter](https://github.com/user-attachments/assets/0f1e3b2f-2975-46e6-a94c-e86bb89f0328)
