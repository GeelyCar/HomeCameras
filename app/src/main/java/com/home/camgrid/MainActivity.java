package com.home.camgrid;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.videolan.libvlc.LibVLC;
import org.videolan.libvlc.util.VLCVideoLayout;

/** 2x2 grid of the 4 cameras (sub stream). OK = full screen, hold OK or Menu = settings. */
public class MainActivity extends Activity {
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private final FrameLayout[] tiles = new FrameLayout[Prefs.CAMERAS];
    private final VLCVideoLayout[] videos = new VLCVideoLayout[Prefs.CAMERAS];
    private final CameraStream[] streams = new CameraStream[Prefs.CAMERAS];
    private LibVLC libVLC;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);

        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        for (int row = 0; row < 2; row++) {
            LinearLayout line = new LinearLayout(this);
            line.setOrientation(LinearLayout.HORIZONTAL);
            for (int col = 0; col < 2; col++) {
                int i = row * 2 + col;
                line.addView(makeTile(i), new LinearLayout.LayoutParams(0, MATCH, 1f));
            }
            grid.addView(line, new LinearLayout.LayoutParams(MATCH, 0, 1f));
        }
        root.addView(grid, new FrameLayout.LayoutParams(MATCH, MATCH));

        TextView hint = new TextView(this);
        hint.setText("OK = full screen   •   Hold OK or Menu = settings");
        hint.setTextColor(0xAAFFFFFF);
        hint.setTextSize(12);
        hint.setBackgroundColor(0x66000000);
        hint.setPadding(dp(10), dp(3), dp(10), dp(3));
        root.addView(hint, new FrameLayout.LayoutParams(WRAP, WRAP,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));

        setContentView(root);
        tiles[0].requestFocus();

        if (!Prefs.isConfigured(this)) openSettings();
    }

    private View makeTile(final int i) {
        FrameLayout tile = new FrameLayout(this);
        tile.setBackgroundResource(R.drawable.tile_bg);
        int pad = dp(4);
        tile.setPadding(pad, pad, pad, pad);
        tile.setFocusable(true);
        tile.setClickable(true);
        tile.setLongClickable(true);

        videos[i] = new VLCVideoLayout(this);
        tile.addView(videos[i], new FrameLayout.LayoutParams(MATCH, MATCH));

        TextView label = new TextView(this);
        label.setText("Camera " + (i + 1));
        label.setTextColor(Color.WHITE);
        label.setTextSize(14);
        label.setBackgroundColor(0x88000000);
        label.setPadding(dp(8), dp(2), dp(8), dp(2));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.TOP | Gravity.START);
        lp.setMargins(pad, pad, 0, 0);
        tile.addView(label, lp);

        tile.setOnClickListener(v -> {
            Intent it = new Intent(this, FullscreenActivity.class);
            it.putExtra(FullscreenActivity.EXTRA_CHANNEL, i + 1);
            startActivity(it);
        });
        tile.setOnLongClickListener(v -> {
            openSettings();
            return true;
        });

        tiles[i] = tile;
        return tile;
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (!Prefs.isConfigured(this)) return;
        libVLC = new LibVLC(this, CameraStream.vlcOptions());
        for (int i = 0; i < Prefs.CAMERAS; i++) {
            streams[i] = new CameraStream(libVLC, videos[i], Prefs.url(this, i + 1, false), false);
            streams[i].start();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        for (int i = 0; i < Prefs.CAMERAS; i++) {
            if (streams[i] != null) {
                streams[i].release();
                streams[i] = null;
            }
        }
        if (libVLC != null) {
            libVLC.release();
            libVLC = null;
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_MENU || keyCode == KeyEvent.KEYCODE_SETTINGS) {
            openSettings();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void openSettings() {
        startActivity(new Intent(this, SettingsActivity.class));
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
