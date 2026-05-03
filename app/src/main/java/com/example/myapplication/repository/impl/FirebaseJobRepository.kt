package com.example.myapplication.repository.impl

import android.util.Log
import com.example.myapplication.model.impl.Job
import com.example.myapplication.model.impl.JobApplication
import com.example.myapplication.repository.api.JobRepository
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
                    kotlin.concurrent.thread {
                        val jobs = mutableListOf<Job>()
                        snapshot.children.forEach { child ->
                            child.getValue(Job::class.java)?.let { job ->
                                if (job.status == "Open") {
                                    jobs.add(job)
                                }
                            }
                        }
                        Log.d("FirebaseJobRepository", "Found ${jobs.size} open jobs in $searchCity")
                        (android.os.Handler(android.os.Looper.getMainLooper())).post {
                            onResult(jobs)
                        }
                    }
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
                    kotlin.concurrent.thread {
                        val jobs = mutableListOf<Job>()
                        snapshot.children.forEach { child ->
                            child.getValue(Job::class.java)?.let { jobs.add(it) }
                        }
                        Log.d("FirebaseJobRepository", "Found ${jobs.size} jobs for provider $providerId")
                        (android.os.Handler(android.os.Looper.getMainLooper())).post {
                            onResult(jobs)
                        }
                    }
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

        // Check if job is still open
        jobsRef.child(application.jobId).get().addOnSuccessListener { snapshot ->
            val job = snapshot.getValue(Job::class.java)
            if (job == null || job.status != "Open") {
                Log.e("FirebaseJobRepository", "Cannot apply: Job is no longer available")
                onComplete(false)
            } else {
                val applicationId = applicationsRef.push().key ?: return@addOnSuccessListener
                application.id = applicationId
                applicationsRef.child(applicationId).setValue(application).addOnCompleteListener { task ->
                    if (task.isSuccessful) Log.d("FirebaseJobRepository", "Application sent: $applicationId")
                    else Log.e("FirebaseJobRepository", "Application failed: ${task.exception?.message}")
                    onComplete(task.isSuccessful)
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
                    kotlin.concurrent.thread {
                        val apps = mutableListOf<JobApplication>()
                        snapshot.children.forEach { child ->
                            child.getValue(JobApplication::class.java)?.let { apps.add(it) }
                        }
                        (android.os.Handler(android.os.Looper.getMainLooper())).post {
                            onResult(apps)
                        }
                    }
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
                    kotlin.concurrent.thread {
                        val apps = mutableListOf<JobApplication>()
                        snapshot.children.forEach { child ->
                            child.getValue(JobApplication::class.java)?.let { apps.add(it) }
                        }
                        (android.os.Handler(android.os.Looper.getMainLooper())).post {
                            onResult(apps)
                        }
                    }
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
                    kotlin.concurrent.thread {
                        val apps = mutableListOf<JobApplication>()
                        snapshot.children.forEach { child ->
                            child.getValue(JobApplication::class.java)?.let { apps.add(it) }
                        }
                        (android.os.Handler(android.os.Looper.getMainLooper())).post {
                            onResult(apps)
                        }
                    }
                }
                override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                    onResult(emptyList())
                }
            })
    }

    override fun updateApplicationStatus(jobId: String, applicationId: String, status: String, onComplete: (Boolean) -> Unit) {
        if (status == "Accepted") {
            // Transactional update: Job becomes Filled and Application becomes Accepted
            val updates = hashMapOf<String, Any?>(
                "/applications/$applicationId/status" to "Accepted",
                "/jobs/$jobId/status" to "Filled"
            )

            // Also need the workerId for the Job object
            applicationsRef.child(applicationId).get().addOnSuccessListener { snapshot ->
                val app = snapshot.getValue(JobApplication::class.java)
                if (app != null) {
                    updates["/jobs/$jobId/assignedWorkerId"] = app.workerId
                    db.reference.updateChildren(updates).addOnCompleteListener { task ->
                        onComplete(task.isSuccessful)
                    }
                } else {
                    onComplete(false)
                }
            }.addOnFailureListener {
                onComplete(false)
            }
        } else {
            applicationsRef.child(applicationId).child("status").setValue(status).addOnCompleteListener { task ->
                onComplete(task.isSuccessful)
            }
        }
    }

    override fun getProviderProfile(providerId: String, onResult: (com.example.myapplication.model.impl.User?) -> Unit) {
        db.reference.child("users").child(providerId).get().addOnSuccessListener { snapshot ->
            onResult(snapshot.getValue(com.example.myapplication.model.impl.User::class.java))
        }.addOnFailureListener {
            onResult(null)
        }
    }
}
