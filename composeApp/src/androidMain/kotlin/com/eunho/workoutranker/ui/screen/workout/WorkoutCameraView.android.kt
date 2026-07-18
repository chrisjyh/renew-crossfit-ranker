package com.eunho.workoutranker.ui.screen.workout

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.eunho.workoutranker.domain.model.ExerciseType
import com.eunho.workoutranker.pose.MediaPipePoseAnalyzer
import com.eunho.workoutranker.pose.PoseFrameFeedback
import com.eunho.workoutranker.pose.repDetectorFor
import com.eunho.workoutranker.resources.Res
import com.eunho.workoutranker.resources.btn_start_workout
import com.eunho.workoutranker.resources.btn_switch_camera
import com.eunho.workoutranker.resources.camera_permission_required
import com.eunho.workoutranker.resources.toast_camera_fail
import java.util.concurrent.Executors
import org.jetbrains.compose.resources.stringResource

/**
 * CameraX 프리뷰 + MediaPipe 포즈 인식으로 프레임 결과 전달
 * */
@Composable
actual fun WorkoutCameraView(
    exerciseType: ExerciseType,
    onPoseFrame: (PoseFrameFeedback) -> Unit,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraFailMessage = stringResource(Res.string.toast_camera_fail)
    val currentOnPoseFrame by rememberUpdatedState(onPoseFrame)

    // 카메라 권한
    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted = it }

    LaunchedEffect(Unit) {
        if (!granted) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var isBackCamera by rememberSaveable { mutableStateOf(true) }

    val previewView = remember { PreviewView(context) }
    // 카메라 executor 세팅 안하면 메인 스레드 사용
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    // 종목별 감지기를 물린 MediaPipe 분석기
    val poseAnalyzer = remember(exerciseType) {
        MediaPipePoseAnalyzer(
            context = context,
            repDetector = repDetectorFor(exerciseType),
        ) { result -> currentOnPoseFrame(result) }
    }
    val cameraProviderState = remember { mutableStateOf<ProcessCameraProvider?>(null) }

    DisposableEffect(poseAnalyzer) {
        onDispose {
            poseAnalyzer.close()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            cameraProviderState.value?.unbindAll()
            cameraExecutor.shutdown()
        }
    }

    // 권한 및 전후면 상태에 따라 카메라 바인딩
    LaunchedEffect(granted, isBackCamera, poseAnalyzer) {
        if (!granted) return@LaunchedEffect

        // 전면 카메라는 프리뷰가 미러링되므로 오버레이도 반전 필요
        poseAnalyzer.isMirrored = !isBackCamera

        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            cameraProviderState.value = cameraProvider

            // 프리뷰 세팅
            val preview = Preview
                .Builder()
                .build()
                .also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

            // 이미지 분석
            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                .build()
                .also {
                    it.setAnalyzer(cameraExecutor, poseAnalyzer)
                }

            // 카메라 앞뒤 전환
            val cameraSelector = if (isBackCamera) {
                CameraSelector.DEFAULT_BACK_CAMERA
            } else {
                CameraSelector.DEFAULT_FRONT_CAMERA
            }
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, imageAnalysis)
            } catch (exc: Exception) {
                Toast.makeText(context, cameraFailMessage, Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(context))
    }

    if (!granted) {
        // 권한 없을 때 안내
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = stringResource(Res.string.camera_permission_required))
            Button(
                onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Text(text = stringResource(Res.string.btn_start_workout))
            }
        }
        return
    }

    Column(modifier = modifier) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
        Button(
            onClick = { isBackCamera = !isBackCamera },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(Res.string.btn_switch_camera))
        }
    }
}
