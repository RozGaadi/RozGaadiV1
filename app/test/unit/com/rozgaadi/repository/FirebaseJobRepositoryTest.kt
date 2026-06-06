package com.rozgaadi.repository

import android.util.Log
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.*
import com.rozgaadi.model.impl.AppNotification
import com.rozgaadi.model.impl.Job
import com.rozgaadi.model.impl.JobApplication
import com.rozgaadi.repository.impl.FirebaseJobRepository
import io.mockk.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class FirebaseJobRepositoryTest {

    private lateinit var repository: FirebaseJobRepository
    private lateinit var db: FirebaseDatabase
    private lateinit var auth: FirebaseAuth
    private lateinit var dbRef: DatabaseReference
    
    // Top-level node mocks
    private lateinit var jobsRef: DatabaseReference
    private lateinit var appsRef: DatabaseReference
    private lateinit var notificationsRef: DatabaseReference
    private lateinit var broadcastsRef: DatabaseReference
    private lateinit var usersRef: DatabaseReference
    
    // Node-specific child mocks
    private lateinit var jobChildRef: DatabaseReference
    private lateinit var appChildRef: DatabaseReference
    private lateinit var notificationChildRef: DatabaseReference
    private lateinit var broadcastNodeRef: DatabaseReference
    private lateinit var userChildRef: DatabaseReference

    // Push leaf mocks
    private lateinit var notificationPushRef: DatabaseReference
    private lateinit var broadcastPushRef: DatabaseReference

    @Before
    fun setup() {
        mockkStatic(Log::class)
        every { Log.d(any(), any()) } returns 0
        every { Log.e(any(), any()) } returns 0

        auth = mockk(relaxed = true)
        mockkStatic(FirebaseAuth::class)
        every { FirebaseAuth.getInstance() } returns auth

        db = mockk(relaxed = true)
        dbRef = mockk(relaxed = true)
        
        jobsRef = mockk(relaxed = true)
        appsRef = mockk(relaxed = true)
        notificationsRef = mockk(relaxed = true)
        broadcastsRef = mockk(relaxed = true)
        usersRef = mockk(relaxed = true)
        
        jobChildRef = mockk(relaxed = true)
        appChildRef = mockk(relaxed = true)
        notificationChildRef = mockk(relaxed = true)
        broadcastNodeRef = mockk(relaxed = true)
        userChildRef = mockk(relaxed = true)
        
        notificationPushRef = mockk(relaxed = true)
        broadcastPushRef = mockk(relaxed = true)

        every { db.reference } returns dbRef
        
        // Map top-level nodes
        every { dbRef.child("jobs") } returns jobsRef
        every { dbRef.child("applications") } returns appsRef
        every { dbRef.child("notifications") } returns notificationsRef
        every { dbRef.child("users") } returns usersRef
        
        // Handle city-specific broadcast nodes (e.g., broadcasts/noida)
        every { dbRef.child(match { it.startsWith("broadcasts/") }) } returns broadcastNodeRef
        
        // Map children for each node
        every { jobsRef.child(any()) } returns jobChildRef
        every { jobsRef.push() } returns jobChildRef
        every { jobChildRef.key } returns "j1"
        
        every { appsRef.child(any()) } returns appChildRef
        
        every { notificationsRef.child(any()) } returns notificationChildRef
        every { notificationChildRef.push() } returns notificationPushRef
        every { notificationPushRef.key } returns "n1"
        
        every { broadcastNodeRef.push() } returns broadcastPushRef
        every { broadcastPushRef.key } returns "b1"
        
        every { usersRef.child(any()) } returns userChildRef

        // Initialise repository (calls constructor which accesses dbRef.child("jobs") and "applications")
        repository = FirebaseJobRepository(db)
    }

    private fun <T> mockTask(result: T?, isSuccessful: Boolean = true, exception: Exception? = null): Task<T> {
        val task = mockk<Task<T>>()
        every { task.isSuccessful } returns isSuccessful
        every { task.result } returns result
        every { task.exception } returns exception
        
        val completeListenerSlot = slot<OnCompleteListener<T>>()
        every { task.addOnCompleteListener(capture(completeListenerSlot)) } answers {
            completeListenerSlot.captured.onComplete(task)
            task
        }
        
        val successListenerSlot = slot<OnSuccessListener<in T>>()
        every { task.addOnSuccessListener(capture(successListenerSlot)) } answers {
            if (isSuccessful) successListenerSlot.captured.onSuccess(result as T)
            task
        }

        val failureListenerSlot = slot<OnFailureListener>()
        every { task.addOnFailureListener(capture(failureListenerSlot)) } answers {
            if (!isSuccessful && exception != null) failureListenerSlot.captured.onFailure(exception)
            task
        }
        
        return task
    }

    @Test
    fun `postJob fails if user not authenticated`() {
        every { auth.currentUser } returns null
        var success = true
        repository.postJob(Job()) { success = it }
        assertFalse(success)
    }

    @Test
    fun `postJob fails if city is blank`() {
        every { auth.currentUser } returns mockk()
        var success = true
        repository.postJob(Job(city = "")) { success = it }
        assertFalse(success)
    }

    @Test
    fun `postJob succeeds and sends notifications and broadcasts`() {
        val user = mockk<FirebaseUser> { every { uid } returns "p1" }
        every { auth.currentUser } returns user
        
        val job = Job(id = "j1", title = "Painter", city = " Noida ", providerId = "p1")
        
        // Mocking setValue for job and broadcast
        every { jobChildRef.setValue(any()) } returns mockTask(null)
        every { broadcastPushRef.setValue(any()) } returns mockTask(null)
        every { notificationPushRef.setValue(any()) } returns mockTask(null)

        var success = false
        repository.postJob(job) { success = it }

        assertTrue(success)
        assertEquals("noida", job.city)
        verify { jobChildRef.setValue(job) }
        
        // Verify broadcast path
        verify { dbRef.child("broadcasts/noida") }
        verify { broadcastNodeRef.push() }
        verify { broadcastPushRef.setValue(any()) }
        
        // Verify provider confirmation notification
        verify { dbRef.child("notifications") }
        verify { notificationsRef.child("p1") }
        verify { notificationChildRef.push() }
        verify { notificationPushRef.setValue(any()) }
    }

    @Test
    fun `getJobsByCity returns only open jobs`() {
        val query = mockk<Query>()
        every { jobsRef.orderByChild("city") } returns query
        every { query.equalTo("noida") } returns query
        
        val snapshot = mockk<DataSnapshot>()
        val job1 = mockk<DataSnapshot> {
            every { getValue(Job::class.java) } returns Job(id = "1", status = "Open")
        }
        val job2 = mockk<DataSnapshot> {
            every { getValue(Job::class.java) } returns Job(id = "2", status = "Filled")
        }
        every { snapshot.children } returns listOf(job1, job2)
        
        val listenerSlot = slot<ValueEventListener>()
        every { query.addListenerForSingleValueEvent(capture(listenerSlot)) } answers {
            listenerSlot.captured.onDataChange(snapshot)
        }

        var results = listOf<Job>()
        repository.getJobsByCity(" Noida ") { results = it }
        
        assertEquals(1, results.size)
        assertEquals("1", results[0].id)
    }

    @Test
    fun `getMyJobs filters by providerId`() {
        val query = mockk<Query>()
        every { jobsRef.orderByChild("providerId") } returns query
        every { query.equalTo("p1") } returns query
        
        val snapshot = mockk<DataSnapshot>()
        val job = Job(id = "j1", providerId = "p1")
        every { snapshot.children } returns listOf(mockk { every { getValue(Job::class.java) } returns job })
        
        val listenerSlot = slot<ValueEventListener>()
        every { query.addListenerForSingleValueEvent(capture(listenerSlot)) } answers {
            listenerSlot.captured.onDataChange(snapshot)
        }

        var results = listOf<Job>()
        repository.getMyJobs("p1") { results = it }
        assertEquals(1, results.size)
    }

    @Test
    fun `deleteJob calls removeValue`() {
        every { jobChildRef.removeValue() } returns mockTask(null)
        var success = false
        repository.deleteJob("j1") { success = it }
        assertTrue(success)
        verify { jobChildRef.removeValue() }
    }

    @Test
    fun `applyForJob prevents duplicates and checks job status`() {
        val app = JobApplication(jobId = "j1", workerId = "w1", providerId = "p1")
        
        // Mock existing check
        val appSnap = mockk<DataSnapshot> { every { exists() } returns false }
        every { appChildRef.get() } returns mockTask(appSnap)
        
        // Mock job check
        val jobSnap = mockk<DataSnapshot> { 
            every { getValue(Job::class.java) } returns Job(status = "Open")
        }
        every { jobChildRef.get() } returns mockTask(jobSnap)
        
        every { appChildRef.setValue(any()) } returns mockTask(null)
        every { notificationPushRef.setValue(any()) } returns mockTask(null)

        var success = false
        repository.applyForJob(app) { success = it }
        
        assertTrue(success)
        assertEquals("j1_w1", app.id)
        verify { dbRef.child("notifications") }
        verify { notificationsRef.child("p1") }
        verify { notificationChildRef.push() }
        verify { notificationPushRef.setValue(any()) }
    }

    @Test
    fun `applyForJob returns true if already exists`() {
        val app = JobApplication(jobId = "j1", workerId = "w1")
        val appSnap = mockk<DataSnapshot> { every { exists() } returns true }
        every { appChildRef.get() } returns mockTask(appSnap)
        
        var success = false
        repository.applyForJob(app) { success = it }
        assertTrue(success)
    }

    @Test
    fun `getApplications methods use query filters`() {
        val query = mockk<Query>()
        every { appsRef.orderByChild(any()) } returns query
        every { query.equalTo(any<String>()) } returns query
        
        val snapshot = mockk<DataSnapshot> { every { children } returns emptyList() }
        val listenerSlot = slot<ValueEventListener>()
        every { query.addListenerForSingleValueEvent(capture(listenerSlot)) } answers {
            listenerSlot.captured.onDataChange(snapshot)
        }

        repository.getApplicationsForJob("j1") {}
        verify { appsRef.orderByChild("jobId") }

        repository.getApplicationsForProvider("p1") {}
        verify { appsRef.orderByChild("providerId") }

        repository.getMyApplications("w1") {}
        verify { appsRef.orderByChild("workerId") }
    }

    @Test
    fun `updateApplicationStatus handles Accepted by updating multiple nodes`() {
        val app = JobApplication(id = "a1", jobId = "j1", workerId = "w1", providerId = "p1", jobTitle = "T")
        val appSnap = mockk<DataSnapshot> { every { getValue(JobApplication::class.java) } returns app }
        every { appChildRef.get() } returns mockTask(appSnap)
        
        every { dbRef.updateChildren(any()) } returns mockTask(null)
        every { notificationPushRef.setValue(any()) } returns mockTask(null)

        var success = false
        repository.updateApplicationStatus("j1", "a1", "Accepted", null) { res -> success = res }
        
        assertTrue(success)
        verify { dbRef.updateChildren(match { 
            it["applications/a1/status"] == "Accepted" && it["jobs/j1/status"] == "Filled"
        }) }
        verify { notificationsRef.child("w1") }
        verify { notificationPushRef.setValue(any()) }
    }

    @Test
    fun `updateApplicationStatus handles Rejected by updating only application`() {
        every { appChildRef.updateChildren(any()) } returns mockTask(null)
        
        var success = false
        repository.updateApplicationStatus("j1", "a1", "Rejected", "No skill") { res -> success = res }
        
        assertTrue(success)
        verify { appChildRef.updateChildren(match { it["status"] == "Rejected" && it["rejectionReason"] == "No skill" }) }
    }

//    @Test
//    fun `getProviderProfile and updateUserSeenStats use database`() {
//        every { userChildRef.get() } returns mockTask(mockk(relaxed = true))
//        repository.getProviderProfile("u1") {}
//        verify { userChildRef.get() }
//
//        every { userChildRef.updateChildren(any()) } returns mockTask(null)
//        repository.updateUserSeenStats("u1", 1, 2, 3)
//        verify { userChildRef.updateChildren(any()) }
//    }

    @Test
    fun `sendNotification pushes to correct node`() {
        every { notificationPushRef.setValue(any()) } returns mockTask(null)

        val notification = AppNotification(title = "T")
        repository.sendNotification("r1", notification)
        
        assertEquals("n1", notification.id)
        verify { dbRef.child("notifications") }
        verify { notificationsRef.child("r1") }
        verify { notificationChildRef.push() }
        verify { notificationPushRef.setValue(notification) }
    }
}
