# 🎯 다중 객체 탐지 (Multi-Object Detection) 가이드

## 📖 개요

기존의 **Image Classification** 방식에서 **Object Detection** 방식으로 업그레이드!

### ❌ 이전 방식 (Image Classification)
```
카메라 촬영 → 전체 이미지 분석 → "플라스틱: 85%" (1개만)
```

### ✅ 새로운 방식 (Object Detection)
```
카메라 화면 → 실시간 다중 객체 탐지 →
┌─────────────────────────────┐
│  📦 (박스) ← 종이   88%      │
│     🥤 (컵) ← 플라스틱 92%   │
│  🍺 (병) ← 유리    85%      │
└─────────────────────────────┘
```

---

## 🚀 빠른 시작

### 1. MultiObjectDetector 초기화

```kotlin
val context = LocalContext.current
val detector = remember { MultiObjectDetector(context) }
```

### 2. 이미지 분석

```kotlin
val detections = detector.detectMultipleObjects(bitmap)

detections.forEach { detection ->
    println("${detection.label} at (${detection.box})")
}
```

### 3. 화면에 표시

```kotlin
Box(modifier = Modifier.fillMaxSize()) {
    // 카메라 프리뷰
    CameraPreview()
    
    // 바운딩 박스 오버레이
    DetectionOverlay(
        detections = detections,
        modifier = Modifier.fillMaxSize()
    )
}
```

---

## 📱 전체 화면 구현 예시

```kotlin
@Composable
fun MyDetectionScreen() {
    val viewModel: MultiObjectDetectionViewModel = viewModel()
    val detections by viewModel.detections.collectAsState()
    
    Box(modifier = Modifier.fillMaxSize()) {
        // 1. 카메라 프리뷰
        CameraPreview(
            onImageCaptured = { bitmap ->
                viewModel.detectObjects(bitmap)
            }
        )
        
        // 2. 바운딩 박스 오버레이
        DetectionOverlay(detections = detections)
        
        // 3. 결과 요약
        if (detections.isNotEmpty()) {
            DetectionSummaryCard(
                detections = detections,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
```

---

## 🎨 커스터마이징

### 바운딩 박스 색상 변경

```kotlin
// DetectionOverlay.kt 파일에서 수정
private fun getCategoryColor(label: String): Color {
    return when (label) {
        "plastic" -> Color(0xFF00FF00)  // 초록색으로 변경
        "paper" -> Color(0xFFFF0000)    // 빨간색으로 변경
        // ...
    }
}
```

### 신뢰도 임계값 조정

```kotlin
// MultiObjectDetector.kt 파일에서 수정
private val confidenceThreshold = 0.7f  // 0.5 → 0.7로 변경
// 신뢰도 70% 이상만 표시
```

### 최대 탐지 개수 조정

```kotlin
// MultiObjectDetector.kt 파일에서 수정
private val maxDetections = 20  // 10 → 20으로 변경
```

---

## 🔧 YOLO 모델 추가 방법

### 1. YOLO 모델 파일 준비

```bash
# YOLOv8 TFLite 모델 다운로드
# 파일명: yolov8_trashnet.tflite
```

### 2. assets 폴더에 추가

```
app/src/main/assets/
└── yolov8_trashnet.tflite
```

### 3. 자동 로드

```kotlin
// MultiObjectDetector가 자동으로 로드
// 모델 없으면 시뮬레이션 모드로 작동
```

---

## 📊 Detection 객체 구조

```kotlin
data class Detection(
    val label: String,              // "plastic", "paper", "glass"...
    val category: GeneralCategory,   // 한국어 카테고리
    val box: RectF,                 // 바운딩 박스 좌표
    val confidence: Float           // 0.0 ~ 1.0
)

// box 사용 예시
val width = detection.box.width()
val height = detection.box.height()
val centerX = detection.box.centerX()
val centerY = detection.box.centerY()
```

---

## 🎯 실전 활용 예시

### 1. 쓰레기 개수 카운팅

```kotlin
val plasticCount = detections.count { it.label == "plastic" }
val paperCount = detections.count { it.label == "paper" }

println("플라스틱: $plasticCount개")
println("종이: $paperCount개")
```

### 2. 가장 큰 객체 찾기

```kotlin
val largestObject = detections.maxByOrNull { 
    it.box.width() * it.box.height() 
}
println("가장 큰 객체: ${largestObject?.label}")
```

### 3. 특정 영역의 객체만 필터링

```kotlin
// 화면 중앙 1/4 영역의 객체만
val centerDetections = detections.filter { detection ->
    val centerX = detection.box.centerX()
    val centerY = detection.box.centerY()
    centerX > screenWidth * 0.25f && centerX < screenWidth * 0.75f &&
    centerY > screenHeight * 0.25f && centerY < screenHeight * 0.75f
}
```

### 4. 신뢰도 순으로 정렬

```kotlin
val sortedDetections = detections.sortedByDescending { it.confidence }
println("가장 확실한 객체: ${sortedDetections.first().label}")
```

---

## ⚡ 성능 최적화 팁

### 1. 프레임 스킵
```kotlin
// 매 프레임이 아니라 3프레임마다 분석
var frameCount = 0
if (frameCount % 3 == 0) {
    detectObjects(bitmap)
}
frameCount++
```

### 2. 이미지 다운샘플링
```kotlin
// 큰 이미지는 리사이즈
val resized = if (bitmap.width > 1280) {
    Bitmap.createScaledBitmap(bitmap, 1280, 720, true)
} else {
    bitmap
}
```

### 3. 백그라운드 스레드
```kotlin
viewModelScope.launch(Dispatchers.IO) {
    val results = detector.detectMultipleObjects(bitmap)
    withContext(Dispatchers.Main) {
        _detections.value = results
    }
}
```

---

## 🐛 문제 해결

### "모델 로드 실패" 에러
```
✅ 해결: 시뮬레이션 모드로 자동 전환됩니다
→ 실제 YOLO 모델 파일을 assets에 추가하세요
```

### 바운딩 박스가 안 보임
```
✅ 확인사항:
1. detections 리스트가 비어있지 않은가?
2. confidence 임계값이 너무 높지 않은가?
3. Canvas 크기가 올바른가?
```

### 앱이 느려짐
```
✅ 해결:
1. 프레임 스킵 적용
2. 이미지 해상도 낮추기
3. maxDetections 값 줄이기
```

---

## 📚 참고 자료

### TrashNet 데이터셋
- 6개 클래스: cardboard, glass, metal, paper, plastic, trash
- 출처: https://github.com/garythung/trashnet

### YOLOv8
- 공식 문서: https://docs.ultralytics.com/
- TFLite 변환: https://docs.ultralytics.com/integrations/tflite/

### TensorFlow Lite
- Android 가이드: https://www.tensorflow.org/lite/android

---

## 🎉 완성 예시 화면

```
┌─────────────────────────────────────┐
│  📷 카메라 프리뷰                    │
│                                     │
│  ┌──────────┐  ← 플라스틱 92%       │
│  │          │                       │
│  └──────────┘                       │
│                                     │
│         ┌──────────┐  ← 종이 88%    │
│         │          │                │
│         └──────────┘                │
│                                     │
│  ┌──────────┐  ← 유리 85%           │
│  │          │                       │
│  └──────────┘                       │
│                                     │
│  ┌───────────────────────────────┐ │
│  │ 탐지된 객체: 3개              │ │
│  │                               │ │
│  │ 1. 플라스틱  92%              │ │
│  │ 2. 종이      88%              │ │
│  │ 3. 유리      85%              │ │
│  └───────────────────────────────┘ │
│                                     │
│  [     실시간 분석 시작     ]       │
└─────────────────────────────────────┘
```

---

## ✅ 체크리스트

구현 완료 시 확인:

- [ ] MultiObjectDetector 클래스 추가
- [ ] DetectionOverlay Composable 추가
- [ ] ViewModel 연동
- [ ] 카메라 프리뷰 통합
- [ ] 바운딩 박스 표시 확인
- [ ] 신뢰도 표시 확인
- [ ] 성능 테스트 (FPS)
- [ ] 다양한 쓰레기로 테스트
- [ ] YOLO 모델 추가 (선택)

---

**🎯 이제 여러 쓰레기를 한번에 인식할 수 있습니다!**
