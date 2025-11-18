package com.bhavani.voxa;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class NgoChatActivity extends AppCompatActivity {

    private RecyclerView recyclerViewVoice;
    private VoiceReportAdapter voiceReportAdapter;
    private List<RecordActivity.VoiceReport> voiceReportList = new ArrayList<>();
    private FirebaseFirestore db;

    private final String userID = "userID"; // same as used in user side

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ngo_chat);

        recyclerViewVoice = findViewById(R.id.recyclerViewVoice);
        recyclerViewVoice.setLayoutManager(new LinearLayoutManager(this));

        db = FirebaseFirestore.getInstance();

        voiceReportAdapter = new VoiceReportAdapter(this, voiceReportList);
        recyclerViewVoice.setAdapter(voiceReportAdapter);

        loadVoiceReports();
    }

    private void loadVoiceReports() {
        db.collection("chats")
                .document(userID)
                .collection("voiceReports")
                .orderBy("timestamp")
                .addSnapshotListener((QuerySnapshot value, FirebaseFirestoreException error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value != null) {
                        for (DocumentChange dc : value.getDocumentChanges()) {
                            if (dc.getType() == DocumentChange.Type.ADDED) {
                                RecordActivity.VoiceReport report = dc.getDocument()
                                        .toObject(RecordActivity.VoiceReport.class);
                                voiceReportList.add(report);
                                voiceReportAdapter.notifyDataSetChanged();
                            }
                        }
                    }
                });
    }
}
