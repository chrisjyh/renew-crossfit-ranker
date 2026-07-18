package com.eunho.workoutranker.pose

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.SystemClock
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.core.content.ContextCompat
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult

/**
 * MediaPipe PoseLandmarker(LIVE_STREAM)를 공용 RepDetector에 연결하는 분석기
 * 매 프레임 결과(진행도/단계/rep 완성)를 메인 스레드에서 onFrameResult로 전달
 */
class MediaPipePoseAnalyzer(
    context: Context,
    private val repDetector: RepDetector,
    private val onFrameResult: (PoseFrameFeedback) -> Unit,
) : ImageAnalysis.Analyzer, AutoCloseable {

    /** 전면 카메라 사용 시 true — 오버레이 미러링 정보로 전달 */
    @Volatile
    var isMirrored: Boolean = false

    /** 분석 이미지(회전 보정 후) 가로/세로 비 — 프레임마다 동일 해상도라 마지막 값 사용 */
    @Volatile
    private var imageAspectRatio: Float = 3f / 4f

    private val mainExecutor = ContextCompat.getMainExecutor(context)

    private val landmarker: PoseLandmarker = PoseLandmarker.createFromOptions(
        context,
        PoseLandmarker.PoseLandmarkerOptions.builder()
            .setBaseOptions(
                BaseOptions.builder()
                    .setModelAssetPath(MODEL_ASSET)
                    .build()
            )
            .setRunningMode(RunningMode.LIVE_STREAM)
            .setMinPoseDetectionConfidence(MIN_CONFIDENCE)
            .setMinPosePresenceConfidence(MIN_CONFIDENCE)
            .setMinTrackingConfidence(MIN_CONFIDENCE)
            .setResultListener { result, _ -> onLandmarkerResult(result) }
            .setErrorListener { /* 프레임 단위 오류는 무시 — 다음 프레임에서 회복 */ }
            .build()
    )

    override fun analyze(imageProxy: ImageProxy) {
        val bitmap = imageProxy.toRotatedBitmap()
        // LIVE_STREAM은 비동기 — 프레임은 즉시 반납
        imageProxy.close()
        imageAspectRatio = bitmap.width.toFloat() / bitmap.height
        landmarker.detectAsync(BitmapImageBuilder(bitmap).build(), SystemClock.uptimeMillis())
    }

    private fun onLandmarkerResult(result: PoseLandmarkerResult) {
        val landmarks = result.landmarks().firstOrNull()
        val frame = PoseFrame(
            buildMap {
                if (landmarks != null) {
                    landmarkMapping.forEach { (index, bodyPoint) ->
                        val landmark = landmarks.getOrNull(index) ?: return@forEach
                        val visibility = landmark.visibility().orElse(0f)
                        if (visibility > VISIBILITY_THRESHOLD) {
                            put(bodyPoint, PosePoint(landmark.x(), landmark.y()))
                        }
                    }
                }
            }
        )
        val feedback = PoseFrameFeedback(
            result = repDetector.onFrame(frame),
            frame = frame,
            imageAspectRatio = imageAspectRatio,
            isMirrored = isMirrored,
        )
        mainExecutor.execute { onFrameResult(feedback) }
    }

    override fun close() {
        landmarker.close()
    }

    private companion object {
        const val MODEL_ASSET = "pose_landmarker_full.task"
        const val MIN_CONFIDENCE = 0.5f
        // MediaPipe visibility 기준 — 미달 관절은 프레임에서 제외
        const val VISIBILITY_THRESHOLD = 0.5f

        // MediaPipe 33개 포즈 랜드마크 인덱스 -> BodyPoint
        val landmarkMapping = mapOf(
            0 to BodyPoint.NOSE,
            11 to BodyPoint.LEFT_SHOULDER,
            12 to BodyPoint.RIGHT_SHOULDER,
            13 to BodyPoint.LEFT_ELBOW,
            14 to BodyPoint.RIGHT_ELBOW,
            15 to BodyPoint.LEFT_WRIST,
            16 to BodyPoint.RIGHT_WRIST,
            23 to BodyPoint.LEFT_HIP,
            24 to BodyPoint.RIGHT_HIP,
            25 to BodyPoint.LEFT_KNEE,
            26 to BodyPoint.RIGHT_KNEE,
            27 to BodyPoint.LEFT_ANKLE,
            28 to BodyPoint.RIGHT_ANKLE,
        )
    }
}

/**
 * ImageProxy -> 회전 보정된 Bitmap (MediaPipe는 정방향 이미지를 기대)
 * */
private fun ImageProxy.toRotatedBitmap(): Bitmap {
    val bitmap = toBitmap()
    val rotation = imageInfo.rotationDegrees
    if (rotation == 0) return bitmap
    val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}
