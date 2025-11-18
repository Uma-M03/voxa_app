package com.bhavani.voxa;

import android.content.Context;
import android.media.MediaPlayer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class VoiceReportAdapter extends RecyclerView.Adapter<VoiceReportAdapter.VoiceViewHolder> {

    private List<RecordActivity.VoiceReport> voiceReports;
    private Context context;

    public VoiceReportAdapter(Context context, List<RecordActivity.VoiceReport> voiceReports) {
        this.context = context;
        this.voiceReports = voiceReports;
    }

    @NonNull
    @Override
    public VoiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_voice_report, parent, false);
        return new VoiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VoiceViewHolder holder, int position) {
        RecordActivity.VoiceReport report = voiceReports.get(position);

        if (report.timestamp != null) {
            String time = new SimpleDateFormat("hh:mm a", Locale.getDefault())
                    .format(report.timestamp.toDate());
            holder.txtVoiceTime.setText("Recorded at: " + time);
        }

        holder.btnPlayVoice.setOnClickListener(v -> {
            if (report.audioUrl != null && !report.audioUrl.isEmpty()) {
                playAudio(report.audioUrl);
            } else {
                Toast.makeText(context, "No audio found!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return voiceReports.size();
    }

    static class VoiceViewHolder extends RecyclerView.ViewHolder {
        TextView txtVoiceTime;
        Button btnPlayVoice;

        VoiceViewHolder(@NonNull View itemView) {
            super(itemView);
            txtVoiceTime = itemView.findViewById(R.id.txtVoiceTime);
            btnPlayVoice = itemView.findViewById(R.id.btnPlayVoice);
        }
    }

    private void playAudio(String url) {
        try {
            MediaPlayer mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(url);
            mediaPlayer.prepare();
            mediaPlayer.start();

            Toast.makeText(context, "Playing audio...", Toast.LENGTH_SHORT).show();

            mediaPlayer.setOnCompletionListener(mp -> {
                mp.release();
                Toast.makeText(context, "Playback finished", Toast.LENGTH_SHORT).show();
            });
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(context, "Play failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
