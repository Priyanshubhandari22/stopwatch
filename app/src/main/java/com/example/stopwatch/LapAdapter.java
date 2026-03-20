package com.example.stopwatch;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class LapAdapter extends RecyclerView.Adapter<LapAdapter.LapViewHolder> {

    private List<String> lapTimes;

    public LapAdapter(List<String> lapTimes) {
        this.lapTimes = lapTimes;
    }

    @NonNull
    @Override
    public LapViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lap, parent, false);
        return new LapViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LapViewHolder holder, int position) {
        holder.tvLapTime.setText(lapTimes.get(position));
    }

    @Override
    public int getItemCount() {
        return lapTimes.size();
    }

    static class LapViewHolder extends RecyclerView.ViewHolder {
        TextView tvLapTime;

        LapViewHolder(@NonNull View itemView) {
            super(itemView);
            tvLapTime = itemView.findViewById(R.id.tvLapTime);
        }
    }
}