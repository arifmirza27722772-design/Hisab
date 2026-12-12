package com.hisab.personal;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class AlarmActivity extends Activity {
    private TextView tv(String t, int sp, boolean bold) {
        TextView v = new TextView(this);
        v.setText(t);
        v.setTextSize(sp);
        v.setTextColor(Color.WHITE);
        v.setGravity(Gravity.CENTER);
        if (bold) v.setTypeface(null, android.graphics.Typeface.BOLD);
        v.setPadding(0, 16, 0, 16);
        return v;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
                | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        final String title = getIntent().getStringExtra("title") == null ? "রিমাইন্ডার" : getIntent().getStringExtra("title");
        final String body = getIntent().getStringExtra("body") == null ? "" : getIntent().getStringExtra("body");
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);
        l.setPadding(48, 48, 48, 48);
        l.setBackgroundColor(Color.parseColor("#1e1b4b"));
        l.addView(tv("⏰", 64, false));
        l.addView(tv(title, 26, true));
        l.addView(tv(body, 18, false));
        Button stop = new Button(this);
        stop.setText("বন্ধ করুন");
        stop.setTextSize(20);
        stop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopAlarm();
                finish();
            }
        });
        Button sn = new Button(this);
        sn.setText("১০ মিনিট পরে মনে করান");
        sn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlarmStore.snooze(AlarmActivity.this, title, body);
                stopAlarm();
                finish();
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 40, 0, 0);
        l.addView(stop, lp);
        l.addView(sn, lp);
        setContentView(l);
    }

    private void stopAlarm() {
        Intent s = new Intent(this, AlarmService.class);
        s.setAction("STOP");
        startService(s);
    }

    @Override
    public void onBackPressed() {
    }
}
