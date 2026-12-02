package com.example.groominglabs;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class WalkInActivity extends BaseActivity {

    EditText etNama;
    RadioGroup rgKategori;
    LinearLayout llLayanan;
    TextView tvTotal;
    Button btnSimpan, btnBatal;

    DBConfig dbConfig;
    String kategoriTerpilih = "Barber";
    int totalBayar = 0;

    ArrayList<CheckBox> listCb = new ArrayList<>();
    ArrayList<String> listNama = new ArrayList<>();
    ArrayList<Integer> listHarga = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_walk_in);

        dbConfig = new DBConfig(this);
        etNama = findViewById(R.id.etNamaWalkIn);
        rgKategori = findViewById(R.id.rgKategoriWalkIn);
        llLayanan = findViewById(R.id.llLayananWalkIn);
        tvTotal = findViewById(R.id.tvTotalWalkIn);
        btnSimpan = findViewById(R.id.btnSimpanWalkIn);
        btnBatal = findViewById(R.id.btnBatalWalkIn);

        muatPaket("Barber");

        rgKategori.setOnCheckedChangeListener((group, checkedId) -> {
            kategoriTerpilih = (checkedId == R.id.rbMuaWalkIn) ? "MUA" : "Barber";
            muatPaket(kategoriTerpilih);
        });

        btnSimpan.setOnClickListener(v -> simpanWalkIn());
        btnBatal.setOnClickListener(v -> finish());
    }

    private void muatPaket(String kategori) {
        llLayanan.removeAllViews();
        listCb.clear();
        listNama.clear();
        listHarga.clear();
        totalBayar = 0;
        tvTotal.setText("Total Tagihan: Rp 0");

        SQLiteDatabase db = dbConfig.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT nama_paket, harga FROM tb_layanan WHERE kategori=? AND status_aktif=1",
                new String[]{kategori});
        while (c.moveToNext()) {
            String nama = c.getString(0);
            int harga = c.getInt(1);

            CheckBox cb = new CheckBox(this);
            cb.setText(nama + " — Rp " + UIHelper.formatRupiah(harga));
            cb.setPadding(8, 12, 8, 12);
            cb.setOnCheckedChangeListener((buttonView, isChecked) -> hitungTotal());

            llLayanan.addView(cb);
            listCb.add(cb);
            listNama.add(nama);
            listHarga.add(harga);
        }
        c.close();
        UIHelper.applyAppSkin(llLayanan);
    }

    private void hitungTotal() {
        totalBayar = 0;
        for (int i = 0; i < listCb.size(); i++) {
            if (listCb.get(i).isChecked()) {
                totalBayar += listHarga.get(i);
            }
        }
        tvTotal.setText("Total Tagihan: Rp " + UIHelper.formatRupiah(totalBayar));
    }

    private void simpanWalkIn() {
        String nama = etNama.getText().toString().trim();
        if (nama.isEmpty()) {
            Toast.makeText(this, "Nama pelanggan wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder paket = new StringBuilder();
        for (int i = 0; i < listCb.size(); i++) {
            if (listCb.get(i).isChecked()) {
                if (paket.length() > 0) paket.append(", ");
                paket.append(listNama.get(i));
            }
        }
        if (paket.length() == 0) {
            Toast.makeText(this, "Pilih minimal satu layanan!", Toast.LENGTH_SHORT).show();
            return;
        }

        String tglHariIni = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String jamSekarang = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());

        SQLiteDatabase db = dbConfig.getWritableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM tb_booking WHERE kategori=? AND tanggal=?",
                new String[]{kategoriTerpilih, tglHariIni});
        int urutan = 1;
        if (c.moveToFirst()) urutan = c.getInt(0) + 1;
        c.close();

        String prefix = kategoriTerpilih.equals("MUA") ? "M" : "B";
        String noAntrian = String.format(Locale.getDefault(), "%s-%03d", prefix, urutan);
        String kodeBooking = "WI-" + (System.currentTimeMillis() % 100000);

        db.execSQL("INSERT INTO tb_booking (kode_booking, no_antrian, nama_pelanggan, kategori, nama_paket, tanggal, jam, catatan, total_bayar, status) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, 'Walk-In', ?, 'Menunggu')",
                new Object[]{kodeBooking, noAntrian, nama, kategoriTerpilih, paket.toString(), tglHariIni, jamSekarang, totalBayar});

        Toast.makeText(this, "Walk-In ditambahkan! Antrean: " + noAntrian, Toast.LENGTH_LONG).show();
        finish();
    }
}
