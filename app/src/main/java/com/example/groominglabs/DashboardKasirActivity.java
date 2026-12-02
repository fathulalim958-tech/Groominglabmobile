package com.example.groominglabs;

import android.content.Intent;
import android.content.res.ColorStateList;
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
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class DashboardKasirActivity extends BaseActivity {

    TextView tvHalo, tvRingkasan;
    Button btnLogout, btnWalkIn, btnSemua, btnBarber, btnMua;
    LinearLayout llDaftarAntrean;
    DBConfig dbConfig;
    String filterKategori = "SEMUA";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard_kasir);

        dbConfig = new DBConfig(this);
        tvHalo = findViewById(R.id.tvHaloKasir);
        tvRingkasan = findViewById(R.id.tvRingkasanKasir);
        btnLogout = findViewById(R.id.btnLogoutKasir);
        btnWalkIn = findViewById(R.id.btnTambahWalkIn);
        btnSemua = findViewById(R.id.btnFilterSemua);
        btnBarber = findViewById(R.id.btnFilterBarber);
        btnMua = findViewById(R.id.btnFilterMua);
        llDaftarAntrean = findViewById(R.id.llDaftarAntreanKasir);

        String nama = getIntent().getStringExtra("NAMA_USER");
        if (nama != null) tvHalo.setText("Kasir: " + nama);

        btnWalkIn.setOnClickListener(v -> startActivity(new Intent(this, WalkInActivity.class)));

        btnSemua.setOnClickListener(v -> {
            filterKategori = "SEMUA";
            sorotFilterAktif(btnSemua);
            muatAntrean();
        });
        btnBarber.setOnClickListener(v -> {
            filterKategori = "Barber";
            sorotFilterAktif(btnBarber);
            muatAntrean();
        });
        btnMua.setOnClickListener(v -> {
            filterKategori = "MUA";
            sorotFilterAktif(btnMua);
            muatAntrean();
        });

        btnLogout.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        sorotFilterAktif(btnSemua);
    }

    @Override
    protected void onResume() {
        super.onResume();
        muatAntrean();
    }

    private void sorotFilterAktif(Button tombolAktif) {
        Button[] semuaFilter = {btnSemua, btnBarber, btnMua};
        for (Button b : semuaFilter) {
            if (b == tombolAktif) {
                b.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#0F294A")));
                b.setTextColor(Color.WHITE);
                b.setTypeface(null, Typeface.BOLD);
            } else {
                b.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E2E8F0")));
                b.setTextColor(Color.parseColor("#475569"));
                b.setTypeface(null, Typeface.NORMAL);
            }
        }
    }

    private void muatAntrean() {
        llDaftarAntrean.removeAllViews();
        SQLiteDatabase db = dbConfig.getReadableDatabase();

        Cursor cAktif = db.rawQuery("SELECT COUNT(*) FROM tb_booking WHERE status IN ('Menunggu', 'Sedang Dilayani')", null);
        int jmlAktif = cAktif.moveToFirst() ? cAktif.getInt(0) : 0;
        cAktif.close();

        Cursor cSelesai = db.rawQuery("SELECT COUNT(*) FROM tb_booking WHERE status='Selesai'", null);
        int jmlSelesai = cSelesai.moveToFirst() ? cSelesai.getInt(0) : 0;
        cSelesai.close();

        tvRingkasan.setText("Antrean Aktif: " + jmlAktif + "  •  Total Selesai: " + jmlSelesai);

        Cursor c;
        if (filterKategori.equals("SEMUA")) {
            c = db.rawQuery("SELECT id_booking, kode_booking, no_antrian, nama_pelanggan, kategori, nama_paket, tanggal, jam, total_bayar, status " +
                    "FROM tb_booking WHERE status IN ('Menunggu', 'Sedang Dilayani') ORDER BY id_booking ASC", null);
        } else {
            c = db.rawQuery("SELECT id_booking, kode_booking, no_antrian, nama_pelanggan, kategori, nama_paket, tanggal, jam, total_bayar, status " +
                    "FROM tb_booking WHERE status IN ('Menunggu', 'Sedang Dilayani') AND kategori=? ORDER BY id_booking ASC", new String[]{filterKategori});
        }

        if (c.getCount() == 0) {
            llDaftarAntrean.addView(UIHelper.buatKartuKosong(this, "Belum ada antrean aktif saat ini."));
        }

        while (c.moveToNext()) {
            int idBooking = c.getInt(0);
            String kode = c.getString(1);
            String antrian = c.getString(2);
            String pelanggan = c.getString(3);
            String kat = c.getString(4);
            String paket = c.getString(5);
            String tgl = c.getString(6);
            String jam = c.getString(7);
            int total = c.getInt(8);
            String status = c.getString(9);

            CardView card = new CardView(this);
            card.setRadius(32f);
            card.setCardElevation(6f);
            card.setCardBackgroundColor(Color.WHITE);
            LinearLayout.LayoutParams lpCard = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lpCard.setMargins(0, 0, 0, 24);
            card.setLayoutParams(lpCard);

            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(36, 32, 36, 32);

            // Baris Atas: Nomor Antrean + Kategori (kiri) & Pill Status (kanan)
            LinearLayout rowHeader = new LinearLayout(this);
            rowHeader.setOrientation(LinearLayout.HORIZONTAL);
            rowHeader.setGravity(Gravity.CENTER_VERTICAL);

            TextView tvAntrian = new TextView(this);
            tvAntrian.setText(antrian + "  •  " + kat);
            tvAntrian.setTextColor(Color.parseColor("#0F294A"));
            tvAntrian.setTextSize(18);
            tvAntrian.setTypeface(null, Typeface.BOLD);
            tvAntrian.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            rowHeader.addView(tvAntrian);

            TextView tvStatusBadge = new TextView(this);
            tvStatusBadge.setText(status);
            tvStatusBadge.setTextSize(11);
            tvStatusBadge.setTypeface(null, Typeface.BOLD);
            tvStatusBadge.setPadding(24, 10, 24, 10);
            if ("Menunggu".equals(status)) {
                tvStatusBadge.setBackground(UIHelper.buatPillBg("#FEF3C7", 40f));
                tvStatusBadge.setTextColor(Color.parseColor("#B45309"));
            } else {
                tvStatusBadge.setBackground(UIHelper.buatPillBg("#E0F2FE", 40f));
                tvStatusBadge.setTextColor(Color.parseColor("#0369A1"));
            }
            rowHeader.addView(tvStatusBadge);
            box.addView(rowHeader);

            // Nama Pelanggan & Kode Booking
            TextView tvNama = new TextView(this);
            tvNama.setText(pelanggan + "  (" + kode + ")");
            tvNama.setTextColor(Color.parseColor("#1E293B"));
            tvNama.setTextSize(15);
            tvNama.setTypeface(null, Typeface.BOLD);
            tvNama.setPadding(0, 14, 0, 14);
            box.addView(tvNama);

            // Garis Pemisah Tipis
            View divider = new View(this);
            divider.setBackgroundColor(Color.parseColor("#E2E8F0"));
            LinearLayout.LayoutParams lpDiv = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 2);
            lpDiv.setMargins(0, 0, 0, 16);
            divider.setLayoutParams(lpDiv);
            box.addView(divider);

            // Detail Jadwal, Layanan, dan Total
            TextView tvDetail = new TextView(this);
            tvDetail.setText("🕒  " + tgl + " • " + jam + "\n✨  " + paket);
            tvDetail.setTextColor(Color.parseColor("#475569"));
            tvDetail.setTextSize(13);
            tvDetail.setLineSpacing(8f, 1f);
            box.addView(tvDetail);

            TextView tvHarga = new TextView(this);
            tvHarga.setText("Total Tagihan: Rp " + UIHelper.formatRupiah(total));
            tvHarga.setTextColor(Color.parseColor("#0F294A"));
            tvHarga.setTextSize(14);
            tvHarga.setTypeface(null, Typeface.BOLD);
            tvHarga.setPadding(0, 14, 0, 20);
            box.addView(tvHarga);

            // Baris Tombol Aksi
            LinearLayout rowAksi = new LinearLayout(this);
            rowAksi.setOrientation(LinearLayout.HORIZONTAL);

            if ("Menunggu".equals(status)) {
                Button btnLayani = buatTombolAksi("Layani Sekarang", "#0284C7", true);
                btnLayani.setOnClickListener(v -> ubahStatus(idBooking, "Sedang Dilayani"));
                rowAksi.addView(btnLayani);
            } else if ("Sedang Dilayani".equals(status)) {
                Button btnSelesai = buatTombolAksi("Tandai Selesai", "#16A34A", true);
                btnSelesai.setOnClickListener(v -> ubahStatus(idBooking, "Selesai"));
                rowAksi.addView(btnSelesai);
            }

            Button btnBatal = buatTombolAksi("Batal", "#EF4444", false);
            btnBatal.setOnClickListener(v -> ubahStatus(idBooking, "Dibatalkan"));
            rowAksi.addView(btnBatal);

            box.addView(rowAksi);
            card.addView(box);
            llDaftarAntrean.addView(card);
        }
        c.close();
        UIHelper.applyAppSkin(llDaftarAntrean);
    }

    private Button buatTombolAksi(String teks, String warnaHex, boolean tombolUtama) {
        Button btn = new Button(this);
        btn.setText(teks);
        btn.setAllCaps(false);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(13);
        btn.setTypeface(null, Typeface.BOLD);
        btn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(warnaHex)));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, tombolUtama ? 1.6f : 1f);
        if (tombolUtama) {
            lp.setMargins(0, 0, 14, 0);
        }
        btn.setLayoutParams(lp);
        return btn;
    }

    private void ubahStatus(int idBooking, String statusBaru) {
        SQLiteDatabase db = dbConfig.getWritableDatabase();
        db.execSQL("UPDATE tb_booking SET status=? WHERE id_booking=?", new Object[]{statusBaru, idBooking});
        Toast.makeText(this, "Status diubah menjadi: " + statusBaru, Toast.LENGTH_SHORT).show();
        muatAntrean();
    }
}
