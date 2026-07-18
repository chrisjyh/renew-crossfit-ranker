package com.eunho.workoutranker.pose

fun frame(vararg points: Pair<BodyPoint, PosePoint>) = PoseFrame(points.toMap())

// ---- 스쿼트 (정규화 좌표 0..1, 왼쪽 측면 기준) ----

// 서있는 자세: 엉덩이-무릎-발목 일직선(무릎각 180도), hip y=0.50
val squatUpFrame = frame(
    BodyPoint.LEFT_HIP to PosePoint(0.5f, 0.50f),
    BodyPoint.LEFT_KNEE to PosePoint(0.5f, 0.70f),
    BodyPoint.LEFT_ANKLE to PosePoint(0.5f, 0.90f),
)

// 딥 스쿼트: 무릎각 ~97도, hip이 기준(0.50) 대비 0.18 하강
val squatDownFrame = frame(
    BodyPoint.LEFT_HIP to PosePoint(0.66f, 0.68f),
    BodyPoint.LEFT_KNEE to PosePoint(0.5f, 0.70f),
    BodyPoint.LEFT_ANKLE to PosePoint(0.5f, 0.90f),
)

// 오른쪽 관절만 보이는 동일 자세 (왼쪽 측면이 가려진 경우)
val squatUpFrameRightSide = frame(
    BodyPoint.RIGHT_HIP to PosePoint(0.5f, 0.50f),
    BodyPoint.RIGHT_KNEE to PosePoint(0.5f, 0.70f),
    BodyPoint.RIGHT_ANKLE to PosePoint(0.5f, 0.90f),
)

val squatDownFrameRightSide = frame(
    BodyPoint.RIGHT_HIP to PosePoint(0.66f, 0.68f),
    BodyPoint.RIGHT_KNEE to PosePoint(0.5f, 0.70f),
    BodyPoint.RIGHT_ANKLE to PosePoint(0.5f, 0.90f),
)

// 얕은 스쿼트: 무릎각 ~135도 (down 임계 110도 미달)
val squatShallowFrame = frame(
    BodyPoint.LEFT_HIP to PosePoint(0.60f, 0.60f),
    BodyPoint.LEFT_KNEE to PosePoint(0.5f, 0.70f),
    BodyPoint.LEFT_ANKLE to PosePoint(0.5f, 0.90f),
)

// 무릎각은 작지만(≈18도) hip이 기준 대비 거의 하강하지 않은 비정상 자세 — 깊이 가드 검증용
val squatNoDropFrame = frame(
    BodyPoint.LEFT_HIP to PosePoint(0.5f, 0.52f),
    BodyPoint.LEFT_KNEE to PosePoint(0.5f, 0.70f),
    BodyPoint.LEFT_ANKLE to PosePoint(0.55f, 0.55f),
)

// ---- 런지 (정규화 좌표) ----

// 서있는 자세: 양다리 곧게 폄
val lungeUpFrame = frame(
    BodyPoint.LEFT_HIP to PosePoint(0.5f, 0.50f),
    BodyPoint.LEFT_KNEE to PosePoint(0.5f, 0.70f),
    BodyPoint.LEFT_ANKLE to PosePoint(0.5f, 0.90f),
    BodyPoint.RIGHT_HIP to PosePoint(0.5f, 0.50f),
    BodyPoint.RIGHT_KNEE to PosePoint(0.5f, 0.70f),
    BodyPoint.RIGHT_ANKLE to PosePoint(0.5f, 0.90f),
)

// 런지 하강: 앞다리(왼쪽) 무릎각 ~97도, 뒷다리(오른쪽)는 덜 굽음(~135도), hip 0.18 하강
val lungeDownFrame = frame(
    BodyPoint.LEFT_HIP to PosePoint(0.66f, 0.68f),
    BodyPoint.LEFT_KNEE to PosePoint(0.5f, 0.70f),
    BodyPoint.LEFT_ANKLE to PosePoint(0.5f, 0.90f),
    BodyPoint.RIGHT_HIP to PosePoint(0.66f, 0.68f),
    BodyPoint.RIGHT_KNEE to PosePoint(0.76f, 0.78f),
    BodyPoint.RIGHT_ANKLE to PosePoint(0.76f, 0.98f),
)

// ---- 플랭크 (정규화 좌표, 수평 자세) ----

// 몸 일직선 유지 (어깨-엉덩이-무릎-발목 수평 일렬)
val plankHoldFrame = frame(
    BodyPoint.LEFT_SHOULDER to PosePoint(0.2f, 0.6f),
    BodyPoint.LEFT_HIP to PosePoint(0.45f, 0.6f),
    BodyPoint.LEFT_KNEE to PosePoint(0.62f, 0.6f),
    BodyPoint.LEFT_ANKLE to PosePoint(0.8f, 0.6f),
)

// 엉덩이 처짐 (hip이 아래로 꺾임 — 몸통각 ~137도)
val plankSagFrame = frame(
    BodyPoint.LEFT_SHOULDER to PosePoint(0.2f, 0.6f),
    BodyPoint.LEFT_HIP to PosePoint(0.45f, 0.72f),
    BodyPoint.LEFT_KNEE to PosePoint(0.62f, 0.6f),
    BodyPoint.LEFT_ANKLE to PosePoint(0.8f, 0.6f),
)

// ---- 푸시업 (정규화 좌표) ----

// 팔 편 자세 (팔꿈치각 180도)
val pushUpUpFrame = frame(
    BodyPoint.LEFT_SHOULDER to PosePoint(0.3f, 0.5f),
    BodyPoint.LEFT_ELBOW to PosePoint(0.5f, 0.5f),
    BodyPoint.LEFT_WRIST to PosePoint(0.7f, 0.5f),
)

// 하강 자세 (팔꿈치각 ~6도)
val pushUpDownFrame = frame(
    BodyPoint.LEFT_SHOULDER to PosePoint(0.3f, 0.5f),
    BodyPoint.LEFT_ELBOW to PosePoint(0.5f, 0.5f),
    BodyPoint.LEFT_WRIST to PosePoint(0.32f, 0.52f),
)

// ---- 풀업 (정규화 좌표) ----

// 데드행 (팔꿈치각 180도, 코가 손목보다 아래)
val pullUpHangFrame = frame(
    BodyPoint.NOSE to PosePoint(0.5f, 0.50f),
    BodyPoint.LEFT_SHOULDER to PosePoint(0.5f, 0.55f),
    BodyPoint.LEFT_ELBOW to PosePoint(0.5f, 0.45f),
    BodyPoint.LEFT_WRIST to PosePoint(0.5f, 0.35f),
)

// 상단 (팔꿈치각 ~14도, 코가 손목보다 위)
val pullUpTopFrame = frame(
    BodyPoint.NOSE to PosePoint(0.5f, 0.40f),
    BodyPoint.LEFT_SHOULDER to PosePoint(0.5f, 0.45f),
    BodyPoint.LEFT_ELBOW to PosePoint(0.55f, 0.50f),
    BodyPoint.LEFT_WRIST to PosePoint(0.5f, 0.47f),
)
