package com.bhavani.voxa;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class WomenActActivity extends AppCompatActivity {

    TextView txtTips, txtRights;
    Button btnSelfDefense, btnHelpline, btnPoliceMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_women_act);

        txtTips = findViewById(R.id.txtTips);
        txtRights = findViewById(R.id.txtRights);
        btnSelfDefense = findViewById(R.id.btnSelfDefense);
        btnHelpline = findViewById(R.id.btnHelpline);
        btnPoliceMap = findViewById(R.id.btnPoliceMap);

        // 🧠 Set Safety Tips
        txtTips.setText(
                "🛡️ Stay aware of your surroundings\n" +
                        "🚶‍♀️ Avoid isolated areas when alone\n" +
                        "📱 Share live location with trusted contacts\n" +
                        "🚕 Verify driver details before boarding cabs\n" +
                        "🔊 Carry safety devices like pepper spray or siren app"
        );






        // ⚖️ Women Rights
        txtRights.setText(
                "⚖️ Women Legal Rights in India:\n" +
                        "1️⃣ Right to Equal Pay\n" +
                        "2️⃣ Protection under IPC 354 (Assault)\n" +
                        "3️⃣ Sexual Harassment Act, 2013\n" +
                        "4️⃣ Right to Privacy during medical checkup\n" +
                        "5️⃣ Right to free legal aid"
        );

        // 🎬 Open Self Defense Video
        btnSelfDefense.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://youtube.com/shorts/jA06UviQHmI?si=M1RCYBPBnMWpnoK1"));
            intent.setData(Uri.parse("https://youtu.be/MybIOuS30lk?si=8WSwA4DAsCNFut7N"));
            startActivity(intent);
        });

        // 📞 Emergency Helpline Numbers
        btnHelpline.setOnClickListener(v -> {
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:1091")); // Women helpline India
            startActivity(callIntent);
        });

        // 🗺️ Open Nearby Police Station (Google Maps)
        btnPoliceMap.setOnClickListener(v -> {
            String mapQuery = "geo:0,0?q=nearby+police+station";
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(mapQuery));
            mapIntent.setPackage("com.google.android.apps.maps");
            startActivity(mapIntent);
        });
    }
}
