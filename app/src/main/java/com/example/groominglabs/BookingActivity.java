package com.example.groominglabs;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class BookingActivity extends AppCompatActivity {

    RadioGroup rgKategori;
    RadioButton rbBarber, rbMua;
    LinearLayout llContainerLayanan;
    Button btnTanggal, btnJam, btnKonfirmasi, btnBatal;
    EditText etCatatan;
    TextView tvTotalBayar;

    DBConfig dbConfig;
    String namaUser = "Pelanggan";
    String kategoriTerpilih = "Barber";
    String tanggalTerpilih = "";
    String jamTerpilih = "";
    int totalHarga = 0;
    boolean isMember = false;

    ArrayList<CheckBox> daftarCheckBox = new ArrayList<>();
    ArrayList<String> daftarNamaPaket = new ArrayList<>();
    ArrayList<Integer> daftarHargaPaket = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        dbConfig = new DBConfig(this);
        rgKategori = findViewById(R.id.rgKategoriBooking);
        rbBarber = findViewById(R.id.rbBarber);
        rbMua = findViewById(R.id.rbMua);
        llContainerLayanan = findViewById(R.id.llContainerLayanan);
        btnTanggal = findViewById(R.id.btnPilihTanggal);
        btnJam = findViewById(R.id.btnPilihJam);
        etCatatan = findViewById(R.id.etCatatanBooking);
        tvTotalBayar = findViewById(R.id.tvTotalBayar);
        btnKonfirmasi = findViewById(R.id.btnKonfirmasiBooking);
        btnBatal = findViewById(R.id.btnBatalFormBooking);

        if (getIntent().getStringExtra("NAMA_USER") != null) {
            namaUser = getIntent().getStringExtra("NAMA_USER");
        }
        String katIntent = getIntent().getStringExtra("KATEGORI");
        if ("MUA".equals(katIntent)) {
            rbMua.setChecked(true);
            kategoriTerpilih = "MUA";
        }

        cekStatusMember();
        muatLayananDariSQLite(kategoriTerpilih);

        rgKategori.setOnCheckedChangeListener((group, checkedId) -> {
            kategoriTerpilih = (checkedId == R.id.rbMua) ? "MUA" : "Barber";
            muatLayananDariSQLite(kategoriTerpilih);
        });

        btnTanggal.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                tanggalTerpilih = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                btnTanggal.setText(tanggalTerpilih);
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnJam.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                jamTerpilih = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
                btnJam.setText(jamTerpilih);
            }, cal.get(Calendar.HOUR_OF_DAY), 0, true).show();
        });

        btnKonfirmasi.setOnClickListener(v -> simpanBooking());
        btnBatal.setOnClickListener(v -> finish());
    }

    private void cekStatusMember() {
        SQLiteDatabase db = dbConfig.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT is_member FROM tb_pengguna WHERE nama=?", new String[]{namaUser});
        if (c.moveToFirst()) {
            isMember = (c.getInt(0) == 1);
        }
        c.close();
    }

    private void muatLayananDariSQLite(String kategori) {
        llContainerLayanan.removeAllViews();
        daftarCheckBox.clear();
        daftarNamaPaket.clear();
        daftarHargaPaket.clear();
        totalHarga = 0;
        tvTotalBayar.setText(isMember ? "Total Estimasi (Member Diskon 10%): Rp 0" : "Total Estimasi: Rp 0");

        SQLiteDatabase db = dbConfig.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT nama_paket, harga, durasi_menit FROM tb_layanan WHERE kategori=? AND status_aktif=1",
                new String[]{kategori});

        while (c.moveToNext()) {
            String nama = c.getString(0);
            int harga = c.getInt(1);
            int durasi = c.getInt(2);

            CheckBox cb = new CheckBox(this);
            cb.setText(nama + " — Rp " + UIHelper.formatRupiah(harga) + " (" + durasi + " mnt)");
            cb.setPadding(8, 12, 8, 12);
            cb.setOnCheckedChangeListener((buttonView, isChecked) -> hitungTotal());

            llContainerLayanan.addView(cb);
            daftarCheckBox.add(cb);
            daftarNamaPaket.add(nama);
            daftarHargaPaket.add(harga);
        }
        c.close();
    }

    private void hitungTotal() {
        int subtotal = 0;
        for (int i = 0; i < daftarCheckBox.size(); i++) {
            if (daftarCheckBox.get(i).isChecked()) {
                subtotal += daftarHargaPaket.get(i);
            }
        }
        if (isMember && subtotal > 0) {
            totalHarga = (int) (subtotal * 0.9);
            tvTotalBayar.setText("Total Estimasi (Diskon Member 10%): Rp " + UIHelper.formatRupiah(totalHarga));
        } else {
            totalHarga = subtotal;
            tvTotalBayar.setText("Total Estimasi: Rp " + UIHelper.formatRupiah(totalHarga));
        }
    }

    private void simpanBooking() {
        StringBuilder paketDipilih = new StringBuilder();
        for (int i = 0; i < daftarCheckBox.size(); i++) {
            if (daftarCheckBox.get(i).isChecked()) {
                if (paketDipilih.length() > 0) paketDipilih.append(", ");
                paketDipilih.append(daftarNamaPaket.get(i));
            }
        }

        if (paketDipilih.length() == 0) {
            Toast.makeText(this, "Pilih minimal satu layanan!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (tanggalTerpilih.isEmpty() || jamTerpilih.isEmpty()) {
            Toast.makeText(this, "Tanggal dan Jam wajib dipilih!", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbConfig.getWritableDatabase();

        // 1. Validasi Hari Libur Khusus
        Cursor cLibur = db.rawQuery("SELECT keterangan FROM tb_hari_libur WHERE tanggal=?", new String[]{tanggalTerpilih});
        if (cLibur.moveToFirst()) {
            String ket = cLibur.getString(0);
            cLibur.close();
            Toast.makeText(this, "Studio Tutup pada tanggal tersebut (" + ket + ")", Toast.LENGTH_LONG).show();
            return;
        }
        cLibur.close();

        // 2. Validasi Jadwal Mingguan (Tutup Mingguan, Jam Buka-Tutup & Kuota/Jam)
        int maksKuota = 2;
        try {
            String[] pTgl = tanggalTerpilih.split("-");
            Calendar calPilih = Calendar.getInstance();
            calPilih.set(Integer.parseInt(pTgl[0]), Integer.parseInt(pTgl[1]) - 1, Integer.parseInt(pTgl[2]));
            int hariIndex = calPilih.get(Calendar.DAY_OF_WEEK); // 1=Minggu .. 7=Sabtu

            Cursor cMinggu = db.rawQuery("SELECT nama_hari, jam_buka, jam_tutup, is_tutup, kuota_per_jam " +
                            "FROM tb_jadwal_mingguan WHERE kategori=? AND hari_index=?",
                    new String[]{kategoriTerpilih, String.valueOf(hariIndex)});
            if (cMinggu.moveToFirst()) {
                String namaHari = cMinggu.getString(0);
                String jamBuka = cMinggu.getString(1);
                String jamTutup = cMinggu.getString(2);
                int isTutup = cMinggu.getInt(3);
                maksKuota = cMinggu.getInt(4);

                if (isTutup == 1) {
                    cMinggu.close();
                    Toast.makeText(this, "Layanan " + kategoriTerpilih + " tutup rutin setiap hari " + namaHari + "!", Toast.LENGTH_LONG).show();
                    return;
                }
                if (jamTerpilih.compareTo(jamBuka) < 0 || jamTerpilih.compareTo(jamTutup) > 0) {
                    cMinggu.close();
                    Toast.makeText(this, "Jam operasional hari " + namaHari + ": " + jamBuka + " – " + jamTutup, Toast.LENGTH_LONG).show();
                    return;
                }
            }
            cMinggu.close();
        } catch (Exception ignored) {}

        String jamPrefix = jamTerpilih.substring(0, 2) + "%";
        Cursor cSlot = db.rawQuery("SELECT COUNT(*) FROM tb_booking WHERE kategori=? AND tanggal=? AND jam LIKE ? AND status != 'Dibatalkan'",
                new String[]{kategoriTerpilih, tanggalTerpilih, jamPrefix});
        int terisi = cSlot.moveToFirst() ? cSlot.getInt(0) : 0;
        cSlot.close();

        if (terisi >= maksKuota) {
            Toast.makeText(this, "Kuota jam tersebut penuh (Maks " + maksKuota + " slot/jam). Pilih jam lain!", Toast.LENGTH_LONG).show();
            return;
        }

        // 3. Hitung Nomor Antrean & Simpan
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM tb_booking WHERE kategori=? AND tanggal=?",
                new String[]{kategoriTerpilih, tanggalTerpilih});
        int urutan = c.moveToFirst() ? c.getInt(0) + 1 : 1;
        c.close();

        String prefix = kategoriTerpilih.equals("MUA") ? "M" : "B";
        String noAntrian = String.format(Locale.getDefault(), "%s-%03d", prefix, urutan);
        String kodeBooking = "GL-" + (System.currentTimeMillis() % 100000);
        String catatan = etCatatan.getText().toString().trim();

        db.execSQL("INSERT INTO tb_booking (kode_booking, no_antrian, nama_pelanggan, kategori, nama_paket, tanggal, jam, catatan, total_bayar, status) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'Menunggu')",
                new Object[]{kodeBooking, noAntrian, namaUser, kategoriTerpilih, paketDipilih.toString(), tanggalTerpilih, jamTerpilih, catatan, totalHarga});

        Toast.makeText(this, "Booking Berhasil! Nomor Antrean: " + noAntrian, Toast.LENGTH_LONG).show();
        finish();
    }
}
