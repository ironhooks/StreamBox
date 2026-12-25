package com.streambox.player;

import android.app.Activity;
import android.os.Bundle;
import android.view.*;
import android.widget.Toast;
import androidx.media3.common.*;
import androidx.media3.datasource.*;
import androidx.media3.exoplayer.*;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.ui.PlayerView;

public class PlayerActivity extends Activity {
    private PlayerView view;
    private ExoPlayer player;
    private long position;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        view = new PlayerView(this);
        view.setKeepScreenOn(true);
        view.setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS);
        setContentView(view);
        if (state != null) position = state.getLong("pos");
    }

    @Override protected void onStart() {
        super.onStart();
        DefaultHttpDataSource.Factory http = new DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true);
        // small start buffer for fast playback start
        DefaultLoadControl load = new DefaultLoadControl.Builder()
            .setBufferDurationsMs(15000, 30000, 1000, 2000).build();
        player = new ExoPlayer.Builder(this)
            .setMediaSourceFactory(new DefaultMediaSourceFactory(new DefaultDataSource.Factory(this, http)))
            .setLoadControl(load).build();
        player.addListener(new Player.Listener() {
            @Override public void onPlayerError(PlaybackException e) {
                Toast.makeText(PlayerActivity.this, "চালানো যাচ্ছে না: " + e.getErrorCodeName(), Toast.LENGTH_LONG).show();
            }
        });
        view.setPlayer(player);
        player.setMediaItem(MediaItem.fromUri(getIntent().getData()), position);
        player.prepare();
        player.play();
    }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        return view.dispatchKeyEvent(e) || super.dispatchKeyEvent(e);
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putLong("pos", player != null ? player.getCurrentPosition() : position);
    }

    @Override protected void onStop() {
        super.onStop();
        position = player.getCurrentPosition();
        player.release();
        player = null;
    }
}
