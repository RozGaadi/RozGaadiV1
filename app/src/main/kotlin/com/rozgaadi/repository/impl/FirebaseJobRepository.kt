package com.rozgaadi.repository.impl

import android.util.Log
import com.rozgaadi.model.impl.Job
import com.rozgaadi.model.impl.JobApplication
import com.rozgaadi.repository.api.JobRepository
import com.google.firebase.database.FirebaseDatabase

class FirebaseJobRepository : JobRepository {
    private val db = FirebaseDatabase.getInstance()
    private val jobsRef = db.reference.child("jobs")
    private val applicationsRef = db.reference.child("applications")

    override fun postJob(job: Job, onComplete: (Boolean) -> Unit) {
        val jobId = job.id.ifEmpty { jobsRef.push().key ?: return }
        
        // Update the job object with the ID and lowercase city
        job.id = jobId
        job.city = job.city.lowercase()
        
        Log.d("FirebaseJobRepository", "Posting/Updating job to path /jobs/$jobId")
        jobsRef.child(jobId).setValue(job).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.d("FirebaseJobRepository", "Post job successful")
            } else {
                Log.e("FirebaseJobRepository", "Post job failed: ${task.exception?.message}")
            }
            onComplete(task.isSuccessful)
        }
    }

    override fun getJobsByCity(city: String, onResult: (List<Job>) -> Unit) {
        val searchCity = city.lowercase()
        Log.d("FirebaseJobRepository", "Searching for jobs in city: $searchCity")
        
        jobsRef.orderByChild("city")
            .equalTo(searchCity)
            .addListenerForSingleValueEvent(object : com.google.firebase.database.ValueEventListener {
                override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                    val jobs = mutableListOf<Job>()
                    snapshot.children.forEach { child ->
                        child.getValue(Job::class.java)?.let { job ->
                            if (job.status == "Open") {
                                jobs.add(job)
                            }
                        }
                    }
                    Log.d("FirebaseJobRepository", "Found ${jobs.size} open jobs in $searchCity")
                    onResult(jobs)
                }

                override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                    Log.e("FirebaseJobRepository", "Search failed: ${error.message}")
                    onResult(emptyList())
                }
            })
    }

    override fun getMyJobs(providerId: String, onResult: (List<Job>) -> Unit) {
        if (providerId.isBlank()) {
            onResult(emptyList())
            return
        }
        Log.d("FirebaseJobRepository", "Fetching my jobs for provider: $providerId")
        
        jobsRef.orderByChild("providerId")
            .equalTo(providerId)
            .addListenerForSingleValueEvent(object : com.google.firebase.database.ValueEventListener {
                override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                    val jobs = mutableListOf<Job>()
                    snapshot.children.forEach { child ->
                        child.getValue(Job::class.java)?.let { jobs.add(it) }
                    }
                    Log.d("FirebaseJobRepository", "Found ${jobs.size} jobs for provider $providerId")
                    onResult(jobs)
                }

                override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                    Log.e("FirebaseJobRepository", "Fetch my jobs failed: ${error.message}")
                    onResult(emptyList())
                }
            })
    }

    override fun deleteJob(jobId: String, onComplete: (Boolean) -> Unit) {
        Log.d("FirebaseJobRepository", "Deleting job: $jobId")
        jobsRef.child(jobId).removeValue().addOnCompleteListener { task ->
            onComplete(task.isSuccessful)
        }
    }

    override fun applyForJob(application: JobApplication, onComplete: (Boolean) -> Unit) {
        if (application.workerId.isBlank() || application.jobId.isBlank()) {
            Log.e("FirebaseJobRepository", "Cannot apply: workerId or jobId is blank")
            onComplete(false)
            return
        }

        // Use a deterministic ID for idempotency: jobId + "_" + workerId
        val applicationId = "${application.jobId}_${application.workerId}"
        application.id = applicationId

        // Check if application already exists to avoid resetting status or redundant writes
        applicationsRef.child(applicationId).get().addOnSuccessListener { snapshot ->
            if (snapshot.exists()) {
                Log.d("FirebaseJobRepository", "Application already exists, skipping write: $applicationId")
                onComplete(true)
                return@addOnSuccessListener
            }

            // Check if job is still open
            jobsRef.child(application.jobId).get().addOnSuccessListener { jobSnapshot ->
                val job = jobSnapshot.getValue(Job::class.java)
                if (job == null || job.status != "Open") {
                    Log.e("FirebaseJobRepository", "Cannot apply: Job is no longer available")
                    onComplete(false)
                } else {
                    applicationsRef.child(applicationId).setValue(application).addOnCompleteListener { task ->
                        if (task.isSuccessful) Log.d("FirebaseJobRepository", "Application sent: $applicationId")
                        else Log.e("FirebaseJobRepository", "Application failed: ${task.exception?.message}")
                        onComplete(task.isSuccessful)
                    }
                }
            }
        }.addOnFailureListener {
            onComplete(false)
        }
    }

    override fun getApplicationsForJob(jobId: String, onResult: (List<JobApplication>) -> Unit) {
        applicationsRef.orderByChild("jobId").equalTo(jobId)
            .addListenerForSingleValueEvent(object : com.google.firebase.database.ValueEventListener {
                override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                    val apps = mutableListOf<JobApplication>()
                    snapshot.children.forEach { child ->
                        child.getValue(JobApplication::class.java)?.let { apps.add(it) }
                    }
                    onResult(apps)
                }
                override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                    onResult(emptyList())
                }
            })
    }

    override fun getApplicationsForProvider(providerId: String, onResult: (List<JobApplication>) -> Unit) {
        applicationsRef.orderByChild("providerId").equalTo(providerId)
            .addListenerForSingleValueEvent(object : com.google.firebase.database.ValueEventListener {
                override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                    val apps = mutableListOf<JobApplication>()
                    snapshot.children.forEach { child ->
                        child.getValue(JobApplication::class.java)?.let { apps.add(it) }
                    }
                    onResult(apps)
                }
                override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                    onResult(emptyList())
                }
            })
    }

    override fun getMyApplications(workerId: String, onResult: (List<JobApplication>) -> Unit) {
        applicationsRef.orderByChild("workerId").equalTo(workerId)
            .addListenerForSingleValueEvent(object : com.google.firebase.database.ValueEventListener {
                override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                    val apps = mutableListOf<JobApplication>()
                    snapshot.children.forEach { child ->
                        child.getValue(JobApplication::class.java)?.let { apps.add(it) }
                    }
                    onResult(apps)
                }
                override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                    onResult(emptyList())
                }
            })
    }

    override fun updateApplicationStatus(jobId: String, applicationId: String, status: String, rejectionReason: String?, onComplete: (Boolean) -> Unit) {
        if (status == "Accepted") {
            Log.d("FirebaseJobRepository", "Approving application $applicationId for job $jobId")
            // First fetch the application to get the workerId
            applicationsRef.child(applicationId).get().addOnSuccessListener { snapshot ->
                val app = snapshot.getValue(JobApplication::class.java)
                if (app != null) {
                    val updates = hashMapOf<String, Any?>(
                        "applications/$applicationId/status" to "Accepted",
                        "jobs/$jobId/status" to "Filled",
                        "jobs/$jobId/assignedWorkerId" to app.workerId
                    )
                    db.reference.updateChildren(updates).addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Log.d("FirebaseJobRepository", "Successfully updated job and application status to Filled/Accepted")
                        } else {
                            Log.e("FirebaseJobRepository", "Failed to update statuses: ${task.exception?.message}")
                        }
                        onComplete(task.isSuccessful)
                    }
                } else {
                    Log.e("FirebaseJobRepository", "Application not found: $applicationId")
                    onComplete(false)
                }
            }.addOnFailureListener { e ->
                Log.e("FirebaseJobRepository", "Failed to fetch application: ${e.message}")
                onComplete(false)
            }
        } else {
            val updates = hashMapOf<String, Any?>(
                "status" to status,
                "rejectionReason" to rejectionReason
            )
            applicationsRef.child(applicationId).updateChildren(updates).addOnCompleteListener { task ->
                onComplete(task.isSuccessful)
            }
        }
    }

    override fun getProviderProfile(providerId: String, onResult: (com.rozgaadi.model.impl.User?) -> Unit) {
        db.reference.child("users").child(providerId).get().addOnSuccessListener { snapshot ->
            onResult(snapshot.getValue(com.rozgaadi.model.impl.User::class.java))
        }.addOnFailureListener {
            onResult(null)
        }
    }

    override fun updateUserSeenStats(userId: String, nearbyCount: Int, approvalsCount: Int, interestsCount: Int) {
        if (userId.isBlank()) return
        val updates = mapOf(
            "seenNearbyJobsCount" to nearbyCount,
            "seenApprovalsCount" to approvalsCount,
            "seenHiringInterestsCount" to interestsCount
        )
        db.reference.child("users").child(userId).updateChildren(updates)
    }
}
