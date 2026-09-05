package com.rozgaadi.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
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
                
                // --- START FOREGROUND SERVICE (Universal Compatibility) ---
                val notification = createMinimalForegroundNotification()
                
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    // Android 14+ (API 34+)
                    startForeground(
                        FOREGROUND_SERVICE_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                    )
                } else {
                    // Android 6.0 to Android 13
                    startForeground(FOREGROUND_SERVICE_ID, notification)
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

    companion object {
        const val FOREGROUND_SERVICE_ID = 1001
        const val CHANNEL_SERVICE = "notification_service_channel"
        const val CHANNEL_ALERTS = "rozgaadi_alerts"
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            
            // 1. FOREGROUND SERVICE CHANNEL - SILENT
            val serviceChannel = NotificationChannel(
                CHANNEL_SERVICE,
                "RozGaadi Background Service",
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                description = "Required for background job monitoring"
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_SECRET
                setBypassDnd(false)
                enableLights(false)
                enableVibration(false)
                setSound(null, null)
                vibrationPattern = null
            }
            manager.createNotificationChannel(serviceChannel)
            
            // 2. ALERTS CHANNEL - HIGH PRIORITY
            val alertsChannel = NotificationChannel(
                CHANNEL_ALERTS,
                "RozGaadi Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Job alerts, application updates, messages"
                setShowBadge(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                enableVibration(true)
                enableLights(true)
            }
            manager.createNotificationChannel(alertsChannel)
        }
    }

    private fun createMinimalForegroundNotification(): Notification {
        val icon = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            android.R.color.transparent
        } else {
            android.R.drawable.ic_menu_report_image
        }

        return NotificationCompat.Builder(this, CHANNEL_SERVICE)
            .setContentTitle("")
            .setContentText("")
            .setSubText("")
            .setSmallIcon(icon)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setVisibility(NotificationCompat.VISIBILITY_SECRET)
            .setOngoing(true)
            .setShowWhen(false)
            .setOnlyAlertOnce(true)
            .setColorized(false)
            .setSilent(true)
            .build()
    }

    private fun startListeners(userId: String, city: String) {
        Log.d("NotificationService", "Starting listeners - User: $userId, City: $city")

        // 1. Personal Listener
        val personalPath = "notifications/$userId"
        Log.d("NotificationService", "Listening for personal notifications at: $personalPath")
        val personalRef = db.reference.child(personalPath)
        personalListener = object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val notification = snapshot.getValue(AppNotification::class.java)
                if (notification == null) {
                    Log.e("NotificationService", "Failed to parse notification object! Raw: ${snapshot.value}")
                    return
                }

                if (!notification.isRead) {
                    val age = Math.abs(System.currentTimeMillis() - notification.timestamp)
                    Log.d("NotificationService", "Personal notification added: ${snapshot.key}, age: $age ms")
                    if (age < 3600000) {
                        showRealNotification(notification)
                    } else {
                        Log.d("NotificationService", "Skipping old personal notification (age: $age ms)")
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

        // 2. Broadcast Listener
        val broadcastPath = "broadcasts/$city"
        Log.d("NotificationService", "Listening for broadcasts at: $broadcastPath")
        val broadcastRef = db.reference.child(broadcastPath)
        broadcastListener = object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val notification = snapshot.getValue(AppNotification::class.java)
                if (notification == null) {
                    Log.e("NotificationService", "Failed to parse broadcast object! Raw: ${snapshot.value}")
                    return
                }

                if (notification.id.isNotBlank()) {
                    val age = Math.abs(System.currentTimeMillis() - notification.timestamp)
                    Log.d("NotificationService", "Broadcast received: ${snapshot.key}, age: $age ms")
                    
                    if (notification.senderId != userId) {
                        if (age < 3600000) {
                            showRealNotification(notification)
                        } else {
                            Log.d("NotificationService", "Skipping old broadcast (diff: $age ms)")
                        }
                    } else {
                        Log.d("NotificationService", "Ignoring self-posted broadcast")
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
        Log.d("NotificationService", "[REAL NOTIFICATION SENT] ID: ${appNotification.id}, Title: ${appNotification.title}")
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 
            appNotification.id.hashCode(), 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_ALERTS)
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
