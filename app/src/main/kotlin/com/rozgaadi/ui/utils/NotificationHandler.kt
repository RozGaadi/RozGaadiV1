package com.rozgaadi.ui.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.rozgaadi.MainActivity
import com.rozgaadi.model.impl.AppNotification
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase

class NotificationHandler(private val context: Context) {

    private val db = FirebaseDatabase.getInstance()
    private var listener: ChildEventListener? = null

    fun startListening(userId: String) {
        if (userId.isBlank() || listener != null) return

        val notificationsRef = db.reference.child("notifications").child(userId)
        
        listener = object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val notification = snapshot.getValue(AppNotification::class.java)
                if (notification != null && !notification.isRead) {
                    // Check if the notification is recent (within last 5 minutes)
                    if (System.currentTimeMillis() - notification.timestamp < 300000) {
                        showNotification(notification)
                    }
                }
            }
            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onCancelled(error: DatabaseError) {}
        }
        
        notificationsRef.addChildEventListener(listener!!)
    }

    fun stopListening(userId: String) {
        if (userId.isNotBlank() && listener != null) {
            db.reference.child("notifications").child(userId).removeEventListener(listener!!)
            listener = null
        }
    }

    private fun showNotification(appNotification: AppNotification) {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = "rozgaadi_app_notifications"
        val notificationBuilder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(appNotification.title)
            .setContentText(appNotification.message)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "RozGaadi Activity",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        notificationManager.notify(appNotification.id.hashCode(), notificationBuilder.build())
    }
}
