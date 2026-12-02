package com.example.groominglabs;

import android.content.res.ColorStateList;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class KelolaLayananActivity extends BaseActivity {

    ScrollView svLayanan;
    CardView cardForm;
    TextView tvJudulForm;
    RadioGroup rgKategori;
    RadioButton rbBarber, rbMua;
    EditText etNamaPaket, etHarga, etDurasi;
    Button btnBukaForm, btnSimpan, btnBatalEdit, btnKembali;
    LinearLayout llDaftarLayanan;

    DBConfig dbConfig;
    int idEdit = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kelola_layanan);

        dbConfig = new DBConfig(this);
        svLayanan = findViewById(R.id.svLayananAdmin);
        cardForm = findViewById(R.id.cardFormLayanan);
        btnBukaForm = findViewById(R.id.btnBukaFormLayanan);
        tvJudulForm = findViewById(R.id.tvJudulFormLayanan);
        rgKategori = findViewById(R.id.rgKategoriAdmin);
        rbBarber = findViewById(R.id.rbBarberAdmin);
        rbMua = findViewById(R.id.rbMuaAdmin);
        etNamaPaket = findViewById(R.id.etNamaPaketAdmin);
        etHarga = findViewById(R.id.etHargaAdmin);
        etDurasi = findViewById(R.id.etDurasiAdmin);
        btnSimpan = findViewById(R.id.btnSimpanLayanan);
        btnBatalEdit = findViewById(R.id.btnBatalEditLayanan);
        btnKembali = findViewById(R.id.btnKembaliLayanan);
        llDaftarLayanan = findViewById(R.id.llDaftarLayananAdmin);

        muatDaftarLayanan();

        btnBukaForm.setOnClickListener(v -> {
            resetForm();
            tampilkanForm(true);
        });

        btnSimpan.setOnClickListener(v -> simpanData());
        btnBatalEdit.setOnClickListener(v -> {
            resetForm();
            tampilkanForm(false);
        });
        btnKembali.setOnClickListener(v -> finish());
    }

    private void tampilkanForm(boolean tampil) {
        cardForm.setVisibility(tampil ? View.VISIBLE : View.GONE);
        btnBukaForm.setVisibility(tampil ? View.GONE : View.VISIBLE);
    }

    private void simpanData() {
        String kategori = rbMua.isChecked() ? "MUA" : "Barber";
        String nama = etNamaPaket.getText().toString().trim();
        String strHarga = etHarga.getText().toString().trim();
        String strDurasi = etDurasi.getText().toString().trim();

        if (nama.isEmpty() || strHarga.isEmpty() || strDurasi.isEmpty()) {
            Toast.makeText(this, "Lengkapi nama paket, harga, dan durasi!", Toast.LENGTH_SHORT).show();
            return;
        }

        int harga = Integer.parseInt(strHarga);
        int durasi = Integer.parseInt(strDurasi);
        SQLiteDatabase db = dbConfig.getWritableDatabase();

        if (idEdit == -1) {
            db.execSQL("INSERT INTO tb_layanan (kategori, nama_paket, harga, durasi_menit, status_aktif) VALUES (?, ?, ?, ?, 1)",
                    new Object[]{kategori, nama, harga, durasi});
            Toast.makeText(this, "Paket layanan ditambahkan!", Toast.LENGTH_SHORT).show();
        } else {
            db.execSQL("UPDATE tb_layanan SET kategori=?, nama_paket=?, harga=?, durasi_menit=? WHERE id_layanan=?",
                    new Object[]{kategori, nama, harga, durasi, idEdit});
            Toast.makeText(this, "Paket layanan diperbarui!", Toast.LENGTH_SHORT).show();
        }

        resetForm();
        tampilkanForm(false);
        muatDaftarLayanan();
    }

    private void resetForm() {
        idEdit = -1;
        tvJudulForm.setText("Tambah Paket Layanan Baru");
        btnSimpan.setText("Simpan Layanan");
        rbBarber.setChecked(true);
        etNamaPaket.setText("");
        etHarga.setText("");
        etDurasi.setText("");
    }

    private void muatDaftarLayanan() {
        llDaftarLayanan.removeAllViews();
        SQLiteDatabase db = dbConfig.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id_layanan, kategori, nama_paket, harga, durasi_menit FROM tb_layanan ORDER BY kategori ASC, id_layanan DESC", null);

        while (c.moveToNext()) {
            int id = c.getInt(0);
            String kat = c.getString(1);
            String nama = c.getString(2);
            int harga = c.getInt(3);
            int durasi = c.getInt(4);

            CardView card = new CardView(this);
            card.setRadius(30f);
            card.setCardElevation(5f);
            card.setCardBackgroundColor(Color.WHITE);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, 20);
            card.setLayoutParams(lp);

            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(36, 30, 36, 30);

            LinearLayout rowTop = new LinearLayout(this);
            rowTop.setOrientation(LinearLayout.HORIZONTAL);
            rowTop.setGravity(Gravity.CENTER_VERTICAL);

            TextView tvNama = new TextView(this);
            tvNama.setText(nama);
            tvNama.setTextColor(Color.parseColor("#0F294A"));
            tvNama.setTextSize(16);
            tvNama.setTypeface(null, Typeface.BOLD);
            tvNama.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            rowTop.addView(tvNama);

            TextView tvBadge = new TextView(this);
            tvBadge.setText(kat);
            tvBadge.setTextSize(11);
            tvBadge.setTypeface(null, Typeface.BOLD);
            tvBadge.setPadding(22, 8, 22, 8);
            if ("Barber".equals(kat)) {
                tvBadge.setBackground(UIHelper.buatPillBg("#E0F2FE", 40f));
                tvBadge.setTextColor(Color.parseColor("#0369A1"));
            } else {
                tvBadge.setBackground(UIHelper.buatPillBg("#FCE7F3", 40f));
                tvBadge.setTextColor(Color.parseColor("#BE185D"));
            }
            rowTop.addView(tvBadge);
            box.addView(rowTop);

            TextView tvDetail = new TextView(this);
            tvDetail.setText("Rp " + UIHelper.formatRupiah(harga) + "  •  ⏱ " + durasi + " menit");
            tvDetail.setTextColor(Color.parseColor("#475569"));
            tvDetail.setTextSize(13);
            tvDetail.setPadding(0, 10, 0, 18);
            box.addView(tvDetail);

            LinearLayout rowBtn = new LinearLayout(this);
            rowBtn.setOrientation(LinearLayout.HORIZONTAL);

            Button btnEdit = new Button(this);
            btnEdit.setText("Edit");
            btnEdit.setAllCaps(false);
            btnEdit.setTextColor(Color.parseColor("#0F294A"));
            btnEdit.setTypeface(null, Typeface.BOLD);
            btnEdit.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F59E0B")));
            LinearLayout.LayoutParams lpEdit = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            lpEdit.setMargins(0, 0, 12, 0);
            btnEdit.setLayoutParams(lpEdit);
            btnEdit.setOnClickListener(v -> {
                idEdit = id;
                tvJudulForm.setText("Edit Paket Layanan");
                btnSimpan.setText("Update Layanan");
                if ("MUA".equals(kat)) rbMua.setChecked(true);
                else rbBarber.setChecked(true);
                etNamaPaket.setText(nama);
                etHarga.setText(String.valueOf(harga));
                etDurasi.setText(String.valueOf(durasi));
                tampilkanForm(true);
                svLayanan.smoothScrollTo(0, 0);
            });
            rowBtn.addView(btnEdit);

            Button btnHapus = new Button(this);
            btnHapus.setText("Hapus");
            btnHapus.setAllCaps(false);
            btnHapus.setTextColor(Color.WHITE);
            btnHapus.setTypeface(null, Typeface.BOLD);
            btnHapus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#EF4444")));
            btnHapus.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            btnHapus.setOnClickListener(v -> {
                SQLiteDatabase dbW = dbConfig.getWritableDatabase();
                dbW.execSQL("DELETE FROM tb_layanan WHERE id_layanan=?", new Object[]{id});
                Toast.makeText(this, "Layanan dihapus!", Toast.LENGTH_SHORT).show();
                muatDaftarLayanan();
            });
            rowBtn.addView(btnHapus);

            box.addView(rowBtn);
            card.addView(box);
            llDaftarLayanan.addView(card);
        }
        c.close();
        UIHelper.applyAppSkin(llDaftarLayanan);
    }
}
