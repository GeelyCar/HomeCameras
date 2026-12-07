package com.home.camgrid;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.videolan.libvlc.LibVLC;
import org.videolan.libvlc.util.VLCVideoLayout;

/** One camera full screen. Left/Right = previous/next camera, Back = grid. */
public class FullscreenActivity extends Activity {
    static final String EXTRA_CHANNEL = "channel";

    private VLCVideoLayout video;
    private TextView label;
    private LibVLC libVLC;
    private CameraStream stream;
    private int channel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        channel = getIntent().getIntExtra(EXTRA_CHANNEL, 1);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        video = new VLCVideoLayout(this);
        root.addView(video, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        label = new TextView(this);
        label.setTextColor(Color.WHITE);
        label.setTextSize(16);
        label.setBackgroundColor(0x88000000);
        int p = Math.round(8 * getResources().getDisplayMetrics().density);
        label.setPadding(p, p / 2, p, p / 2);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.START);
        lp.setMargins(p * 2, p * 2, 0, 0);
        root.addView(label, lp);

        setContentView(root);
        updateLabel();
    }

    private void updateLabel() {
        label.setText("Camera " + channel + "   ◀ ▶ switch");
    }

    private String currentUrl() {
        return Prefs.url(this, channel, Prefs.hdFullscreen(this));
    }

    @Override
    protected void onStart() {
        super.onStart();
        libVLC = new LibVLC(this, CameraStream.vlcOptions());
        stream = new CameraStream(libVLC, video, currentUrl(), true);
        stream.start();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (stream != null) {
            stream.release();
            stream = null;
        }
        if (libVLC != null) {
            libVLC.release();
            libVLC = null;
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT || keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
            int step = keyCode == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : -1;
            channel = ((channel - 1 + step + Prefs.CAMERAS) % Prefs.CAMERAS) + 1;
            updateLabel();
            if (stream != null) stream.switchTo(currentUrl());
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}
