package com.example.myapplication.repository

import android.util.Log
import com.example.myapplication.model.Job
import com.google.firebase.database.FirebaseDatabase

interface JobRepository {
    fun postJob(job: Job, onComplete: (Boolean) -> Unit)
    fun getJobsByCity(city: String, onResult: (List<Job>) -> Unit)
    fun getMyJobs(providerId: String, onResult: (List<Job>) -> Unit)
    fun deleteJob(jobId: String, onComplete: (Boolean) -> Unit)
}

class FirebaseJobRepository : JobRepository {
    private val db = FirebaseDatabase.getInstance()

    override fun postJob(job: Job, onComplete: (Boolean) -> Unit) {
        val jobsRef = db.reference.child("jobs")
        val jobId = jobsRef.push().key ?: return
        
        // Update the job object with the generated ID and lowercase city
        job.id = jobId
        job.city = job.city.lowercase()
        
        Log.d("JobRepository", "Posting job to path /jobs/$jobId: $job")
        jobsRef.child(jobId).setValue(job).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.d("JobRepository", "Post job successful")
            } else {
                Log.e("JobRepository", "Post job failed: ${task.exception?.message}")
            }
            onComplete(task.isSuccessful)
        }
    }

    override fun getJobsByCity(city: String, onResult: (List<Job>) -> Unit) {
        val searchCity = city.lowercase()
        Log.d("JobRepository", "Searching for jobs in city: $searchCity")
        db.reference.child("jobs")
            .orderByChild("city")
            .equalTo(searchCity)
            .get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val jobs = mutableListOf<Job>()
                    task.result.children.forEach { snapshot ->
                        snapshot.getValue(Job::class.java)?.let { jobs.add(it) }
                    }
                    Log.d("JobRepository", "Found ${jobs.size} jobs in $searchCity")
                    onResult(jobs)
                } else {
                    Log.e("JobRepository", "Search failed: ${task.exception?.message}")
                    onResult(emptyList())
                }
            }
    }

    override fun getMyJobs(providerId: String, onResult: (List<Job>) -> Unit) {
        if (providerId.isBlank()) {
            onResult(emptyList())
            return
        }
        Log.d("JobRepository", "Fetching my jobs for provider: $providerId")
        db.reference.child("jobs")
            .orderByChild("providerId")
            .equalTo(providerId)
            .get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val jobs = mutableListOf<Job>()
                    task.result.children.forEach { snapshot ->
                        snapshot.getValue(Job::class.java)?.let { jobs.add(it) }
                    }
                    Log.d("JobRepository", "Found ${jobs.size} jobs for provider $providerId")
                    onResult(jobs)
                } else {
                    Log.e("JobRepository", "Fetch my jobs failed: ${task.exception?.message}")
                    onResult(emptyList())
                }
            }
    }

    override fun deleteJob(jobId: String, onComplete: (Boolean) -> Unit) {
        Log.d("JobRepository", "Deleting job: $jobId")
        db.reference.child("jobs").child(jobId).removeValue().addOnCompleteListener { task ->
            onComplete(task.isSuccessful)
        }
    }
}
