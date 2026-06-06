package com.rozgaadi.repository.impl

import android.util.Log
import com.rozgaadi.model.impl.Job
import com.rozgaadi.model.impl.JobApplication
import com.rozgaadi.repository.api.JobRepository
import com.google.firebase.database.FirebaseDatabase
import com.firebase.geofire.GeoFireUtils
import com.firebase.geofire.GeoLocation
import com.rozgaadi.model.impl.AppNotification

class FirebaseJobRepository(
    private val db: FirebaseDatabase = FirebaseDatabase.getInstance()
) : JobRepository {
    private val jobsRef = db.reference.child("jobs")
    private val applicationsRef = db.reference.child("applications")

    override fun postJob(job: Job, onComplete: (Boolean) -> Unit) {
        val currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            Log.e("FirebaseJobRepository", "Cannot post job: User not authenticated")
            onComplete(false)
            return
        }

        val jobId = job.id.ifEmpty { jobsRef.push().key ?: return }
        
        // Update the job object with the ID and lowercase trimmed city
        job.id = jobId
        job.city = job.city.trim().lowercase()

        // Generate geohash for location searches
        if (job.latitude != null && job.longitude != null) {
            job.geohash = GeoFireUtils.getGeoHashForLocation(GeoLocation(job.latitude!!, job.longitude!!))
        } else {
            job.geohash = null
        }
        
        if (job.city.isBlank()) {
            Log.e("FirebaseJobRepository", "Cannot post job: City is blank")
            onComplete(false)
            return
        }
        
        Log.d("FirebaseJobRepository", "Posting job by user ${currentUser.uid} to path /jobs/$jobId in city ${job.city}")
        jobsRef.child(jobId).setValue(job).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.d("FirebaseJobRepository", "Post job successful")
                
                // Notify Poster for confirmation
                val confirmation = AppNotification(
                    title = "Job Posted Successfully!",
                    message = "Your job '${job.title}' is now live.",
                    type = "JobPosted",
                    senderId = job.providerId
                )
                sendNotification(job.providerId, confirmation)

                // BROADCAST to the city
                val broadcast = AppNotification(
                    title = "New Job Nearby!",
                    message = "A new '${job.title}' job is available in ${job.city}.",
                    type = "JobPosted:${job.id}",
                    senderId = job.providerId
                )
                val broadcastPath = "broadcasts/${job.city}"
                Log.d("FirebaseJobRepository", "Writing broadcast to: $broadcastPath")
                val broadcastRef = db.reference.child(broadcastPath).push()
                broadcast.id = broadcastRef.key ?: ""
                broadcastRef.setValue(broadcast).addOnCompleteListener { bTask ->
                    if (bTask.isSuccessful) {
                        Log.d("FirebaseJobRepository", "Broadcast write SUCCESS to $broadcastPath")
                    } else {
                        Log.e("FirebaseJobRepository", "Broadcast write FAILED: ${bTask.exception?.message}")
                    }
                }
            } else {
                Log.e("FirebaseJobRepository", "Post job failed: ${task.exception?.message}")
            }
            onComplete(task.isSuccessful)
        }
    }

    override fun getJobsByLocation(latitude: Double, longitude: Double, radiusInKm: Double, onResult: (List<Job>) -> Unit) {
        val center = GeoLocation(latitude, longitude)
        val radiusInM = radiusInKm * 1000.0

        Log.d("FirebaseJobRepository", "Radius Search: Lat=$latitude, Lon=$longitude, Radius=${radiusInKm}km")

        val bounds = GeoFireUtils.getGeoHashQueryBounds(center, radiusInM)
        val totalJobs = mutableListOf<Job>()
        var pendingQueries = bounds.size

        if (pendingQueries == 0) {
            Log.w("FirebaseJobRepository", "No query bounds generated")
            onResult(emptyList())
            return
        }

        for (b in bounds) {
            Log.d("FirebaseJobRepository", "Querying bound: ${b.startHash} to ${b.endHash}")
            jobsRef.orderByChild("geohash")
                .startAt(b.startHash)
                .endAt(b.endHash)
                .addListenerForSingleValueEvent(object : com.google.firebase.database.ValueEventListener {
                    override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                        Log.d("FirebaseJobRepository", "Bound result: ${snapshot.childrenCount} items")
                        snapshot.children.forEach { child ->
                            child.getValue(Job::class.java)?.let { job ->
                                Log.d("FirebaseJobRepository", "Checking job: ${job.title}, Status=${job.status}, Lat=${job.latitude}, Lon=${job.longitude}, Geohash=${job.geohash}")
                                if (job.status == "Open" && job.latitude != null && job.longitude != null) {
                                    val jobLoc = GeoLocation(job.latitude!!, job.longitude!!)
                                    val distanceInM = GeoFireUtils.getDistanceBetween(jobLoc, center)
                                    val distKm = distanceInM / 1000.0
                                    Log.d("FirebaseJobRepository", "Job ${job.title} distance: ${distKm}km")
                                    if (distanceInM <= radiusInM) {
                                        job.distanceKm = distKm
                                        totalJobs.add(job)
                                    }
                                }
                            }
                        }
                        
                        pendingQueries--
                        if (pendingQueries == 0) {
                            val sortedJobs = totalJobs.distinctBy { it.id }.sortedBy { it.distanceKm ?: Double.MAX_VALUE }
                            Log.d("FirebaseJobRepository", "Total Jobs Found within radius: ${sortedJobs.size}")
                            onResult(sortedJobs)
                        }
                    }

                    override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                        Log.e("FirebaseJobRepository", "Radius query failed: ${error.message}")
                        pendingQueries--
                        if (pendingQueries == 0) {
                            onResult(totalJobs.distinctBy { it.id })
                        }
                    }
                })
        }
    }

    override fun getJobsByCity(city: String, onResult: (List<Job>) -> Unit) {
        val searchCity = city.trim().lowercase()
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
        // Also delete from geohash if you were using a separate index, 
        // but here it's part of the job object, so removeValue() is enough.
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

        // Check if application already exists
        applicationsRef.child(applicationId).get().addOnSuccessListener { snapshot ->
            if (snapshot.exists()) {
                Log.d("FirebaseJobRepository", "Application already exists: $applicationId")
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
                        if (task.isSuccessful) {
                            Log.d("FirebaseJobRepository", "Application sent: $applicationId")
                            
                            // NOTIFY THE PROVIDER
                            val notification = com.rozgaadi.model.impl.AppNotification(
                                title = "New Job Interest!",
                                message = "${application.workerName} is interested in your job '${application.jobTitle}'.",
                                type = "JobInterest:${application.jobId}",
                                senderId = application.workerId
                            )
                            sendNotification(application.providerId, notification)
                        } else {
                            Log.e("FirebaseJobRepository", "Application failed: ${task.exception?.message}")
                        }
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
                            
                            // NOTIFY THE WORKER
                            val notification = com.rozgaadi.model.impl.AppNotification(
                                title = "Application Approved!",
                                message = "Your application for '${app.jobTitle}' has been accepted.",
                                type = "ApplicationAccepted",
                                senderId = app.providerId
                            )
                            sendNotification(app.workerId, notification)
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

    override fun sendNotification(receiverId: String, notification: com.rozgaadi.model.impl.AppNotification) {
        if (receiverId.isBlank()) {
            Log.e("FirebaseJobRepository", "[REPO] Cannot send notification: receiverId is blank")
            return
        }
        Log.d("FirebaseJobRepository", "[REPO] Attempting to send notification to: $receiverId")
        val ref = db.reference.child("notifications").child(receiverId).push()
        notification.id = ref.key ?: ""
        ref.setValue(notification).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.d("FirebaseJobRepository", "[REPO] Notification SUCCESSFULLY written to notifications/$receiverId")
            } else {
                Log.e("FirebaseJobRepository", "[REPO] Notification write FAILED for $receiverId: ${task.exception?.message}")
            }
        }
    }
}
