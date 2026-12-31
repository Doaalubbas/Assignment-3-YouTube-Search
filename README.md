# Assignment 2: YouTube Video Search App

Android app written in Java. The user types a search word and the app shows YouTube videos in a RecyclerView.

## Features

- Search with the button or the keyboard search key
- Thumbnail, title, channel, publish time and description for each video
- Tap a video to open it in YouTube
- ProgressBar while the data is loading
- Messages for empty input, no internet, no results and a missing or invalid API key
- Sort by title, publish time or channel
- Filter by upload date: last 24 hours, last week or last month

## Tools

- YouTube Data API v3
- OkHttp
- AsyncTask
- Glide
- View Binding

## Setup

1. Clone the project and open it in Android Studio.
2. Open `local.properties` in the project root (create it if it is missing) and add:

   ```
   YOUTUBE_API_KEY=your_key_here
   ```

3. Sync Gradle and run the app on a phone or emulator with Android 7.0 or newer.

`local.properties` is in `.gitignore`, so the API key is not uploaded to GitHub.
