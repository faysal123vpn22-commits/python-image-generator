package com.faisal.githubsearch;

import android.app.Activity;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class Main extends Activity {
    EditText etQuery;
    Button btnSearch;
    LinearLayout resultsContainer;
    ScrollView scrollView;
    ArrayList<String> results = new ArrayList<>();
    private Activity activity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        activity = this;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 20, 20, 20);

        TextView title = new TextView(this);
        title.setText("بحث في GitHub عن وكلاء ذكاء اصطناعي");
        title.setTextSize(20);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(title);

        etQuery = new EditText(this);
        etQuery.setHint("أكتب كلمة بحث (مثال: AI agent)");
        root.addView(etQuery);

        btnSearch = new Button(this);
        btnSearch.setText("بحث");
        root.addView(btnSearch);

        scrollView = new ScrollView(this);
        resultsContainer = new LinearLayout(this);
        resultsContainer.setOrientation(LinearLayout.VERTICAL);
        scrollView.addView(resultsContainer);
        root.addView(scrollView);

        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String q = etQuery.getText().toString().trim();
                if (!q.isEmpty()) {
                    results.clear();
                    resultsContainer.removeAllViews();
                    new GitHubSearchTask(activity).execute("https://api.github.com/search/repositories?q=" + q + "&per_page=10");
                } else {
                    Toast.makeText(activity, "أكتب كلمة بحث", Toast.LENGTH_SHORT).show();
                }
            }
        });

        setContentView(root);
    }

    private class GitHubSearchTask extends AsyncTask<String, Void, String> {
        private final Activity ctx;

        GitHubSearchTask(Activity activity) {
            this.ctx = activity;
        }

        @Override
        protected String doInBackground(String... urls) {
            try {
                URL url = new URL(urls[0]);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Accept", "application/vnd.github.v3+json");
                conn.setRequestProperty("User-Agent", "FaisalAndroidApp");
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(15000);

                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    sb.append(line);
                }
                in.close();
                conn.disconnect();
                return sb.toString();
            } catch (Exception e) {
                return "ERROR: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String json) {
            if (json.startsWith("ERROR")) {
                Toast.makeText(ctx, json, Toast.LENGTH_LONG).show();
                return;
            }
            try {
                JSONObject root = new JSONObject(json);
                JSONArray items = root.getJSONArray("items");
                for (int i = 0; i < items.length(); i++) {
                    JSONObject item = items.getJSONObject(i);
                    String name = item.getString("full_name");
                    String desc = item.optString("description", "لا يوجد وصف");
                    int stars = item.getInt("stargazers_count");
                    String lang = item.optString("language", "غير محدد");
                    String text = name + "\n" + desc + "\n⭐ " + stars + " | " + lang;
                    results.add(text);

                    TextView tv = new TextView(ctx);
                    tv.setText(text);
                    tv.setTextSize(16);
                    tv.setPadding(0, 8, 0, 8);
                    resultsContainer.addView(tv);
                }
                if (results.isEmpty()) {
                    Toast.makeText(ctx, "لا توجد نتائج", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(ctx, "خطأ في التحليل: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }
}