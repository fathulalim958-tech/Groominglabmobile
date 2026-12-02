package com.example.groominglabs;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import java.util.Locale;

public class UIHelper {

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
        cardKosong.setCardElevation(2f);
        cardKosong.setCardBackgroundColor(Color.WHITE);

        TextView kosong = new TextView(context);
        kosong.setText(pesan);
        kosong.setTextColor(Color.parseColor("#64748B"));
        kosong.setGravity(Gravity.CENTER);
        kosong.setPadding(32, 42, 32, 42);
        cardKosong.addView(kosong);
        return cardKosong;
    }
}
