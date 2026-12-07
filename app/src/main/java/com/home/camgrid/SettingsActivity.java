package com.home.camgrid;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Simple settings screen, usable with the TV remote or the Google TV phone app keyboard. */
public class SettingsActivity extends Activity {
    private EditText host, port, user, pass, path;
    private CheckBox hd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences p = Prefs.sp(this);

        ScrollView scroll = new ScrollView(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(32);
        col.setPadding(pad * 2, pad, pad * 2, pad);
        scroll.addView(col);

        TextView title = new TextView(this);
        title.setText("Camera settings");
        title.setTextSize(24);
        col.addView(title);

        host = field(col, "NVR address (home IP like 192.168.1.100, or public IP / DDNS name)",
                p.getString("host", ""), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        port = field(col, "RTSP port (usually 554)",
                p.getString("port", "554"), InputType.TYPE_CLASS_NUMBER);
        user = field(col, "Username",
                p.getString("user", "admin"), InputType.TYPE_CLASS_TEXT);
        pass = field(col, "Password",
                p.getString("pass", ""), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        path = field(col, "Stream path (advanced: {ch} = camera number, {st} = 0 main / 1 sub)",
                p.getString("path", Prefs.DEFAULT_PATH), InputType.TYPE_CLASS_TEXT);

        hd = new CheckBox(this);
        hd.setText("Full screen uses HD main stream (untick if full screen freezes)");
        hd.setChecked(p.getBoolean("hd", true));
        col.addView(hd);

        Button save = new Button(this);
        save.setText("Save");
        save.setOnClickListener(v -> {
            p.edit()
                    .putString("host", host.getText().toString().trim())
                    .putString("port", port.getText().toString().trim())
                    .putString("user", user.getText().toString().trim())
                    .putString("pass", pass.getText().toString())
                    .putString("path", path.getText().toString().trim())
                    .putBoolean("hd", hd.isChecked())
                    .apply();
            finish();
        });
        col.addView(save);

        setContentView(scroll);
        host.requestFocus();
    }

    private EditText field(LinearLayout col, String labelText, String value, int inputType) {
        TextView label = new TextView(this);
        label.setText(labelText);
        label.setPadding(0, dp(16), 0, dp(4));
        col.addView(label);

        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setInputType(inputType);
        e.setText(value);
        col.addView(e);
        return e;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
