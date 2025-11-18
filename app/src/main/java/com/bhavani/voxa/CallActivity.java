package com.bhavani.voxa;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class CallActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_call);


        // Local variables instead of fields
        Button btnCallNgo = findViewById(R.id.btnCallNgo);
        Button btnCallPolice = findViewById(R.id.btnCallPolice);

        btnCallNgo.setOnClickListener(v -> makeCall("9543431023")); // NGO dummy
        btnCallPolice.setOnClickListener(v -> makeCall("100")); // Police
    }

    private void makeCall(String number) {
        try {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + number));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Call failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
