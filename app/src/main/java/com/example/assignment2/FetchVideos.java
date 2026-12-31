package com.example.assignment2;

import android.os.AsyncTask;
import android.text.Html;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class FetchVideos extends AsyncTask<String, Void, String> {

    private final String BASE_URL = "https://www.googleapis.com/youtube/v3/search?";
    private final String API_KEY = BuildConfig.API_KEY;

    OkHttpClient client = new OkHttpClient();

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        MainActivity.mainBinding.progressBar.setVisibility(View.VISIBLE);
    }

    @Override
    protected String doInBackground(String... strings) {

        HttpUrl.Builder builder = HttpUrl.parse(BASE_URL).newBuilder();
        builder.addQueryParameter("part", "snippet")
                .addQueryParameter("type", "video")
                .addQueryParameter("q", strings[0])
                .addQueryParameter("maxResults", "25")
                .addQueryParameter("key", API_KEY);

        String url = builder.build().toString();

        Request request = new Request.Builder()
                .url(url)
                .build();

        try (Response response = client.newCall(request).execute()) {
            return response.body().string();
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    protected void onPostExecute(String string) {
        super.onPostExecute(string);

        MainActivity.mainBinding.progressBar.setVisibility(View.INVISIBLE);

        if (string == null) {
            Snackbar.make(MainActivity.mainBinding.searchButton,
                    "Network Error!", Snackbar.LENGTH_SHORT).show();
            return;
        }

        try {
            JSONObject jsonObject = new JSONObject(string);

            if (jsonObject.has("error")) {
                Snackbar.make(MainActivity.mainBinding.searchButton,
                        getErrorMessage(jsonObject.getJSONObject("error")),
                        Snackbar.LENGTH_LONG).show();
                return;
            }

            if (!jsonObject.has("items")) {
                Snackbar.make(MainActivity.mainBinding.searchButton,
                        "No Results Found!", Snackbar.LENGTH_SHORT).show();
                return;
            }

            JSONArray itemsArray = jsonObject.getJSONArray("items");
            List<Video> videoList = new ArrayList<>();

            for (int i = 0; i < itemsArray.length(); i++) {
                JSONObject item = itemsArray.getJSONObject(i);

                String videoId = item.getJSONObject("id").getString("videoId");
                JSONObject snippet = item.getJSONObject("snippet");

                String title = clean(snippet.getString("title"));
                String description = clean(snippet.getString("description"));
                String channelTitle = clean(snippet.getString("channelTitle"));
                String publishTime = snippet.getString("publishedAt");

                String thumbnail = snippet.getJSONObject("thumbnails")
                        .getJSONObject("high")
                        .getString("url");

                videoList.add(new Video(videoId, title, description,
                        channelTitle, publishTime, thumbnail));
            }

            if (videoList.isEmpty()) {
                Snackbar.make(MainActivity.mainBinding.searchButton,
                        "No Results Found!", Snackbar.LENGTH_SHORT).show();
                return;
            }

            VideoListAdapter adapter = new VideoListAdapter(videoList);
            MainActivity.mainBinding.recyclerView.setLayoutManager(
                    new LinearLayoutManager(MainActivity.mainBinding.getRoot().getContext())
            );
            MainActivity.mainBinding.recyclerView.setAdapter(adapter);

        } catch (Exception e) {
            Snackbar.make(MainActivity.mainBinding.searchButton,
                    "Error Parsing Data!", Snackbar.LENGTH_SHORT).show();
        }
    }

    private String getErrorMessage(JSONObject error) {
        String message = error.optString("message");
        int code = error.optInt("code");

        if (message.contains("API key") || message.contains("API Key")) {
            return "Invalid API Key!";
        }
        if (code == 403 || code == 429) {
            return "Access denied or daily quota finished!";
        }
        return "Something went wrong, try again!";
    }

    private String clean(String text) {
        return Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY).toString();
    }
}
