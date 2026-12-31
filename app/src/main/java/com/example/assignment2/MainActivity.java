package com.example.assignment2;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;

import com.example.assignment2.databinding.ActivityMainBinding;
import com.google.android.material.snackbar.Snackbar;

public class MainActivity extends AppCompatActivity {

    public static ActivityMainBinding mainBinding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mainBinding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(mainBinding.getRoot());

        mainBinding.searchButton.setEnabled(false);
        textWatcher(mainBinding.editText, mainBinding.searchButton);

        mainBinding.searchButton.setOnClickListener(view -> startSearch());

        mainBinding.editText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                    actionId == EditorInfo.IME_ACTION_DONE ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                            && event.getAction() == KeyEvent.ACTION_DOWN)) {

                startSearch();
                return true;
            }
            return false;
        });

        mainBinding.menuButton.setOnClickListener(v -> {
            androidx.appcompat.widget.PopupMenu popup =
                    new androidx.appcompat.widget.PopupMenu(this, v);
            popup.getMenuInflater().inflate(R.menu.menu_sort_filter, popup.getMenu());

            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.show_all) {
                    VideoListAdapter.resetList();
                    return true;
                } else if (id == R.id.sort_title) {
                    VideoListAdapter.sortByTitle();
                    return true;
                } else if (id == R.id.sort_date) {
                    VideoListAdapter.sortByDate();
                    return true;
                } else if (id == R.id.sort_channel) {
                    VideoListAdapter.sortByChannel();
                    return true;
                } else if (id == R.id.filter_24h) {
                    VideoListAdapter.filterByHours(24);
                    return true;
                } else if (id == R.id.filter_week) {
                    VideoListAdapter.filterByHours(24 * 7);
                    return true;
                } else if (id == R.id.filter_month) {
                    VideoListAdapter.filterByHours(24 * 30);
                    return true;
                }
                return false;
            });

            popup.show();
        });
    }

    private void startSearch() {
        if (mainBinding.progressBar.getVisibility() == View.VISIBLE) {
            return;
        }

        hideKeyboard();
        String query = mainBinding.editText.getText().toString().trim();

        if (query.isEmpty()) {
            Snackbar.make(mainBinding.searchButton,
                    "Enter a search term!", Snackbar.LENGTH_SHORT).show();
            return;
        }

        if (BuildConfig.API_KEY.isEmpty()) {
            Snackbar.make(mainBinding.searchButton,
                    "API Key is missing!", Snackbar.LENGTH_SHORT).show();
            return;
        }

        if (!isNetworkConnected()) {
            Snackbar.make(mainBinding.searchButton,
                    "Check Network Connection!", Snackbar.LENGTH_SHORT).show();
            return;
        }

        new FetchVideos().execute(query);
    }

    private void hideKeyboard() {
        InputMethodManager manager = (InputMethodManager)
                getSystemService(Context.INPUT_METHOD_SERVICE);
        manager.hideSoftInputFromWindow(mainBinding.editText.getWindowToken(), 0);
    }

    public boolean isNetworkConnected() {
        ConnectivityManager connMgr = (ConnectivityManager)
                getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo networkInfo = null;
        if (connMgr != null) {
            networkInfo = connMgr.getActiveNetworkInfo();
        }
        return networkInfo != null && networkInfo.isConnected();
    }

    public static void textWatcher(EditText editText, Button button) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int i, int i1, int i2) {

            }
            @Override public void afterTextChanged(Editable s) {

            }

            @Override
            public void onTextChanged(CharSequence s, int i, int i1, int i2) {
                button.setEnabled(s.toString().trim().length() > 0);
            }
        });
    }
}
