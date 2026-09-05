package com.rozgaadi.fakes

import com.rozgaadi.model.impl.AppNotification
import com.rozgaadi.model.impl.Job
import com.rozgaadi.model.impl.JobApplication
import com.rozgaadi.model.impl.User
import com.rozgaadi.repository.api.AuthRepository
import com.rozgaadi.repository.api.JobRepository
import java.io.File

class FakeAuthRepository : AuthRepository {
    override val currentUserName: String = "Fake User"
    override val currentUserEmail: String = "fake@example.com"
    override val currentUserId: String = "fake_uid"
    override val isEmailVerified: Boolean = true

    override fun signup(username: String, email: String, password: String, mobile: String, onResult: (Boolean, String?) -> Unit) {
        onResult(true, null)
    }

    override fun login(username: String, password: String, onResult: (Boolean, String?) -> Unit) {
        onResult(true, null)
    }

    override fun resetPassword(username: String, onResult: (Boolean, String?) -> Unit) {
        onResult(true, "Reset link sent")
    }

    override fun logout() {}
    override fun uploadAudio(file: File, onComplete: (Boolean) -> Unit) { onComplete(true) }
    override fun downloadAudio(localFile: File, onComplete: (Boolean) -> Unit) { onComplete(true) }
    override fun sendVerificationEmail() {}
    override fun getUserProfile(userId: String, onResult: (User?) -> Unit) {
        onResult(User(id = userId, username = "Fake", email = "fake@example.com"))
    }
    override fun updateUserProfile(user: User, onComplete: (Boolean) -> Unit) {
        onComplete(true)
    }

    override fun updateFcmToken(token: String) {}
}

class FakeJobRepository : JobRepository {
    override fun postJob(job: Job, onComplete: (Boolean) -> Unit) { onComplete(true) }
    override fun getJobsByCity(city: String, onResult: (List<Job>) -> Unit) { onResult(emptyList()) }
    override fun getMyJobs(providerId: String, onResult: (List<Job>) -> Unit) { onResult(emptyList()) }
    override fun deleteJob(jobId: String, onComplete: (Boolean) -> Unit) { onComplete(true) }
    override fun applyForJob(application: JobApplication, onComplete: (Boolean) -> Unit) { onComplete(true) }
    override fun getApplicationsForJob(jobId: String, onResult: (List<JobApplication>) -> Unit) { onResult(emptyList()) }
    override fun getApplicationsForProvider(providerId: String, onResult: (List<JobApplication>) -> Unit) { onResult(emptyList()) }
    override fun getMyApplications(workerId: String, onResult: (List<JobApplication>) -> Unit) { onResult(emptyList()) }
    override fun updateApplicationStatus(jobId: String, applicationId: String, status: String, rejectionReason: String?, onComplete: (Boolean) -> Unit) { onComplete(true) }
    override fun getProviderProfile(providerId: String, onResult: (User?) -> Unit) { onResult(User(id = providerId, username = "Fake")) }
    override fun updateUserSeenStats(userId: String, nearbyCount: Int, approvalsCount: Int, interestsCount: Int) {}
    override fun sendNotification(receiverId: String, notification: AppNotification) {}
    override fun uploadJobImage(uri: android.net.Uri, onComplete: (String?) -> Unit) { onComplete("https://fake-url.com/image.jpg") }
}
