package com.example.assignment2;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.assignment2.databinding.ItemVideoBinding;
import com.google.android.material.snackbar.Snackbar;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class VideoListAdapter extends RecyclerView.Adapter<VideoListAdapter.ViewHolder> {

    private static List<Video> videoList = new ArrayList<>();
    private static List<Video> originalList = new ArrayList<>();

    public VideoListAdapter(List<Video> list) {
        originalList.clear();
        originalList.addAll(list);

        videoList.clear();
        videoList.addAll(list);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemVideoBinding binding = ItemVideoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Video video = videoList.get(position);

        holder.binding.videoTitle.setText(video.getTitle());
        holder.binding.channelTitle.setText(video.getChannelTitle());
        holder.binding.publishTime.setText(video.getPublishTime());
        holder.binding.videoDescription.setText(video.getDescription());

        Glide.with(holder.itemView.getContext())
                .load(video.getThumbnailUrl())
                .into(holder.binding.videoThumbnail);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(video.getVideoUrl()));
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return videoList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ItemVideoBinding binding;

        public ViewHolder(ItemVideoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    public static void sortByTitle() {
        Collections.sort(videoList, (a, b) ->
                a.getTitle().compareToIgnoreCase(b.getTitle()));
        notifyChanges();
    }

    public static void sortByChannel() {
        Collections.sort(videoList, (a, b) ->
                a.getChannelTitle().compareToIgnoreCase(b.getChannelTitle()));
        notifyChanges();
    }

    public static void sortByDate() {
        Collections.sort(videoList, (a, b) ->
                b.getPublishTime().compareTo(a.getPublishTime()));
        notifyChanges();
    }

    public static void filterByHours(int hours) {
        long now = System.currentTimeMillis();
        long limit = now - (hours * 60L * 60L * 1000L);

        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));

        videoList.clear();

        for (Video v : originalList) {
            try {
                long publishMillis = format.parse(v.getPublishTime()).getTime();
                if (publishMillis >= limit) {
                    videoList.add(v);
                }
            } catch (Exception ignored) {}
        }

        notifyChanges();

        if (videoList.isEmpty() && !originalList.isEmpty()) {
            Snackbar.make(MainActivity.mainBinding.searchButton,
                    "No videos in this period!", Snackbar.LENGTH_SHORT).show();
        }
    }

    public static void resetList() {
        videoList.clear();
        videoList.addAll(originalList);
        notifyChanges();
    }

    private static void notifyChanges() {
        if (MainActivity.mainBinding.recyclerView.getAdapter() != null) {
            MainActivity.mainBinding.recyclerView.getAdapter().notifyDataSetChanged();
        }
    }
}
