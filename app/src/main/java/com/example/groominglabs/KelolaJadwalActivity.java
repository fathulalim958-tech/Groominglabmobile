package com.example.groominglabs;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class KelolaJadwalActivity extends BaseActivity {

    Button btnSimpanJadwal, btnKembali;
    Button btnBukaFormLibur, btnPilihTglLibur, btnTambahLibur, btnBatalLibur;
    CardView cardFormLibur;
    EditText etKuotaPerJam, etKetLibur;
    LinearLayout llJadwalMingguan, llDaftarLibur;

    DBConfig dbConfig;
    String tglLiburTerpilih = "";

    ArrayList<Integer> listHariIndex = new ArrayList<>();
    ArrayList<TextView> listTvBuka = new ArrayList<>();
    ArrayList<TextView> listTvTutup = new ArrayList<>();
    ArrayList<CheckBox> listCbTutup = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kelola_jadwal);

        dbConfig = new DBConfig(this);
        btnSimpanJadwal = findViewById(R.id.btnSimpanJadwal);
        btnKembali = findViewById(R.id.btnKembaliJadwal);
        etKuotaPerJam = findViewById(R.id.etKuotaPerJam);
        llJadwalMingguan = findViewById(R.id.llJadwalMingguan);

        cardFormLibur = findViewById(R.id.cardFormLibur);
        btnBukaFormLibur = findViewById(R.id.btnBukaFormLibur);
        btnPilihTglLibur = findViewById(R.id.btnPilihTglLibur);
        btnTambahLibur = findViewById(R.id.btnTambahLibur);
        btnBatalLibur = findViewById(R.id.btnBatalLibur);
        etKetLibur = findViewById(R.id.etKetLibur);
        llDaftarLibur = findViewById(R.id.llDaftarLibur);

        btnSimpanJadwal.setOnClickListener(v -> simpanJadwalMingguan());

        btnBukaFormLibur.setOnClickListener(v -> {
            cardFormLibur.setVisibility(View.VISIBLE);
            btnBukaFormLibur.setVisibility(View.GONE);
        });

        btnBatalLibur.setOnClickListener(v -> {
            cardFormLibur.setVisibility(View.GONE);
            btnBukaFormLibur.setVisibility(View.VISIBLE);
        });

        btnPilihTglLibur.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                tglLiburTerpilih = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                btnPilihTglLibur.setText("Tanggal: " + tglLiburTerpilih);
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnTambahLibur.setOnClickListener(v -> tambahHariLibur());
        btnKembali.setOnClickListener(v -> finish());

        muatJadwalMingguan();
        muatHariLibur();
    }

    private void muatJadwalMingguan() {
        llJadwalMingguan.removeAllViews();
        listHariIndex.clear();
        listTvBuka.clear();
        listTvTutup.clear();
        listCbTutup.clear();

        SQLiteDatabase db = dbConfig.getReadableDatabase();

        // Muat nilai Kuota/Jam saat ini
        Cursor cKuota = db.rawQuery("SELECT kuota_per_jam FROM tb_jadwal WHERE id_jadwal=1", null);
        if (cKuota.moveToFirst()) {
            etKuotaPerJam.setText(String.valueOf(cKuota.getInt(0)));
        }
        cKuota.close();

        Cursor c = db.rawQuery("SELECT hari_index, nama_hari, jam_buka, jam_tutup, is_tutup " +
                "FROM tb_jadwal_mingguan WHERE kategori='Barber' ORDER BY hari_index ASC", null);

        int count = 0;
        while (c.moveToNext()) {
            int hariIndex = c.getInt(0);
            String namaHari = c.getString(1);
            String jamBuka = c.getString(2);
            String jamTutup = c.getString(3);
            boolean isTutup = (c.getInt(4) == 1);

            LinearLayout rowItem = new LinearLayout(this);
            rowItem.setOrientation(LinearLayout.VERTICAL);
            rowItem.setPadding(0, 12, 0, 12);

            // Baris 1: Nama Hari + Centang Tutup
            LinearLayout topRow = new LinearLayout(this);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView tvHari = new TextView(this);
            tvHari.setText(namaHari);
            tvHari.setTextColor(Color.parseColor("#0F294A"));
            tvHari.setTextSize(15);
            tvHari.setTypeface(null, Typeface.BOLD);
            tvHari.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            topRow.addView(tvHari);

            CheckBox cbTutup = new CheckBox(this);
            cbTutup.setText("Tutup");
            cbTutup.setTextSize(13);
            cbTutup.setChecked(isTutup);
            cbTutup.setTextColor(Color.parseColor(isTutup ? "#EF4444" : "#64748B"));
            cbTutup.setTypeface(null, isTutup ? Typeface.BOLD : Typeface.NORMAL);
            topRow.addView(cbTutup);
            rowItem.addView(topRow);

            // Baris 2: Jam Buka – Jam Tutup
            LinearLayout bottomRow = new LinearLayout(this);
            bottomRow.setOrientation(LinearLayout.HORIZONTAL);
            bottomRow.setGravity(Gravity.CENTER_VERTICAL);
            bottomRow.setAlpha(isTutup ? 0.45f : 1.0f);
            LinearLayout.LayoutParams lpBottom = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lpBottom.setMargins(0, 6, 0, 0);
            bottomRow.setLayoutParams(lpBottom);

            TextView tvBuka = buatKotakJam(jamBuka);
            tvBuka.setOnClickListener(v -> pilihJamDialog(tvBuka));
            LinearLayout.LayoutParams lpBuka = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            lpBuka.setMargins(0, 0, 12, 0);
            tvBuka.setLayoutParams(lpBuka);
            bottomRow.addView(tvBuka);

            TextView tvStrip = new TextView(this);
            tvStrip.setText("s/d");
            tvStrip.setTextSize(12);
            tvStrip.setTextColor(Color.parseColor("#94A3B8"));
            tvStrip.setPadding(0, 0, 12, 0);
            bottomRow.addView(tvStrip);

            TextView tvTutup = buatKotakJam(jamTutup);
            tvTutup.setOnClickListener(v -> pilihJamDialog(tvTutup));
            tvTutup.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            bottomRow.addView(tvTutup);

            cbTutup.setOnCheckedChangeListener((btn, checked) -> {
                cbTutup.setTextColor(Color.parseColor(checked ? "#EF4444" : "#64748B"));
                cbTutup.setTypeface(null, checked ? Typeface.BOLD : Typeface.NORMAL);
                bottomRow.setAlpha(checked ? 0.45f : 1.0f);
            });

            rowItem.addView(bottomRow);
            llJadwalMingguan.addView(rowItem);

            if (count < 6) {
                View div = new View(this);
                div.setBackgroundColor(Color.parseColor("#E2E8F0"));
                div.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 2));
                llJadwalMingguan.addView(div);
            }

            listHariIndex.add(hariIndex);
            listTvBuka.add(tvBuka);
            listTvTutup.add(tvTutup);
            listCbTutup.add(cbTutup);
            count++;
        }
        c.close();
        UIHelper.applyAppSkin(llJadwalMingguan);
    }

    private TextView buatKotakJam(String jamAwal) {
        TextView tv = new TextView(this);
        tv.setText("🕒  " + jamAwal);
        tv.setTag(jamAwal);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(13);
        tv.setTextColor(Color.parseColor("#0F294A"));
        tv.setBackground(UIHelper.buatBoxOutline("#F8FAFC", "#CBD5E1", 18f));
        tv.setPadding(16, 16, 16, 16);
        return tv;
    }

    private void pilihJamDialog(TextView target) {
        String nilaiSekarang = target.getTag().toString();
        int jam = 9, menit = 0;
        try {
            String[] bagian = nilaiSekarang.split(":");
            jam = Integer.parseInt(bagian[0]);
            menit = Integer.parseInt(bagian[1]);
        } catch (Exception ignored) {}

        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            String hasil = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
            target.setText("🕒  " + hasil);
            target.setTag(hasil);
        }, jam, menit, true).show();
    }

    private void simpanJadwalMingguan() {
        String strKuota = etKuotaPerJam.getText().toString().trim();
        if (strKuota.isEmpty() || Integer.parseInt(strKuota) <= 0) {
            Toast.makeText(this, "Kuota/jam minimal 1!", Toast.LENGTH_SHORT).show();
            return;
        }
        int kuota = Integer.parseInt(strKuota);

        SQLiteDatabase db = dbConfig.getWritableDatabase();
        for (int i = 0; i < listHariIndex.size(); i++) {
            int hariIndex = listHariIndex.get(i);
            String buka = listTvBuka.get(i).getTag().toString();
            String tutup = listTvTutup.get(i).getTag().toString();
            int isTutup = listCbTutup.get(i).isChecked() ? 1 : 0;

            db.execSQL("UPDATE tb_jadwal_mingguan SET jam_buka=?, jam_tutup=?, is_tutup=?, kuota_per_jam=? WHERE hari_index=?",
                    new Object[]{buka, tutup, isTutup, kuota, hariIndex});

            if (hariIndex == 2) {
                db.execSQL("UPDATE tb_jadwal SET jam_buka=?, jam_tutup=?, kuota_per_jam=? WHERE id_jadwal=1",
                        new Object[]{buka, tutup, kuota});
            }
        }
        Toast.makeText(this, "Jam operasional & Kuota/Jam berhasil disimpan!", Toast.LENGTH_SHORT).show();
    }

    private void tambahHariLibur() {
        if (tglLiburTerpilih.isEmpty()) {
            Toast.makeText(this, "Pilih tanggal libur terlebih dahulu!", Toast.LENGTH_SHORT).show();
            return;
        }
        String ket = etKetLibur.getText().toString().trim();
        if (ket.isEmpty()) ket = "Studio Tutup / Libur";

        try {
            SQLiteDatabase db = dbConfig.getWritableDatabase();
            db.execSQL("INSERT INTO tb_hari_libur (tanggal, keterangan) VALUES (?, ?)",
                    new Object[]{tglLiburTerpilih, ket});
            Toast.makeText(this, "Tanggal libur ditambahkan!", Toast.LENGTH_SHORT).show();
            tglLiburTerpilih = "";
            btnPilihTglLibur.setText("Pilih Tanggal Libur");
            etKetLibur.setText("");
            cardFormLibur.setVisibility(View.GONE);
            btnBukaFormLibur.setVisibility(View.VISIBLE);
            muatHariLibur();
        } catch (Exception e) {
            Toast.makeText(this, "Tanggal tersebut sudah terdaftar libur!", Toast.LENGTH_SHORT).show();
        }
    }

    private void muatHariLibur() {
        llDaftarLibur.removeAllViews();
        SQLiteDatabase db = dbConfig.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id_libur, tanggal, keterangan FROM tb_hari_libur ORDER BY tanggal ASC", null);

        if (c.getCount() == 0) {
            llDaftarLibur.addView(UIHelper.buatKartuKosong(this, "Belum ada jadwal hari libur khusus."));
        }

        while (c.moveToNext()) {
            int id = c.getInt(0);
            String tgl = c.getString(1);
            String ket = c.getString(2);

            CardView card = new CardView(this);
            card.setRadius(28f);
            card.setCardElevation(4f);
            card.setCardBackgroundColor(Color.WHITE);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, 14);
            card.setLayoutParams(lp);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(34, 22, 26, 22);

            LinearLayout colInfo = new LinearLayout(this);
            colInfo.setOrientation(LinearLayout.VERTICAL);
            colInfo.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView tvTgl = new TextView(this);
            tvTgl.setText("📅  " + tgl);
            tvTgl.setTextColor(Color.parseColor("#0F294A"));
            tvTgl.setTextSize(15);
            tvTgl.setTypeface(null, Typeface.BOLD);
            colInfo.addView(tvTgl);

            TextView tvKet = new TextView(this);
            tvKet.setText(ket);
            tvKet.setTextColor(Color.parseColor("#64748B"));
            tvKet.setTextSize(13);
            tvKet.setPadding(0, 4, 0, 0);
            colInfo.addView(tvKet);
            row.addView(colInfo);

            Button btnHapus = new Button(this);
            btnHapus.setText("Hapus");
            btnHapus.setAllCaps(false);
            btnHapus.setTextColor(Color.WHITE);
            btnHapus.setTextSize(12);
            btnHapus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#EF4444")));
            btnHapus.setOnClickListener(v -> {
                SQLiteDatabase dbW = dbConfig.getWritableDatabase();
                dbW.execSQL("DELETE FROM tb_hari_libur WHERE id_libur=?", new Object[]{id});
                muatHariLibur();
            });
            row.addView(btnHapus);

            card.addView(row);
            llDaftarLibur.addView(card);
        }
        c.close();
        UIHelper.applyAppSkin(llDaftarLibur);
    }
}
