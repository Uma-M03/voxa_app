package com.bhavani.voxa;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.File;

public class ShakeDetectionService extends Service implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private int shakeCount = 0;
    private long lastShakeTime = 0;
    private FirebaseFirestore db;
    private final String userID = "userID"; // Replace with FirebaseAuth UID

    // Hold latest recorded audio path
    public static String latestAudioPath = null;

    public ShakeDetectionService() {
        super();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        db = FirebaseFirestore.getInstance();
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);

        createNotification(); // Keep service alive in foreground
    }

    private void createNotification() {
        String channelId = "sos_channel";
        String channelName = "SOS Alert Service";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel =
                    new NotificationChannel(channelId, channelName, NotificationManager.IMPORTANCE_LOW);
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }

        Notification notification = new NotificationCompat.Builder(this, channelId)
                .setContentTitle("Voxa Active")
                .setContentText("Shake 3 times to send SOS alert")
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setOngoing(true)
                .build();

        startForeground(1, notification);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (sensorManager != null) sensorManager.unregisterListener(this);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];
        double acceleration = Math.sqrt(x * x + y * y + z * z) - SensorManager.GRAVITY_EARTH;

        if (acceleration > 12) { // Shake threshold
            long currentTime = System.currentTimeMillis();
            if ((currentTime - lastShakeTime) > 1000) {
                shakeCount++;
                lastShakeTime = currentTime;
                if (shakeCount >= 3) {
                    shakeCount = 0;
                    sendSOSAlert();
                }
            }
        }
    }

    private void sendSOSAlert() {
        // Vibrate safely
        Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (vibrator != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                vibrator.vibrate(VibrationEffect.createOneShot(400, VibrationEffect.DEFAULT_AMPLITUDE));
            else vibrator.vibrate(400);
        }

        String location = getLocationLink();
        String msg = "🚨 Emergency Alert! User may be in danger.\nLocation: " + location;

        // Send SOS text message
        db.collection("chats").document(userID).collection("messages")
                .add(new Message(msg, "user", "ngo", Timestamp.now()));

        // Upload latest audio if available
        if (latestAudioPath != null) {
            File file = new File(latestAudioPath);
            if (file.exists()) {
                Uri fileUri = Uri.fromFile(file);
                StorageReference ref = FirebaseStorage.getInstance()
                        .getReference("recordings/" + userID + "_" + System.currentTimeMillis() + ".3gp");

                ref.putFile(fileUri)
                        .addOnSuccessListener(taskSnapshot ->
                                ref.getDownloadUrl().addOnSuccessListener(uri -> {
                                    // Send Firestore message with audio link
                                    Message alert = new Message(
                                            "🚨 Emergency voice report sent. Listen here: " + uri.toString(),
                                            "user", "ngo", Timestamp.now());
                                    db.collection("chats").document(userID)
                                            .collection("messages").add(alert);
                                    showLEDNotification("SOS Audio Sent 🚨");
                                }))
                        .addOnFailureListener(e -> Toast.makeText(this,
                                "Failed to upload SOS audio: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }

        Toast.makeText(this, "SOS Alert Sent!", Toast.LENGTH_LONG).show();
    }

    private void showLEDNotification(String message) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "sos_channel")
                .setContentTitle("SOS Sent")
                .setContentText(message)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setAutoCancel(true)
                .setLights(0xFFFF0000, 500, 1000) // LED red blink
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        NotificationManagerCompat manager = NotificationManagerCompat.from(this);
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            manager.notify(2001, builder.build());
        }
    }

    private String getLocationLink() {
        try {
            LocationManager locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);

            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                return "Location permission missing";
            }

            Location loc = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (loc != null) {
                double lat = loc.getLatitude();
                double lon = loc.getLongitude();
                return "https://maps.google.com/?q=" + lat + "," + lon;
            } else return "Location not available";
        } catch (SecurityException e) {
            return "Location permission denied";
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}
