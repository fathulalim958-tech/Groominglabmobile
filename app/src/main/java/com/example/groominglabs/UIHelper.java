package com.example.groominglabs;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import java.util.Locale;

public class UIHelper {

    public static void applyAppSkin(View root) {
        if (root == null) return;
        if (root instanceof EditText) {
            EditText input = (EditText) root;
            if (!"keep_bg".equals(input.getTag())) {
                if (input.getBackground() == null) {
                    input.setBackgroundResource(R.drawable.bg_input_surface);
                }
                input.setTextColor(input.getContext().getColor(R.color.text_dark));
                input.setHintTextColor(input.getContext().getColor(R.color.text_hint));
            }
        } else if (root instanceof Button) {
            ((Button) root).setAllCaps(false);
        } else if (root instanceof CardView) {
            CardView card = (CardView) root;
            if (card.getRadius() <= 0f) {
                card.setRadius(dp(card, 18));
            }
        }

        applyTouchToView(root);
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyAppSkin(group.getChildAt(i));
            }
        }
    }

    private static int dp(View view, int value) {
        return Math.round(value * view.getResources().getDisplayMetrics().density);
    }

    private static void applyTouchToView(View view) {
        if (!view.isClickable() || !view.isEnabled()) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && view.getForeground() == null) {
            TypedArray typedArray = view.getContext().obtainStyledAttributes(
                    new int[]{android.R.attr.selectableItemBackground});
            view.setForeground(typedArray.getDrawable(0));
            typedArray.recycle();
        }

        view.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    animateScale(v, 0.97f);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    animateScale(v, 1f);
                    break;
            }
            return false;
        });
    }

    private static void animateScale(View view, float scale) {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, "scaleX", scale);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, "scaleY", scale);
        scaleX.setDuration(110);
        scaleY.setDuration(110);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(scaleX, scaleY);
        animatorSet.start();
    }

    public static String formatRupiah(int nominal) {
        return String.format(Locale.US, "%,d", nominal).replace(',', '.');
    }

    public static GradientDrawable buatPillBg(String warnaHex, float radius) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(warnaHex));
        bg.setCornerRadius(radius);
        return bg;
    }

    public static GradientDrawable buatBoxOutline(String bgHex, String strokeHex, float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(Color.parseColor(bgHex));
        d.setStroke(2, Color.parseColor(strokeHex));
        d.setCornerRadius(radius);
        return d;
    }

    public static CardView buatKartuKosong(Context context, String pesan) {
        CardView cardKosong = new CardView(context);
        cardKosong.setRadius(28f);
        cardKosong.setCardElevation(3f);
        cardKosong.setCardBackgroundColor(Color.WHITE);

        TextView kosong = new TextView(context);
        kosong.setText(pesan);
        kosong.setTextColor(Color.parseColor("#64748B"));
        kosong.setGravity(Gravity.CENTER);
        kosong.setPadding(36, 48, 36, 48);
        cardKosong.addView(kosong);
        return cardKosong;
    }
}
