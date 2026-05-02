package com.example.myapplication.repository.api

import com.example.myapplication.model.impl.Job

interface JobRepository {
    fun postJob(job: Job, onComplete: (Boolean) -> Unit)
    fun getJobsByCity(city: String, onResult: (List<Job>) -> Unit)
    fun getMyJobs(providerId: String, onResult: (List<Job>) -> Unit)
    fun deleteJob(jobId: String, onComplete: (Boolean) -> Unit)
}
