package com.yukinagato.fptetris;

import android.app.Activity;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.view.View;

public class MainActivity extends Activity {
    private MediaPlayer mMediaPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        setContentView(R.layout.title_screen);

        int resID = getResources().getIdentifier("title", "raw", getPackageName());

        mMediaPlayer = MediaPlayer.create(this, resID);
        mMediaPlayer.start();

        ImageButton btnStart = findViewById(R.id.btn_start);
        ImageButton btnRank = findViewById(R.id.btn_rank);

        btnStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Replace with your action (e.g., start game activity)
                mMediaPlayer.stop();
                Intent intent = new Intent(MainActivity.this,GameActivity.class);
                startActivity(intent);
            }
        });

        btnRank.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mMediaPlayer.stop();
                Intent intent = new Intent(MainActivity.this,RankActivity.class);
                startActivity(intent);
            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        //full terminate game
        int pid = android.os.Process.myPid();
        android.os.Process.killProcess(pid);
    }
}
