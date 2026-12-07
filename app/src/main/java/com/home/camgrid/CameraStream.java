package com.home.camgrid;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import org.videolan.libvlc.LibVLC;
import org.videolan.libvlc.Media;
import org.videolan.libvlc.MediaPlayer;
import org.videolan.libvlc.util.VLCVideoLayout;

import java.util.ArrayList;

/** One camera playing in one view, reconnecting automatically if the stream drops. */
final class CameraStream {
    private static final int RETRY_MS = 3000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final LibVLC libVLC;
    private final MediaPlayer player;
    private final boolean audio;
    private String url;
    private boolean released;

    private final Runnable retry = new Runnable() {
        @Override public void run() {
            if (released) return;
            player.stop();
            start();
        }
    };

    static ArrayList<String> vlcOptions() {
        ArrayList<String> o = new ArrayList<>();
        o.add("--rtsp-tcp");              // steadier over WiFi / internet than UDP
        o.add("--network-caching=600");   // small buffer = low delay
        o.add("--no-stats");
        return o;
    }

    CameraStream(LibVLC libVLC, VLCVideoLayout layout, String url, boolean audio) {
        this.libVLC = libVLC;
        this.url = url;
        this.audio = audio;
        player = new MediaPlayer(libVLC);
        player.attachViews(layout, null, false, false);
        player.setEventListener(new MediaPlayer.EventListener() {
            @Override public void onEvent(MediaPlayer.Event event) {
                if (event.type == MediaPlayer.Event.EncounteredError
                        || event.type == MediaPlayer.Event.EndReached) {
                    handler.removeCallbacks(retry);
                    handler.postDelayed(retry, RETRY_MS);
                }
            }
        });
    }

    void start() {
        if (released) return;
        Media media = new Media(libVLC, Uri.parse(url));
        media.setHWDecoderEnabled(true, false);
        media.addOption(":network-caching=600");
        media.addOption(":rtsp-tcp");
        if (!audio) media.addOption(":no-audio");
        player.setMedia(media);
        media.release();
        player.play();
    }

    void switchTo(String newUrl) {
        url = newUrl;
        handler.removeCallbacks(retry);
        player.stop();
        start();
    }

    void release() {
        released = true;
        handler.removeCallbacksAndMessages(null);
        player.setEventListener((MediaPlayer.EventListener) null);
        player.stop();
        player.detachViews();
        player.release();
    }
}
