package com.bhavani.voxa;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class SecretActivity extends AppCompatActivity {

    Button recordButton, chatButton, callButton, womenActButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_secret);

        recordButton = findViewById(R.id.recordButton);
        chatButton = findViewById(R.id.chatButton);
        callButton = findViewById(R.id.callButton);
        womenActButton = findViewById(R.id.womenActButton); // 🔹 new button

        // 🎙️ Open RecordActivity
        recordButton.setOnClickListener(v -> {
            Intent intent = new Intent(SecretActivity.this, RecordActivity.class);
            startActivity(intent);
        });

        // 💬 Open ChatActivity
        chatButton.setOnClickListener(v -> {
            Intent intent = new Intent(SecretActivity.this, ChatActivity.class);
            startActivity(intent);
        });

        // 📞 Open CallActivity
        callButton.setOnClickListener(v -> {
            Intent intent = new Intent(SecretActivity.this, CallActivity.class);
            startActivity(intent);
        });

        // 👩‍🦰 Open WomenActActivity (safety awareness)
        womenActButton.setOnClickListener(v -> {
            Intent intent = new Intent(SecretActivity.this, WomenActActivity.class);
            startActivity(intent);
        });
    }
}
