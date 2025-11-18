package com.bhavani.voxa;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatActivity extends AppCompatActivity {

    private EditText etMessage;
    private Button btnSend;
    private RecyclerView recyclerViewChat;

    private FirebaseFirestore db;
    private ChatAdapter chatAdapter;
    private List<Message> messageList = new ArrayList<>();

    private final String userID = "userID"; // later -> FirebaseAuth.getUid()
    private final String currentReceiver = "ngo";

    // 🔹 Flags for asking details step by step
    private boolean askingName = false;
    private boolean askingAge = false;
    private boolean askingLocation = false;
    private boolean askingIssue = false;

    // 🔹 Temporary map to hold user details
    private Map<String, Object> userDetails = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        recyclerViewChat = findViewById(R.id.recyclerViewChat);

        db = FirebaseFirestore.getInstance();

        chatAdapter = new ChatAdapter(this);
        recyclerViewChat.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewChat.setAdapter(chatAdapter);

        loadMessages();

        btnSend.setOnClickListener(v -> sendMessage());
    }

    private void sendMessage() {
        String msgText = etMessage.getText().toString().trim();
        if (msgText.isEmpty()) {
            Toast.makeText(this, "Enter message", Toast.LENGTH_SHORT).show();
            return;
        }

        Message message = new Message(
                msgText,
                "user",
                currentReceiver,
                Timestamp.now()
        );

        db.collection("chats")
                .document(userID)
                .collection("messages")
                .add(message)
                .addOnSuccessListener(ref -> {
                    etMessage.setText("");
                    handleUserMessage(msgText);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    // 🔹 Handles logic for auto-reply and NGO questions
    private void handleUserMessage(String userMsg) {
        String msg = userMsg.toLowerCase();

        if (askingName) {
            userDetails.put("name", userMsg);
            askingName = false;
            askingAge = true;
            sendNgoMessage("Thank you, " + userMsg + " 💙. Can you please tell me your age?");
            return;
        }

        if (askingAge) {
            userDetails.put("age", userMsg);
            askingAge = false;
            askingLocation = true;
            sendNgoMessage("Got it. Can you share which city or area you are currently in?");
            return;
        }

        if (askingLocation) {
            userDetails.put("location", userMsg);
            askingLocation = false;
            askingIssue = true;
            sendNgoMessage("Thank you for sharing that. Lastly, could you briefly describe the issue or concern?");
            return;
        }

        if (askingIssue) {
            userDetails.put("issue", userMsg);
            askingIssue = false;

            // Save all collected details to Firestore under the user document
            db.collection("chats")
                    .document(userID)
                    .set(Map.of("details", userDetails))
                    .addOnSuccessListener(a ->
                            sendNgoMessage("Your details have been recorded safely 🔒. "
                                    + "Our NGO team will reach out to you soon. Please stay strong — you are not alone."))
                    .addOnFailureListener(e ->
                            sendNgoMessage("Sorry, we couldn’t save your details. Please try again."));

            return;
        }

        // 🔹 If not in detail collection mode, check for help keywords
        if (msg.contains("i need a help") || msg.contains("help") || msg.contains("emergency")) {
            sendNgoMessage("We are here for you 💙. Please stay calm and safe. "
                    + "Before we connect you with our team, can I know your name?");
            askingName = true;
        } else if (msg.contains("hi") || msg.contains("hello") || msg.contains("hey")) {
            sendNgoMessage("Hello 👋! This is voxa Support. "
                    + "If you ever need help or wish to report something, just type 'I need a help'.");
        } else if (msg.contains("thank")) {
            sendNgoMessage("You’re welcome 💜. Remember, every message you send is protected and private.");
        }
        else if (msg.contains("abuse") || msg.contains("violence")) {
            sendNgoMessage ("We understand this is difficult. Please don’t blame yourself. "
                    + "Try to stay somewhere safe and if possible, note any details for reporting later. "
                    + "Our team will contact you confidentially soon.");
        }
        else if (msg.contains("friend") || msg.contains("talk")) {
            sendNgoMessage("Of course 🤝. You can talk to us freely. "
                    + "Whatever you share will stay private. How are you feeling right now?");
        }
        else if (msg.contains("location") || msg.contains("i am stand ")) {
            sendNgoMessage("Of course 🤝. You can talk to us freely. "
                    + "Whatever you share will stay private. How are you feeling right now?");
        }

    }

    // 🔹 Sends NGO message to Firestore and updates UI
    private void sendNgoMessage(String replyText) {
        Message autoMsg = new Message(
                replyText,
                "ngo",
                "user",
                Timestamp.now()
        );

        db.collection("chats")
                .document(userID)
                .collection("messages")
                .add(autoMsg);
    }

    // 🔹 Loads messages in real-time
    private void loadMessages() {
        db.collection("chats")
                .document(userID)
                .collection("messages")
                .orderBy("timestamp")
                .addSnapshotListener((QuerySnapshot value, FirebaseFirestoreException error) -> {
                    if (error != null) {
                        Toast.makeText(ChatActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value != null) {
                        for (DocumentChange dc : value.getDocumentChanges()) {
                            if (dc.getType() == DocumentChange.Type.ADDED) {
                                Message message = dc.getDocument().toObject(Message.class);
                                messageList.add(message);
                                chatAdapter.setMessages(messageList);
                                recyclerViewChat.scrollToPosition(messageList.size() - 1);
                            }
                        }
                    }
                });
    }
}
