package com.example.groominglabs;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.cardview.widget.CardView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class BookingActivity extends BaseActivity {

    ImageView imgBookingHero, btnBackBooking;
    TextView tvBookingHeaderTitle, tvBookingTagline, tvLihatSemuaLayanan, tvTanggalTerpilih, tvTotalBayar;
    LinearLayout llContainerLayanan, llContainerJam, btnPilihTanggalBox;
    EditText etCatatan;
    Button btnKonfirmasi;

    DBConfig dbConfig;
    String namaUser = "Pelanggan Demo";
    String kategoriTerpilih = "Barber";
    String tanggalTerpilih = "";
    String jamTerpilih = "10:00";
    int totalHarga = 0;
    boolean isMember = false;

    final String[] slotJamDefault = {"09:00", "10:00", "11:00", "13:00", "14:00", "15:00", "16:00", "17:00", "18:00"};

    ArrayList<Boolean> daftarTerpilih = new ArrayList<>();
    ArrayList<LinearLayout> daftarKartuInner = new ArrayList<>();
    ArrayList<String> daftarNamaPaket = new ArrayList<>();
    ArrayList<Integer> daftarHargaPaket = new ArrayList<>();
    ArrayList<Integer> daftarDurasiPaket = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        dbConfig = new DBConfig(this);
        imgBookingHero = findViewById(R.id.imgBookingHero);
        btnBackBooking = findViewById(R.id.btnBackBooking);
        tvBookingHeaderTitle = findViewById(R.id.tvBookingHeaderTitle);
        tvBookingTagline = findViewById(R.id.tvBookingTagline);
        tvLihatSemuaLayanan = findViewById(R.id.tvLihatSemuaLayanan);
        llContainerLayanan = findViewById(R.id.llContainerLayanan);
        btnPilihTanggalBox = findViewById(R.id.btnPilihTanggalBox);
        tvTanggalTerpilih = findViewById(R.id.tvTanggalTerpilih);
        llContainerJam = findViewById(R.id.llContainerJam);
        etCatatan = findViewById(R.id.etCatatanBooking);
        tvTotalBayar = findViewById(R.id.tvTotalBayar);
        btnKonfirmasi = findViewById(R.id.btnKonfirmasiBooking);

        if (getIntent().getStringExtra("NAMA_USER") != null) {
            namaUser = getIntent().getStringExtra("NAMA_USER");
        }
        String katIntent = getIntent().getStringExtra("KATEGORI");
        if ("MUA".equals(katIntent)) {
            kategoriTerpilih = "MUA";
        } else {
            kategoriTerpilih = "Barber";
        }

        // Configure Hero Header per Category (matching Mockup!)
        if ("MUA".equals(kategoriTerpilih)) {
            imgBookingHero.setImageResource(R.drawable.photo_mua);
            tvBookingHeaderTitle.setText("Booking MUA");
            tvBookingTagline.setText("Make Up Profesional\nuntuk Setiap Momen\nSpesialmu");
        } else {
            imgBookingHero.setImageResource(R.drawable.photo_barbershop);
            tvBookingHeaderTitle.setText("Booking Barbershop");
            tvBookingTagline.setText("Potongan Profesional\nuntuk Penampilan\nTerbaikmu");
        }

        // Default to today's date
        Calendar calToday = Calendar.getInstance();
        tanggalTerpilih = String.format(Locale.US, "%04d-%02d-%02d",
                calToday.get(Calendar.YEAR), calToday.get(Calendar.MONTH) + 1, calToday.get(Calendar.DAY_OF_MONTH));
        tvTanggalTerpilih.setText(formatTanggalIndo(tanggalTerpilih));

        cekStatusMember();
        muatLayananDariSQLite(kategoriTerpilih);
        renderSlotJam();

        btnBackBooking.setOnClickListener(v -> finish());

        tvLihatSemuaLayanan.setOnClickListener(v -> tampilkanDialogSemuaLayanan());

        btnPilihTanggalBox.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                tanggalTerpilih = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                tvTanggalTerpilih.setText(formatTanggalIndo(tanggalTerpilih));
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnKonfirmasi.setOnClickListener(v -> simpanBooking());
    }

    private void cekStatusMember() {
        SQLiteDatabase db = dbConfig.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT is_member FROM tb_pengguna WHERE nama=?", new String[]{namaUser});
        if (c.moveToFirst()) {
            isMember = (c.getInt(0) == 1);
        }
        c.close();
    }

    private void tampilkanDialogSemuaLayanan() {
        if (daftarNamaPaket.isEmpty()) {
            Toast.makeText(this, "Belum ada layanan tersedia.", Toast.LENGTH_SHORT).show();
            return;
        }
        String[] items = new String[daftarNamaPaket.size()];
        boolean[] checked = new boolean[daftarNamaPaket.size()];
        for (int i = 0; i < daftarNamaPaket.size(); i++) {
            items[i] = daftarNamaPaket.get(i) + " — Rp " + UIHelper.formatRupiah(daftarHargaPaket.get(i))
                    + " (" + daftarDurasiPaket.get(i) + " mnt)";
            checked[i] = daftarTerpilih.get(i);
        }

        new AlertDialog.Builder(this)
                .setTitle("Daftar Layanan " + ("MUA".equals(kategoriTerpilih) ? "MUA Studio" : "Barbershop"))
                .setMultiChoiceItems(items, checked, (dialog, which, isChecked) -> {
                    daftarTerpilih.set(which, isChecked);
                    updateTampilanKartuLayanan(which);
                    hitungTotal();
                })
                .setPositiveButton("Selesai", null)
                .show();
    }

    private void muatLayananDariSQLite(String kategori) {
        llContainerLayanan.removeAllViews();
        daftarTerpilih.clear();
        daftarKartuInner.clear();
        daftarNamaPaket.clear();
        daftarHargaPaket.clear();
        daftarDurasiPaket.clear();
        totalHarga = 0;

        SQLiteDatabase db = dbConfig.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT nama_paket, harga, durasi_menit FROM tb_layanan WHERE kategori=? AND status_aktif=1",
                new String[]{kategori});

        int idx = 0;
        while (c.moveToNext()) {
            final int index = idx;
            String nama = c.getString(0);
            int harga = c.getInt(1);
            int durasi = c.getInt(2);

            daftarNamaPaket.add(nama);
            daftarHargaPaket.add(harga);
            daftarDurasiPaket.add(durasi);
            daftarTerpilih.add(index == 0); // Pre-select first service for instant UX

            CardView card = new CardView(this);
            card.setRadius(dp(16));
            card.setCardElevation(dp(3));
            card.setCardBackgroundColor(Color.WHITE);
            LinearLayout.LayoutParams lpCard = new LinearLayout.LayoutParams(dp(116), LinearLayout.LayoutParams.WRAP_CONTENT);
            lpCard.setMargins(0, 0, dp(10), 0);
            card.setLayoutParams(lpCard);

            LinearLayout inner = new LinearLayout(this);
            inner.setOrientation(LinearLayout.VERTICAL);
            inner.setPadding(dp(6), dp(6), dp(6), dp(10));

            // Top Photo
            CardView photoWrap = new CardView(this);
            photoWrap.setRadius(dp(12));
            photoWrap.setCardElevation(0);
            ImageView ivPhoto = new ImageView(this);
            ivPhoto.setImageResource("MUA".equals(kategori) ? R.drawable.photo_mua : R.drawable.photo_barbershop);
            ivPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
            photoWrap.addView(ivPhoto, new CardView.LayoutParams(
                    CardView.LayoutParams.MATCH_PARENT, CardView.LayoutParams.MATCH_PARENT));
            inner.addView(photoWrap, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(82)));

            // Service Name
            TextView tvNama = new TextView(this);
            tvNama.setText(nama);
            tvNama.setTextColor(Color.parseColor("#0D214F"));
            tvNama.setTextSize(12);
            tvNama.setTypeface(null, Typeface.BOLD);
            tvNama.setMaxLines(2);
            tvNama.setEllipsize(android.text.TextUtils.TruncateAt.END);
            tvNama.setPadding(dp(4), dp(8), dp(4), 0);
            inner.addView(tvNama);

            // Price
            TextView tvHarga = new TextView(this);
            tvHarga.setText("Rp " + UIHelper.formatRupiah(harga));
            tvHarga.setTextColor(Color.parseColor("#64748B"));
            tvHarga.setTextSize(11);
            tvHarga.setTypeface(null, Typeface.BOLD);
            tvHarga.setPadding(dp(4), dp(2), dp(4), 0);
            inner.addView(tvHarga);

            card.addView(inner);
            daftarKartuInner.add(inner);
            updateTampilanKartuLayanan(index);

            card.setOnClickListener(v -> {
                daftarTerpilih.set(index, !daftarTerpilih.get(index));
                updateTampilanKartuLayanan(index);
                hitungTotal();
            });

            llContainerLayanan.addView(card);
            idx++;
        }
        c.close();
        hitungTotal();
        UIHelper.applyAppSkin(llContainerLayanan);
    }

    private void updateTampilanKartuLayanan(int index) {
        if (index < 0 || index >= daftarKartuInner.size()) return;
        boolean selected = daftarTerpilih.get(index);
        LinearLayout inner = daftarKartuInner.get(index);
        inner.setBackgroundResource(selected ? R.drawable.bg_role_card_active : R.drawable.bg_role_card);
    }

    private void renderSlotJam() {
        llContainerJam.removeAllViews();
        for (String slot : slotJamDefault) {
            llContainerJam.addView(buatChipJam(slot, slot.equals(jamTerpilih), () -> {
                jamTerpilih = slot;
                renderSlotJam();
            }));
        }
        // Custom Time Picker chip at the end
        boolean isCustom = true;
        for (String s : slotJamDefault) {
            if (s.equals(jamTerpilih)) {
                isCustom = false;
                break;
            }
        }
        String customLabel = isCustom ? jamTerpilih : "Lainnya";
        llContainerJam.addView(buatChipJam(customLabel, isCustom, () -> {
            Calendar cal = Calendar.getInstance();
            new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                jamTerpilih = String.format(Locale.US, "%02d:%02d", hourOfDay, minute);
                renderSlotJam();
            }, cal.get(Calendar.HOUR_OF_DAY), 0, true).show();
        }));
    }

    private TextView buatChipJam(String label, boolean active, Runnable onClick) {
        TextView chip = new TextView(this);
        chip.setText(label);
        chip.setTextSize(13);
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(dp(18), dp(10), dp(18), dp(10));
        chip.setBackgroundResource(active ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
        chip.setTextColor(active ? Color.WHITE : Color.parseColor("#0D214F"));
        chip.setTypeface(null, active ? Typeface.BOLD : Typeface.NORMAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, dp(8), 0);
        chip.setLayoutParams(lp);
        chip.setOnClickListener(v -> onClick.run());
        return chip;
    }

    private void hitungTotal() {
        int subtotal = 0;
        for (int i = 0; i < daftarTerpilih.size(); i++) {
            if (daftarTerpilih.get(i)) {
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
        for (int i = 0; i < daftarTerpilih.size(); i++) {
            if (daftarTerpilih.get(i)) {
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

        // 2. Validasi Jadwal Mingguan
        int maksKuota = 2;
        try {
            String[] pTgl = tanggalTerpilih.split("-");
            Calendar calPilih = Calendar.getInstance();
            calPilih.set(Integer.parseInt(pTgl[0]), Integer.parseInt(pTgl[1]) - 1, Integer.parseInt(pTgl[2]));
            int hariIndex = calPilih.get(Calendar.DAY_OF_WEEK);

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

        String prefix = kategoriTerpilih.equals("MUA") ? "B" : "A";
        String noAntrian = String.format(Locale.US, "%s-%03d", prefix, urutan);
        String kodeBooking = "GL-" + (System.currentTimeMillis() % 100000);
        String catatan = etCatatan.getText().toString().trim();

        db.execSQL("INSERT INTO tb_booking (kode_booking, no_antrian, nama_pelanggan, kategori, nama_paket, tanggal, jam, catatan, total_bayar, status) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'Menunggu')",
                new Object[]{kodeBooking, noAntrian, namaUser, kategoriTerpilih, paketDipilih.toString(), tanggalTerpilih, jamTerpilih, catatan, totalHarga});

        Toast.makeText(this, "Booking Berhasil! Nomor Antrian: " + noAntrian, Toast.LENGTH_LONG).show();
        finish();
    }

    private String formatTanggalIndo(String rawDate) {
        try {
            SimpleDateFormat inFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Date d = inFmt.parse(rawDate);
            if (d != null) {
                SimpleDateFormat outFmt = new SimpleDateFormat("EEE, dd MMM yyyy", new Locale("id", "ID"));
                return outFmt.format(d);
            }
        } catch (Exception ignored) {}
        return rawDate;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
