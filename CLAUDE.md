# WorkOutRanker

모션 인식(카메라 포즈 감지) 기반 운동 트래커. Kotlin Multiplatform + Compose Multiplatform (Android + iOS).
종목: 스쿼트 / 푸시업 / 풀업 / 런지 (REPS 모드) + 플랭크 (HOLD 모드 — 유지 초 측정, `reps` 컬럼에 초 저장). 로컬 전용(SQLDelight) — Firebase 없음.
포즈 인식: **MediaPipe PoseLandmarker** (tasks-vision, LIVE_STREAM; 모델 에셋 `androidMain/assets/pose_landmarker_full.task` — 성능 이슈 시 lite 모델로 파일+`MediaPipePoseAnalyzer.MODEL_ASSET`만 교체).

## 모듈 구조

```
composeApp/                  # 단일 KMP 모듈 (android application 포함)
├── src/commonMain/
│   ├── kotlin/com/eunho/workoutranker/
│   │   ├── domain/          # model(ExerciseType, WorkoutSession, ExerciseSummary...) / repository / usecase
│   │   ├── data/            # local(SQLDelight WorkoutLocalDataSource) / repository 구현
│   │   ├── pose/            # 순수 Kotlin rep 감지 엔진 (PoseFrame, CyclicRepDetector, 종목별 Detector)
│   │   ├── presentation/    # MVI (mvi/BaseViewModel + dashboard/workout/mypage Contract/ViewModel)
│   │   ├── ui/              # Compose 화면/컴포넌트/테마/네비게이션 (App.kt가 루트)
│   │   ├── di/              # Koin 모듈 (initKoin, platformModule은 expect/actual)
│   │   └── common/          # DateTime, Numbers 등 유틸
│   ├── composeResources/    # 공용 리소스 → Res 클래스 (com.eunho.workoutranker.resources)
│   └── sqldelight/com/eunho/workoutranker/db/Workout.sq   # workout_session 스키마+쿼리
├── src/androidMain/         # MainActivity, Application, pose/RepCountingAnalyzer(ML Kit 어댑터),
│                            # ui/screen/workout/WorkoutCameraView.android.kt (CameraX)
├── src/iosMain/             # MainViewController, NativeSqliteDriver, 카메라 미지원 스텁(actual)
└── src/commonTest/          # detector/reducer/유틸 테스트 (21개)
iosApp/                      # Xcode 프로젝트 (SwiftUI 진입점, 외부 의존성 없음)
gradle/libs.versions.toml    # 전 의존성/플러그인 버전 일원 관리
```

## 아키텍처 규칙

- **클린 아키텍처**: UI → presentation(MVI) → domain → data. domain은 어떤 레이어에도 의존하지 않음.
- **MVI**: `presentation/mvi/Mvi.kt`의 `BaseViewModel<State, Intent, Effect>` 상속. 상태 변경은 `reduce {}`, 일회성 이벤트는 `postEffect()`.
- **DI**: Koin. 화면에서 `koinViewModel()`. 플랫폼 의존물(SqlDriver, dispatcher, CameraCapability)은 `di/PlatformModule` expect/actual.
- **포즈 엔진**: rep 감지 상태머신은 commonMain `pose/` (순수 Kotlin, **정규화 좌표 0..1**, clock 주입으로 테스트 가능). androidMain은 MediaPipe 랜드마크→`PoseFrame` 어댑터(`MediaPipePoseAnalyzer`, visibility>0.5 필터)만.
  - **양측 관절 지원**: detector는 `bilateralAngle`/`bilateralY`로 좌/우 중 보이는 쪽(들)을 사용 — 한쪽이 가려져도 동작.
  - **종목 추가 방법**: `ExerciseType` entry(+`MeasurementMode`) + `pose/Detectors.kt`의 detector·`repDetectorFor` + `ui/component/ExerciseUi.kt` labelRes/가이드 문구 + strings.xml. (iOS는 `CameraCapability(false)`라 자동으로 미지원 처리)
  - detector 베이스: 팔 각도 사이클 계열은 `AngleCycleDetector`(각도 provider + down/up 임계값), 하체 계열은 `HipDropCycleDetector`(무릎각 EMA + hip 기준선 깊이 판정) 상속 — 신규 종목은 대부분 이 둘 중 하나 + 상수만으로 구현 가능. 각도 스무딩은 `EmaSmoother` 재사용.
  - **세션 단계**: POSITIONING(필요 관절 연속 25프레임 인식 시까지 대기, 타이머/카운트 정지) → ACTIVE. HOLD 모드는 1초 틱마다 유지 중일 때 `holdSeconds` 누적. 부분 rep(진행도 0.5~0.99 후 복귀)은 "조금만 더 깊이!" 힌트.
  - 카운팅은 down→up 사이클당 1 rep (`CyclicRepDetector`: minHold 300ms, cooldown 500ms). 스쿼트는 무릎각 EMA 스무딩(α=0.4) + 서 있는 hip 기준선(느린 EMA) 대비 8% 하강 조건 — 임계값은 detector별 상수, 실기기 튜닝 가능.
  - `onFrame`은 매 프레임 `RepFrameResult(repCompleted, progress 0..1, isDown)` 반환 — 카메라 화면의 대형 카운트/세로 게이지/가이드 문구가 이 값으로 구동됨. EMA 때문에 테스트는 프레임을 반복 공급(`RepDetectorTest`의 feed 헬퍼) 방식.
  - 카메라 뷰 → UI 전달은 `PoseFrameFeedback(result, frame, imageAspectRatio, isMirrored)` — `PoseSkeletonOverlay`(공용 Canvas, FILL_CENTER 매핑)가 관절 점/뼈대 선을 그림. 순간 유실 깜빡임은 `WorkoutSessionViewModel`의 미인식 관용(연속 12프레임 유실 시에만 미인식 전환)으로 억제.
- **세션 상태는 `WorkoutSessionViewModel` 소유** (횟수/타이머/저장). 플랫폼 카메라 뷰는 `onRepDetected` 콜백만 올림. 0회 세션은 저장 스킵.
- **리소스**: `Res.string.*`/`Res.drawable.*`만 사용. 벡터 XML에 `@android:color/*` 참조 금지(리터럴 hex만) — CMP 파서가 런타임 크래시함.
- **날짜**: kotlinx-datetime (`common/DateTime.kt`). `java.time` 금지.
- **테스트 주의**: `WorkoutSessionViewModel`처럼 무한 delay 루프(타이머)를 가진 VM은 runTest 본문 끝에서 `viewModelScope.cancel()` 필수 — 안 하면 runTest가 스케줄러 idle 대기로 무한 행.

## 빌드/검증 커맨드

```bash
./gradlew :composeApp:assembleDebug                      # Android 빌드
./gradlew :composeApp:installDebug                       # 에뮬레이터 설치
./gradlew :composeApp:testDebugUnitTest                  # commonTest 실행 (JVM)
./gradlew :composeApp:compileKotlinIosSimulatorArm64     # iOS 컴파일 (Xcode 불필요)
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64  # iOS framework 링크 (Xcode 필요)
# iOS 앱: iosApp/iosApp.xcodeproj를 Xcode에서 열어 실행
```

## 데이터

- SQLDelight `WorkoutDatabase` (`Workout.sq`), DB 파일 `workout.db`. 테이블 `workout_session`(종목/횟수/시간/일시) + `exercise_goal`(종목별 목표 — REPS 횟수/HOLD 초). 시드 없음 — 대시보드가 빈 상태 표시.
- **스키마 변경 시 `sqldelight/.../db/migrations/N.sqm` 마이그레이션 파일 필수** (현재 1.sqm = v1→v2 exercise_goal 추가). 버전은 .sqm 개수로 자동 산정.
- 종목별 요약은 SQL GROUP BY(`selectSummaries`), 미운동 종목은 `GetExerciseSummariesUseCase`가 빈 값으로 패딩.
- 목표: 운동 탭 카드 클릭 → 다이얼로그로 설정/삭제. 세션 시작 시 `WorkoutSessionViewModel`이 로드해 카메라 배지 "측정값/목표" 표시, 최초 도달 시 `GoalAchieved` effect → `GoalCelebration`(컨페티+배지, 공용 Canvas) 2.5초 재생.

## 미해결/주의 사항

- **푸시업/풀업 감지 임계값은 실기기 미검증 휴리스틱** — 에뮬레이터 카메라로는 포즈 카운팅 테스트 불가. 실기기에서 각 detector 상수 튜닝 필요.
- **iOS 최종 검증 미완**: Xcode 미설치 → framework 링크/시뮬레이터 실행 검증 불가(Kotlin iOS 컴파일은 통과). `project.pbxproj`는 수작업 생성이라 Xcode 첫 오픈 시 확인 필요. Firebase 제거로 `-ObjC`/SPM 등 링킹 리스크는 소멸.
- app_name은 "CrossfitRanker" 유지 중 (WOD 제거 후 이름 변경 여부는 사용자 결정 대기).
