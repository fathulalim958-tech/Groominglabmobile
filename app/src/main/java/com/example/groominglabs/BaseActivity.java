package com.example.groominglabs;

import android.content.Intent;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

public abstract class BaseActivity extends AppCompatActivity {

    @Override
    public void setContentView(int layoutResID) {
        super.setContentView(layoutResID);
        View content = findViewById(android.R.id.content);
        if (content instanceof android.view.ViewGroup
                && ((android.view.ViewGroup) content).getChildCount() > 0) {
            View screen = ((android.view.ViewGroup) content).getChildAt(0);
            if (layoutResID != R.layout.activity_main
                    && layoutResID != R.layout.activity_splash
                    && layoutResID != R.layout.activity_dashboard_user
                    && layoutResID != R.layout.activity_booking) {
                screen.setBackgroundColor(getColor(R.color.bg_light));
            }
            UIHelper.applyAppSkin(screen);
        }
    }

    @Override
    public void startActivity(Intent intent) {
        super.startActivity(intent);
        overridePendingTransition(R.anim.activity_slide_in, R.anim.activity_fade_out);
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.activity_fade_in, R.anim.activity_slide_out);
    }
}
