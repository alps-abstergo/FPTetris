package com.yukinagato.fptetris;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.view.View;
import android.widget.TextView;

public class BlockScreenActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        setContentView(R.layout.block_screen);

        //set text
        TextView textView = findViewById(R.id.content_text);

        //get score append to string
        String content_str = getResources().getString(getIntent().getIntExtra("CONTEXT_STRING_ID", R.string.pass_level));
        //append score (format as %d)
        content_str = String.format(content_str, getIntent().getIntExtra("RESULT_SCORE", 0));
        textView.setText(content_str);

        Button yes_button = findViewById(R.id.ok_button);
        Button no_button = findViewById(R.id.cancel_button);

        yes_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                EditText editText = findViewById(R.id.name_edit_text);
                String name = editText.getText().toString();
                Intent intent=new Intent();
                intent.putExtra("RESULT_STRING", name);
                setResult(RESULT_OK, intent);
                finish();
            }
        });

        no_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent();
                setResult(RESULT_CANCELED, intent);
                finish();
            }
        });
    }
}
