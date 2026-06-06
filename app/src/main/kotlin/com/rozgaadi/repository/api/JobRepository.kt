package com.rozgaadi.repository.api

import com.rozgaadi.model.impl.Job
import com.rozgaadi.model.impl.JobApplication

interface JobRepository {
    fun postJob(job: Job, onComplete: (Boolean) -> Unit)
    fun getJobsByCity(city: String, onResult: (List<Job>) -> Unit)
    fun getJobsByLocation(latitude: Double, longitude: Double, radiusInKm: Double, onResult: (List<Job>) -> Unit)
    fun getMyJobs(providerId: String, onResult: (List<Job>) -> Unit)
    fun deleteJob(jobId: String, onComplete: (Boolean) -> Unit)
    
    fun applyForJob(application: JobApplication, onComplete: (Boolean) -> Unit)
    fun getApplicationsForJob(jobId: String, onResult: (List<JobApplication>) -> Unit)
    fun getApplicationsForProvider(providerId: String, onResult: (List<JobApplication>) -> Unit)
    fun getMyApplications(workerId: String, onResult: (List<JobApplication>) -> Unit)
    fun updateApplicationStatus(jobId: String, applicationId: String, status: String, rejectionReason: String? = null, onComplete: (Boolean) -> Unit)
    fun getProviderProfile(providerId: String, onResult: (com.rozgaadi.model.impl.User?) -> Unit)
    fun updateUserSeenStats(userId: String, nearbyCount: Int, approvalsCount: Int, interestsCount: Int)
    fun sendNotification(receiverId: String, notification: com.rozgaadi.model.impl.AppNotification)
}
