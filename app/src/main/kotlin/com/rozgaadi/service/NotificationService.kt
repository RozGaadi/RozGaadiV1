package com.rozgaadi.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.rozgaadi.MainActivity
import com.rozgaadi.model.impl.AppNotification
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase

class NotificationService : Service() {

    private val db = FirebaseDatabase.getInstance()
    private var personalListener: ChildEventListener? = null
    private var broadcastListener: ChildEventListener? = null
    private var currentUserId: String? = null
    private var currentCity: String? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val userId = intent?.getStringExtra("userId")
        val city = intent?.getStringExtra("city")?.trim()?.lowercase()

        if (!userId.isNullOrBlank()) {
            if (userId != currentUserId || city != currentCity) {
                Log.d("NotificationService", "Updating service - User: $userId, City: $city")
                stopListeners()
                currentUserId = userId
                currentCity = city
                
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForeground(1, createForegroundNotification())
                }
                
                if (!city.isNullOrBlank()) {
                    startListeners(userId, city)
                } else {
                    Log.d("NotificationService", "Service running but waiting for city to start listeners")
                }
            } else {
                Log.d("NotificationService", "Service already running with correct parameters")
            }
        } else {
            Log.d("NotificationService", "Stopping service - No UserID")
            stopSelf()
        }

        return START_STICKY
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            
            // Channel for the foreground service itself
            val serviceChannel = NotificationChannel(
                "notification_service_channel",
                "RozGaadi Background Service",
                NotificationManager.IMPORTANCE_LOW
            )
            manager.createNotificationChannel(serviceChannel)
            
            // Channel for actual user alerts
            val alertsChannel = NotificationChannel(
                "rozgaadi_alerts",
                "RozGaadi Alerts",
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(alertsChannel)
        }
    }

    private fun createForegroundNotification(): Notification {
        return NotificationCompat.Builder(this, "notification_service_channel")
            .setContentTitle("RozGaadi is active")
            .setContentText("Listening for job updates in ${currentCity ?: "your area"}")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun startListeners(userId: String, city: String) {
        Log.d("NotificationService", "Starting listeners - User: $userId, City: $city")

        // 1. Personal Listener (Applications, Results)
        val personalPath = "notifications/$userId"
        Log.d("NotificationService", "Listening for personal notifications at: $personalPath")
        val personalRef = db.reference.child(personalPath)
        personalListener = object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val value = snapshot.value
                val notification = snapshot.getValue(AppNotification::class.java)
                
                if (notification == null) {
                    Log.e("NotificationService", "Failed to parse notification object! Raw data: $value")
                    return
                }

                if (!notification.isRead) {
                    val age = Math.abs(System.currentTimeMillis() - notification.timestamp)
                    Log.d("NotificationService", "Personal notification added: ${snapshot.key}, time diff: $age ms")
                    // Show if within 1 hour window
                    if (age < 3600000) {
                        showRealNotification(notification)
                    }
                }
            }
            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onCancelled(error: DatabaseError) {
                Log.e("NotificationService", "Personal listener cancelled: ${error.message}")
            }
        }
        personalRef.addChildEventListener(personalListener!!)

        // 2. City Broadcast Listener (New Jobs)
        val broadcastPath = "broadcasts/$city"
        Log.d("NotificationService", "Listening for broadcasts at: $broadcastPath")
        val broadcastRef = db.reference.child(broadcastPath)

        broadcastListener = object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val value = snapshot.value
                val notification = snapshot.getValue(AppNotification::class.java)
                
                if (notification == null) {
                    Log.e("NotificationService", "Failed to parse broadcast object! Raw data: $value")
                    return
                }

                if (notification.id.isNotBlank()) {
                    val age = Math.abs(System.currentTimeMillis() - notification.timestamp)
                    Log.d("NotificationService", "Broadcast received: ${snapshot.key}, time diff: $age ms, sender: ${notification.senderId}")
                    
                    // Don't show if I am the one who posted it
                    if (notification.senderId != userId) {
                        // Show if within 1 hour window
                        if (age < 3600000) {
                            Log.d("NotificationService", "Triggering alert for: ${notification.title}")
                            showRealNotification(notification)
                        } else {
                            Log.d("NotificationService", "Skipping old broadcast (diff: $age ms)")
                        }
                    }
                }
            }
            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onCancelled(error: DatabaseError) {
                Log.e("NotificationService", "Broadcast listener cancelled: ${error.message}")
            }
        }
        broadcastRef.addChildEventListener(broadcastListener!!)
    }

    private fun showRealNotification(appNotification: AppNotification) {
        Log.d("NotificationService", "[REAL NOTIFICATION SENT] ID: ${appNotification.id}, Title: ${appNotification.title}, Type: ${appNotification.type}")
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 
            appNotification.id.hashCode(), 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, "rozgaadi_alerts")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(appNotification.title)
            .setContentText(appNotification.message)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setVibrate(longArrayOf(0, 500, 200, 500))
            .setLights(0xFF00FF00.toInt(), 300, 1000)
            .setContentIntent(pendingIntent)

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(appNotification.id.hashCode(), builder.build())
    }

    private fun stopListeners() {
        personalListener?.let { 
            currentUserId?.let { uid -> db.reference.child("notifications").child(uid).removeEventListener(it) }
        }
        broadcastListener?.let { 
            currentCity?.let { city -> db.reference.child("broadcasts").child(city).removeEventListener(it) }
        }
        personalListener = null
        broadcastListener = null
    }

    override fun onDestroy() {
        stopListeners()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            stopForeground(true)
        }
        super.onDestroy()
    }
}
