package com.example.newsapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.newsapp.model.Video;
import java.util.List;

public class PlaylistAdapter extends RecyclerView.Adapter<PlaylistAdapter.VH> {

    public interface OnVideoClickListener  { void onPlay(Video video); }
    public interface OnDeleteClickListener { void onDelete(Video video, int position); }

    private final List<Video>            videos;
    private final OnVideoClickListener   playListener;
    private final OnDeleteClickListener  deleteListener;

    public PlaylistAdapter(List<Video> videos,
                           OnVideoClickListener play,
                           OnDeleteClickListener delete) {
        this.videos         = videos;
        this.playListener   = play;
        this.deleteListener = delete;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_video, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Video video = videos.get(position);
        holder.tvUrl.setText(video.url);
        holder.itemView.setOnClickListener(v -> playListener.onPlay(video));
        holder.btnDelete.setOnClickListener(v -> deleteListener.onDelete(video, position));
    }

    @Override
    public int getItemCount() { return videos.size(); }

    public void removeAt(int position) {
        videos.remove(position);
        notifyItemRemoved(position);
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvUrl;
        Button   btnDelete;

        VH(View itemView) {
            super(itemView);
            tvUrl     = itemView.findViewById(R.id.tv_video_url);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}