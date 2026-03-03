package com.example.a8zad

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.delay

class UploadWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val fileName = inputData.getString("file_name") ?: "watermarked_photo.jpg"

        for (progress in 0..100 step 10) {
            setProgress(workDataOf("progress" to progress, "step" to "upload"))
            delay(200)
        }

        return Result.success(workDataOf("file_name" to fileName, "uploaded" to true))
    }
}