package com.bhavani.voxa;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_SENT = 1;
    private static final int VIEW_TYPE_RECEIVED = 2;

    private List<Message> messages = new ArrayList<>();
    private Context context;
    private String currentUser = "user";  // 🔹 user → sent, ngo/police → received

    public ChatAdapter(Context context) {
        this.context = context;
    }

    public void setMessages(List<Message> messages) {
        this.messages = messages;
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        Message msg = messages.get(position);
        if (msg.getSender().equals(currentUser)) {
            return VIEW_TYPE_SENT;
        } else {
            return VIEW_TYPE_RECEIVED;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_SENT) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_message_send, parent, false);
            return new SentViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.item_message_received, parent, false);
            return new ReceivedViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Message msg = messages.get(position);

        String time = "";
        if (msg.getTimestamp() != null) {
            Date date = msg.getTimestamp().toDate();
            time = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(date);
        }

        if (holder instanceof SentViewHolder) {
            ((SentViewHolder) holder).textMessage.setText(msg.getText());
            ((SentViewHolder) holder).textTime.setText(time);
        } else if (holder instanceof ReceivedViewHolder) {
            ((ReceivedViewHolder) holder).textSender.setText(msg.getSender());
            ((ReceivedViewHolder) holder).textMessage.setText(msg.getText());
            ((ReceivedViewHolder) holder).textTime.setText(time);
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    // ✅ Sent ViewHolder
    static class SentViewHolder extends RecyclerView.ViewHolder {
        TextView textMessage, textTime;
        SentViewHolder(@NonNull View itemView) {
            super(itemView);
            textMessage = itemView.findViewById(R.id.textMessage);
            textTime = itemView.findViewById(R.id.textTime);
        }
    }

    // ✅ Received ViewHolder
    static class ReceivedViewHolder extends RecyclerView.ViewHolder {
        TextView textSender, textMessage, textTime;
        ReceivedViewHolder(@NonNull View itemView) {
            super(itemView);
            textSender = itemView.findViewById(R.id.textSender);
            textMessage = itemView.findViewById(R.id.textMessage);
            textTime = itemView.findViewById(R.id.textTime);
        }
    }
}
