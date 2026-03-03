package com.example.a8zad

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.delay

class WatermarkWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val fileName = inputData.getString("file_name") ?: "compressed_photo.jpg"

        for (progress in 0..100 step 10) {
            setProgress(workDataOf("progress" to progress, "step" to "watermark"))
            delay(200)
        }

        val watermarkedName = "watermarked_$fileName"
        return Result.success(workDataOf("file_name" to watermarkedName))
    }
}