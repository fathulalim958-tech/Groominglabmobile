package com.example.groominglabs;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class DashboardAdminActivity extends AppCompatActivity {

    TextView tvHalo, tvStatOmzet, tvStatLayanan, tvStatPengguna;
    Button btnLogout;
    CardView btnLayanan, btnPengguna, btnJadwal, btnLaporan;
    DBConfig dbConfig;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard_admin);

        dbConfig = new DBConfig(this);
        tvHalo = findViewById(R.id.tvHaloAdmin);
        tvStatOmzet = findViewById(R.id.tvStatOmzetAdmin);
        tvStatLayanan = findViewById(R.id.tvStatLayananAdmin);
        tvStatPengguna = findViewById(R.id.tvStatPenggunaAdmin);
        btnLogout = findViewById(R.id.btnLogoutAdmin);

        btnLayanan = findViewById(R.id.btnAdminLayanan);
        btnPengguna = findViewById(R.id.btnAdminPengguna);
        btnJadwal = findViewById(R.id.btnAdminJadwal);
        btnLaporan = findViewById(R.id.btnAdminLaporan);

        String nama = getIntent().getStringExtra("NAMA_USER");
        if (nama != null) tvHalo.setText("Admin: " + nama);

        btnLayanan.setOnClickListener(v -> startActivity(new Intent(this, KelolaLayananActivity.class)));
        btnPengguna.setOnClickListener(v -> startActivity(new Intent(this, KelolaPenggunaActivity.class)));
        btnJadwal.setOnClickListener(v -> startActivity(new Intent(this, KelolaJadwalActivity.class)));
        btnLaporan.setOnClickListener(v -> startActivity(new Intent(this, LaporanAdminActivity.class)));

        btnLogout.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        muatRingkasan();
    }

    private void muatRingkasan() {
        SQLiteDatabase db = dbConfig.getReadableDatabase();

        Cursor cOmzet = db.rawQuery("SELECT SUM(total_bayar) FROM tb_booking WHERE status='Selesai'", null);
        int totalOmzet = (cOmzet.moveToFirst() && !cOmzet.isNull(0)) ? cOmzet.getInt(0) : 0;
        cOmzet.close();

        Cursor cLayanan = db.rawQuery("SELECT COUNT(*) FROM tb_layanan", null);
        int jmlLayanan = cLayanan.moveToFirst() ? cLayanan.getInt(0) : 0;
        cLayanan.close();

        Cursor cPengguna = db.rawQuery("SELECT COUNT(*) FROM tb_pengguna", null);
        int jmlPengguna = cPengguna.moveToFirst() ? cPengguna.getInt(0) : 0;
        cPengguna.close();

        tvStatOmzet.setText("Rp " + UIHelper.formatRupiah(totalOmzet));
        tvStatLayanan.setText("📦 Layanan: " + jmlLayanan + " paket");
        tvStatPengguna.setText("👥 Akun: " + jmlPengguna + " user");
    }
}
