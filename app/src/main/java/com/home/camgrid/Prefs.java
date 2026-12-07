package com.home.camgrid;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;

/** Stores the NVR settings on the box (never in the GitHub code) and builds the RTSP links. */
final class Prefs {
    static final int CAMERAS = 4;
    static final String DEFAULT_PATH = "/unicast/c{ch}/s{st}/live";

    private Prefs() {}

    static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("settings", Context.MODE_PRIVATE);
    }

    static boolean isConfigured(Context c) {
        return sp(c).getString("host", "").trim().length() > 0;
    }

    static boolean hdFullscreen(Context c) {
        return sp(c).getBoolean("hd", true);
    }

    /**
     * @param channel camera number 1..4
     * @param main    true = main stream (s0, HD), false = sub stream (s1, light)
     */
    static String url(Context c, int channel, boolean main) {
        SharedPreferences p = sp(c);
        String host = p.getString("host", "").trim();
        String port = p.getString("port", "554").trim();
        if (port.isEmpty()) port = "554";
        String user = p.getString("user", "admin").trim();
        String pass = p.getString("pass", "");
        String path = p.getString("path", DEFAULT_PATH).trim();
        if (path.isEmpty()) path = DEFAULT_PATH;
        if (!path.startsWith("/")) path = "/" + path;

        path = path.replace("{ch}", String.valueOf(channel))
                   .replace("{st}", main ? "0" : "1");

        // Uri.encode turns special characters such as @ # : into %40 %23 %3A automatically
        String auth = user.isEmpty() ? "" : Uri.encode(user) + ":" + Uri.encode(pass) + "@";
        return "rtsp://" + auth + host + ":" + port + path;
    }
}
