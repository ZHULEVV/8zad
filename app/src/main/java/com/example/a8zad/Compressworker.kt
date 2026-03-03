package com.example.a8zad

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.delay

class CompressWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val fileName = inputData.getString("file_name") ?: "photo.jpg"

        for (progress in 0..100 step 10) {
            setProgress(workDataOf("progress" to progress, "step" to "compress"))
            delay(200)
        }

        // Simulate occasional failure (comment out to always succeed)
        // if (Random.nextInt(10) == 0) return Result.failure()

        val compressedName = "compressed_$fileName"
        return Result.success(workDataOf("file_name" to compressedName))
    }
}