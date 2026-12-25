package com.streambox.player;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.view.View;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private EditText input;
    private ArrayAdapter<String> history;
    private SharedPreferences prefs;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("app", MODE_PRIVATE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 32, 32, 32);

        input = new EditText(this);
        input.setHint("ভিডিও বা স্ট্রিম লিংক দিন");
        input.setSingleLine(true);
        root.addView(input);

        LinearLayout row = new LinearLayout(this);
        button(row, "▶ চালান", v -> play());
        button(row, "⬇ ডাউনলোড", v -> download());
        button(row, "পেস্ট", v -> paste());
        root.addView(row);

        ListView list = new ListView(this);
        history = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        for (String s : prefs.getString("history", "").split("\\n"))
            if (!s.isEmpty()) history.add(s);
        list.setAdapter(history);
        list.setOnItemClickListener((p, v, i, id) -> { input.setText(history.getItem(i)); play(); });
        root.addView(list);
        setContentView(root);

        Uri data = getIntent().getData();
        if (state == null && data != null) { input.setText(data.toString()); play(); }
    }

    private void button(LinearLayout row, String text, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(text);
        b.setOnClickListener(click);
        row.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
    }

    private String link() {
        String s = input.getText().toString().trim();
        if (s.matches("(?i)^(https?|rtsp|content|file)://.+")) return s;
        Toast.makeText(this, "সঠিক লিংক দিন (http, https বা rtsp)", Toast.LENGTH_SHORT).show();
        return null;
    }

    private void play() {
        String url = link();
        if (url == null) return;
        history.remove(url);
        history.insert(url, 0);
        while (history.getCount() > 20) history.remove(history.getItem(20));
        StringBuilder all = new StringBuilder();
        for (int i = 0; i < history.getCount(); i++) all.append(history.getItem(i)).append('\n');
        prefs.edit().putString("history", all.toString()).apply();
        Intent intent = new Intent(this, PlayerActivity.class).setData(Uri.parse(url));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(intent);
    }

    private void paste() {
        ClipboardManager c = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        ClipData d = c.getPrimaryClip();
        if (d != null && d.getItemCount() > 0) input.setText(d.getItemAt(0).coerceToText(this));
    }

    private void download() {
        String url = link();
        if (url == null) return;
        Uri uri = Uri.parse(url);
        String path = String.valueOf(uri.getPath()).toLowerCase(Locale.ROOT);
        if (!url.toLowerCase(Locale.ROOT).startsWith("http") || path.endsWith(".m3u8") || path.endsWith(".mpd")) {
            Toast.makeText(this, "এটি স্ট্রিম লিংক, ডাউনলোডের জন্য ডাইরেক্ট ফাইল লিংক দিন", Toast.LENGTH_LONG).show();
            return;
        }
        if (Build.VERSION.SDK_INT >= 23 && Build.VERSION.SDK_INT < 29
                && checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE) != 0) {
            requestPermissions(new String[]{android.Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
            return;
        }
        try {
            String name = android.webkit.URLUtil.guessFileName(url, null, null);
            DownloadManager.Request r = new DownloadManager.Request(uri)
                .setTitle(name)
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name);
            ((DownloadManager) getSystemService(DOWNLOAD_SERVICE)).enqueue(r);
            Toast.makeText(this, "ডাউনলোড শুরু: " + name, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "ডাউনলোড করা গেল না", Toast.LENGTH_SHORT).show();
        }
    }
}
