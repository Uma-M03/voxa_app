package com.bhavani.voxa;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.File;

public class RecordActivity extends AppCompatActivity {

    private Button btnStart, btnStop, btnUpload, btnPlay;
    private MediaRecorder recorder;
    private MediaPlayer mediaPlayer;
    private String filePath;

    private static final int REQUEST_PERMISSION_CODE = 1000;

    private FirebaseStorage storage;
    private FirebaseFirestore db;
    private final String userID = "userID"; // later replace with FirebaseAuth.getUid()

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_record);

        btnStart = findViewById(R.id.btnStart);
        btnStop = findViewById(R.id.btnStop);
        btnUpload = findViewById(R.id.btnUpload);
        btnPlay = findViewById(R.id.btnPlay);

        storage = FirebaseStorage.getInstance();
        db = FirebaseFirestore.getInstance();

        if (!checkPermission()) requestPermission();

        btnStart.setOnClickListener(v -> startRecording());
        btnStop.setOnClickListener(v -> stopRecording());
        btnUpload.setOnClickListener(v -> uploadToFirebase());
        btnPlay.setOnClickListener(v -> playRecording());
    }

    private void startRecording() {
        try {
            File dir = new File(getExternalFilesDir(Environment.DIRECTORY_MUSIC), "Recordings");
            if (!dir.exists()) dir.mkdirs();

            filePath = dir.getAbsolutePath() + "/voice_" + System.currentTimeMillis() + ".3gp";

            recorder = new MediaRecorder();
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            recorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
            recorder.setOutputFile(filePath);
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
            recorder.prepare();
            recorder.start();

            Toast.makeText(this, "Recording started 🎙️", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void stopRecording() {
        try {
            if (recorder != null) {
                recorder.stop();
                recorder.release();
                recorder = null;
                Toast.makeText(this, "Recording saved ✅", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Stop failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void playRecording() {
        if (filePath != null) {
            try {
                mediaPlayer = new MediaPlayer();
                mediaPlayer.setDataSource(filePath);
                mediaPlayer.prepare();
                mediaPlayer.start();
                Toast.makeText(this, "Playing recording...", Toast.LENGTH_SHORT).show();

                mediaPlayer.setOnCompletionListener(mp -> {
                    mp.release();
                    Toast.makeText(this, "Playback finished", Toast.LENGTH_SHORT).show();
                });

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Play failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(this, "No recording found!", Toast.LENGTH_SHORT).show();
        }
    }

    private void uploadToFirebase() {
        if (filePath == null) {
            Toast.makeText(this, "No file to upload!", Toast.LENGTH_SHORT).show();
            return;
        }

        File file = new File(filePath);
        if (!file.exists()) {
            Toast.makeText(this, "File not found!", Toast.LENGTH_SHORT).show();
            return;
        }

        Uri fileUri = Uri.fromFile(file);
        StorageReference ref = storage.getReference("recordings/" + userID + "_" + System.currentTimeMillis() + ".3gp");

        ref.putFile(fileUri)
                .addOnSuccessListener(taskSnapshot ->
                        ref.getDownloadUrl().addOnSuccessListener(uri -> {
                            saveAudioToFirestore(uri.toString());
                        })
                )
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Upload failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void saveAudioToFirestore(String audioUrl) {
        // Save the report to Firestore
        VoiceReport report = new VoiceReport(audioUrl, Timestamp.now());
        db.collection("chats")
                .document(userID)
                .collection("voiceReports")
                .add(report)
                .addOnSuccessListener(ref -> {
                    sendAlertMessage(audioUrl);
                    Toast.makeText(this, "Voice report sent to NGO 🚨", Toast.LENGTH_LONG).show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error saving report: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    // 🔹 Notify NGO in chat (auto message)
    private void sendAlertMessage(String audioUrl) {
        Message alert = new Message(
                "🚨 Emergency voice report sent. Listen here: " + audioUrl,
                "user",
                "ngo",
                Timestamp.now()
        );
        db.collection("chats")
                .document(userID)
                .collection("messages")
                .add(alert);
    }

    private boolean checkPermission() {
        int recordPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO);
        int storagePermission = ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE);
        return recordPermission == PackageManager.PERMISSION_GRANTED &&
                storagePermission == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermission() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.RECORD_AUDIO, Manifest.permission.WRITE_EXTERNAL_STORAGE},
                REQUEST_PERMISSION_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION_CODE) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                    grantResults[1] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permission Granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permission Denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Simple model for Firestore
    public static class VoiceReport {
        public String audioUrl;
        public Timestamp timestamp;

        public VoiceReport() {}

        public VoiceReport(String audioUrl, Timestamp timestamp) {
            this.audioUrl = audioUrl;
            this.timestamp = timestamp;
        }
    }
}



