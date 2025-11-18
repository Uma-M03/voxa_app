package com.bhavani.voxa;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText diaryContent;
    private static final String SECRET_PIN = "0310"; // PIN for hidden access

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        diaryContent = findViewById(R.id.diaryContent);

        // 🧭 Long press diary to enter secret mode (VeilVoice hidden area)
        diaryContent.setOnLongClickListener(v -> {
            showPinDialog();
            return true;
        });

        // 🚨 Start background shake detection service (runs always)
        startShakeDetectionService();
    }

    // 🧩 PIN Dialog
    private void showPinDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setTitle("Enter Secret PIN");

        final EditText input = new EditText(MainActivity.this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        builder.setView(input);

        builder.setPositiveButton("OK", (dialog, which) -> {
            String pin = input.getText().toString().trim();

            if (pin.isEmpty()) {
                Toast.makeText(MainActivity.this, "PIN cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            if (pin.equals(SECRET_PIN)) {
                // ✅ Correct PIN → Open the secret activity
                Intent intent = new Intent(MainActivity.this, SecretActivity.class);
                startActivity(intent);
            } else {
                // ❌ Wrong PIN
                Toast.makeText(MainActivity.this, "Incorrect PIN", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    // 🚨 Background shake detection (runs even if app minimized)
    private void startShakeDetectionService() {
        Intent serviceIntent = new Intent(this, ShakeDetectionService.class);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent);
        } else {
            startService(serviceIntent);
        }
    }
}