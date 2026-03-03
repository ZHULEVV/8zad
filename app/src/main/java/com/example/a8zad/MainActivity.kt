package com.example.a8zad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.*
import com.example.a8zad.ui.theme._8zadTheme
import kotlinx.coroutines.flow.map

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            _8zadTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PhotoProcessingScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun PhotoProcessingScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val workManager = WorkManager.getInstance(context)

    val CHAIN_TAG = "photo_chain"

    // Observe all workers with tag
    val workInfos by workManager.getWorkInfosByTagFlow(CHAIN_TAG)
        .collectAsStateWithLifecycle(initialValue = emptyList())

    // Derive UI state from workInfos
    val isRunning = workInfos.any {
        it.state == WorkInfo.State.RUNNING || it.state == WorkInfo.State.ENQUEUED
    }
    val isFailed = workInfos.any { it.state == WorkInfo.State.FAILED }
    val isCancelled = workInfos.any { it.state == WorkInfo.State.CANCELLED }

    val lastFinished = workInfos.lastOrNull { it.state == WorkInfo.State.SUCCEEDED }
    val allSucceeded = workInfos.isNotEmpty() && workInfos.all { it.state == WorkInfo.State.SUCCEEDED }

    // Progress and step from the currently running worker
    val runningInfo = workInfos.firstOrNull { it.state == WorkInfo.State.RUNNING }
    val progress = runningInfo?.progress?.getInt("progress", 0) ?: 0
    val step = runningInfo?.progress?.getString("step") ?: ""

    val statusText = when {
        isFailed -> "Ошибка! Цепочка отменена."
        isCancelled -> "Операция отменена."
        allSucceeded -> {
            val fileName = lastFinished?.outputData?.getString("file_name") ?: "неизвестно"
            "Готово! Фото загружено\nФайл: $fileName"
        }
        step == "compress" -> "Сжимаем фото…"
        step == "watermark" -> "Добавляем водяной знак…"
        step == "upload" -> "Загружаем в облако…"
        isRunning -> "Обработка…"
        else -> "Нажмите кнопку, чтобы начать"
    }

    val isError = isFailed || isCancelled

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Headline status
        Text(
            text = statusText,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = if (isError) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Progress bar — shown only when running
        if (isRunning) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "$progress%", fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Start button
        Button(
            onClick = {
                // Build sequential chain: Compress → Watermark → Upload
                val inputData = workDataOf("file_name" to "my_photo.jpg")

                val compressRequest = OneTimeWorkRequestBuilder<CompressWorker>()
                    .setInputData(inputData)
                    .addTag(CHAIN_TAG)
                    .build()

                val watermarkRequest = OneTimeWorkRequestBuilder<WatermarkWorker>()
                    .addTag(CHAIN_TAG)
                    .build()

                val uploadRequest = OneTimeWorkRequestBuilder<UploadWorker>()
                    .addTag(CHAIN_TAG)
                    .build()

                workManager
                    .beginUniqueWork(
                        CHAIN_TAG,
                        ExistingWorkPolicy.REPLACE,
                        compressRequest
                    )
                    .then(watermarkRequest)
                    .then(uploadRequest)
                    .enqueue()
            },
            enabled = !isRunning,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = "Начать обработку и загрузку",
                fontSize = 16.sp
            )
        }
    }
}