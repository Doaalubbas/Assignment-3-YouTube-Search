package com.example.assignment2;

public class Video {

    private String videoId;
    private String title;
    private String description;
    private String channelTitle;
    private String publishTime;
    private String thumbnailUrl;

    public Video(String videoId, String title, String description,
                 String channelTitle, String publishTime, String thumbnailUrl) {

        this.videoId = videoId;
        this.title = title;
        this.description = description;
        this.channelTitle = channelTitle;
        this.publishTime = publishTime;
        this.thumbnailUrl = thumbnailUrl;
    }

    public String getVideoId() {
        return videoId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getChannelTitle() {
        return channelTitle;
    }

    public String getPublishTime() {
        return publishTime;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public String getVideoUrl() {
        return "https://www.youtube.com/watch?v=" + videoId;
    }
}
