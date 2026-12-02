package com.example.groominglabs;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class LaporanAdminActivity extends BaseActivity {

    TextView tvTotalSemua, tvRincianDivisi;
    LinearLayout llRiwayat;
    Button btnKembali;
    DBConfig dbConfig;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_laporan_admin);

        dbConfig = new DBConfig(this);
        tvTotalSemua = findViewById(R.id.tvTotalOmzetSemua);
        tvRincianDivisi = findViewById(R.id.tvRincianDivisi);
        llRiwayat = findViewById(R.id.llRiwayatLaporan);
        btnKembali = findViewById(R.id.btnKembaliLaporan);

        btnKembali.setOnClickListener(v -> finish());
        muatLaporan();
    }

    private void muatLaporan() {
        SQLiteDatabase db = dbConfig.getReadableDatabase();

        int omzetBarber = ambilSumKategori(db, "Barber");
        int omzetMua = ambilSumKategori(db, "MUA");
        int totalSemua = omzetBarber + omzetMua;

        tvTotalSemua.setText("Rp " + UIHelper.formatRupiah(totalSemua));
        tvRincianDivisi.setText("✂️  Barbershop: Rp " + UIHelper.formatRupiah(omzetBarber) +
                "\n💄  MUA Studio: Rp " + UIHelper.formatRupiah(omzetMua));

        llRiwayat.removeAllViews();
        Cursor c = db.rawQuery("SELECT kode_booking, nama_pelanggan, kategori, nama_paket, tanggal, total_bayar " +
                "FROM tb_booking WHERE status='Selesai' ORDER BY id_booking DESC", null);

        if (c.getCount() == 0) {
            llRiwayat.addView(UIHelper.buatKartuKosong(this, "Belum ada transaksi berstatus Selesai."));
        }

        while (c.moveToNext()) {
            String kode = c.getString(0);
            String pelanggan = c.getString(1);
            String kat = c.getString(2);
            String paket = c.getString(3);
            String tgl = c.getString(4);
            int nominal = c.getInt(5);

            CardView card = new CardView(this);
            card.setRadius(28f);
            card.setCardElevation(4f);
            card.setCardBackgroundColor(Color.WHITE);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, 18);
            card.setLayoutParams(lp);

            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(34, 28, 34, 28);

            LinearLayout rowTop = new LinearLayout(this);
            rowTop.setOrientation(LinearLayout.HORIZONTAL);
            rowTop.setGravity(Gravity.CENTER_VERTICAL);

            TextView tvNama = new TextView(this);
            tvNama.setText(pelanggan + "  (" + kode + ")");
            tvNama.setTextColor(Color.parseColor("#0F294A"));
            tvNama.setTextSize(15);
            tvNama.setTypeface(null, Typeface.BOLD);
            tvNama.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            rowTop.addView(tvNama);

            TextView tvKat = new TextView(this);
            tvKat.setText(kat);
            tvKat.setTextSize(11);
            tvKat.setTypeface(null, Typeface.BOLD);
            tvKat.setPadding(20, 6, 20, 6);
            if ("Barber".equals(kat)) {
                tvKat.setBackground(UIHelper.buatPillBg("#E0F2FE", 40f));
                tvKat.setTextColor(Color.parseColor("#0369A1"));
            } else {
                tvKat.setBackground(UIHelper.buatPillBg("#FCE7F3", 40f));
                tvKat.setTextColor(Color.parseColor("#BE185D"));
            }
            rowTop.addView(tvKat);
            box.addView(rowTop);

            TextView tvPaket = new TextView(this);
            tvPaket.setText("✨  " + paket + "\n📅  " + tgl);
            tvPaket.setTextColor(Color.parseColor("#475569"));
            tvPaket.setTextSize(13);
            tvPaket.setLineSpacing(6f, 1f);
            tvPaket.setPadding(0, 10, 0, 12);
            box.addView(tvPaket);

            View divider = new View(this);
            divider.setBackgroundColor(Color.parseColor("#E2E8F0"));
            LinearLayout.LayoutParams lpDiv = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 2);
            lpDiv.setMargins(0, 0, 0, 12);
            divider.setLayoutParams(lpDiv);
            box.addView(divider);

            TextView tvNominal = new TextView(this);
            tvNominal.setText("Nominal Masuk: Rp " + UIHelper.formatRupiah(nominal));
            tvNominal.setTextColor(Color.parseColor("#16A34A"));
            tvNominal.setTextSize(14);
            tvNominal.setTypeface(null, Typeface.BOLD);
            box.addView(tvNominal);

            card.addView(box);
            llRiwayat.addView(card);
        }
        c.close();
        UIHelper.applyAppSkin(llRiwayat);
    }

    private int ambilSumKategori(SQLiteDatabase db, String kategori) {
        Cursor c = db.rawQuery("SELECT SUM(total_bayar) FROM tb_booking WHERE status='Selesai' AND kategori=?",
                new String[]{kategori});
        int hasil = 0;
        if (c.moveToFirst() && !c.isNull(0)) {
            hasil = c.getInt(0);
        }
        c.close();
        return hasil;
    }
}
