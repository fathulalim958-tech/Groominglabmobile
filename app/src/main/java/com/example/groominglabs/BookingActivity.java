package com.example.groominglabs;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.view.View;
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
    String jamTerpilih = "";
    int totalHarga = 0;

    int indeksLayananTerpilih = 0;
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

        // Configure Hero Header per Category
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

        muatLayananDariSQLite(kategoriTerpilih);
        renderSlotJam();

        btnBackBooking.setOnClickListener(v -> finish());
        tvLihatSemuaLayanan.setOnClickListener(v -> tampilkanDialogSemuaLayanan());

        btnPilihTanggalBox.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            try {
                String[] parts = tanggalTerpilih.split("-");
                cal.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[2]));
            } catch (Exception ignored) {}

            DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                tanggalTerpilih = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                tvTanggalTerpilih.setText(formatTanggalIndo(tanggalTerpilih));
                jamTerpilih = "";
                renderSlotJam();
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
            dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
            dialog.show();
        });

        btnKonfirmasi.setOnClickListener(v -> simpanBooking());
    }

    private void tampilkanDialogSemuaLayanan() {
        if (daftarNamaPaket.isEmpty()) {
            Toast.makeText(this, "Belum ada layanan tersedia.", Toast.LENGTH_SHORT).show();
            return;
        }
        String[] items = new String[daftarNamaPaket.size()];
        for (int i = 0; i < daftarNamaPaket.size(); i++) {
            items[i] = daftarNamaPaket.get(i) + " — Rp " + UIHelper.formatRupiah(daftarHargaPaket.get(i))
                    + " (" + daftarDurasiPaket.get(i) + " mnt)";
        }

        new AlertDialog.Builder(this)
                .setTitle("Pilih 1 Layanan " + ("MUA".equals(kategoriTerpilih) ? "MUA Studio" : "Barbershop"))
                .setSingleChoiceItems(items, indeksLayananTerpilih, (dialog, which) -> {
                    pilihSatuLayanan(which);
                    dialog.dismiss();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void muatLayananDariSQLite(String kategori) {
        llContainerLayanan.removeAllViews();
        daftarKartuInner.clear();
        daftarNamaPaket.clear();
        daftarHargaPaket.clear();
        daftarDurasiPaket.clear();
        indeksLayananTerpilih = 0;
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

            CardView card = new CardView(this);
            card.setRadius(dp(16));
            card.setCardElevation(dp(3));
            card.setCardBackgroundColor(Color.WHITE);
            LinearLayout.LayoutParams lpCard = new LinearLayout.LayoutParams(dp(118), LinearLayout.LayoutParams.WRAP_CONTENT);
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

            // Service Name (fixed 2 lines so all cards have identical height)
            TextView tvNama = new TextView(this);
            tvNama.setText(nama);
            tvNama.setTextColor(Color.parseColor("#0D214F"));
            tvNama.setTextSize(12);
            tvNama.setTypeface(null, Typeface.BOLD);
            tvNama.setLines(2);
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

            card.setOnClickListener(v -> pilihSatuLayanan(index));

            llContainerLayanan.addView(card);
            idx++;
        }
        c.close();

        if (!daftarNamaPaket.isEmpty()) {
            pilihSatuLayanan(0);
        } else {
            indeksLayananTerpilih = -1;
            hitungTotal();
        }
        UIHelper.applyAppSkin(llContainerLayanan);
    }

    private void pilihSatuLayanan(int index) {
        if (index < 0 || index >= daftarKartuInner.size()) return;
        indeksLayananTerpilih = index;
        for (int i = 0; i < daftarKartuInner.size(); i++) {
            daftarKartuInner.get(i).setBackgroundResource(
                    i == indeksLayananTerpilih ? R.drawable.bg_role_card_active : R.drawable.bg_role_card);
        }
        hitungTotal();
    }

    private void renderSlotJam() {
        llContainerJam.removeAllViews();
        SQLiteDatabase db = dbConfig.getReadableDatabase();

        // 1. Cek Hari Libur Khusus
        Cursor cLibur = db.rawQuery("SELECT keterangan FROM tb_hari_libur WHERE tanggal=?", new String[]{tanggalTerpilih});
        if (cLibur.moveToFirst()) {
            String ket = cLibur.getString(0);
            cLibur.close();
            jamTerpilih = "";
            tampilkanPesanJamTutup("Studio tutup pada tanggal ini (" + ket + "). Silakan pilih tanggal lain.");
            return;
        }
        cLibur.close();

        // 2. Ambil Jam Operasional & Kuota dari tb_jadwal_mingguan (fallback tb_jadwal)
        String jamBuka = "09:00";
        String jamTutup = "19:30";
        int maksKuota = 2;
        int isTutup = 0;
        String namaHari = "";

        try {
            String[] pTgl = tanggalTerpilih.split("-");
            Calendar calPilih = Calendar.getInstance();
            calPilih.set(Integer.parseInt(pTgl[0]), Integer.parseInt(pTgl[1]) - 1, Integer.parseInt(pTgl[2]));
            int hariIndex = calPilih.get(Calendar.DAY_OF_WEEK);

            Cursor cMinggu = db.rawQuery("SELECT nama_hari, jam_buka, jam_tutup, is_tutup, kuota_per_jam " +
                            "FROM tb_jadwal_mingguan WHERE kategori=? AND hari_index=?",
                    new String[]{kategoriTerpilih, String.valueOf(hariIndex)});
            if (cMinggu.moveToFirst()) {
                namaHari = cMinggu.getString(0);
                jamBuka = cMinggu.getString(1);
                jamTutup = cMinggu.getString(2);
                isTutup = cMinggu.getInt(3);
                maksKuota = cMinggu.getInt(4);
            }
            cMinggu.close();
        } catch (Exception ignored) {}

        if (isTutup == 1) {
            jamTerpilih = "";
            tampilkanPesanJamTutup("Layanan " + ("MUA".equals(kategoriTerpilih) ? "MUA Studio" : "Barbershop")
                    + " tutup rutin setiap hari " + namaHari + ". Silakan pilih tanggal lain.");
            return;
        }

        // Parse opening and closing hours
        int startHour = parseHour(jamBuka, 9);
        int endHour = parseHour(jamTutup, 19);
        int endMinute = parseMinute(jamTutup, 30);
        // If closing time is e.g. 19:30, last session starting before close is 19.00 - 20.00
        // If closing time is e.g. 20:00, last session is 19.00 - 20.00
        int lastSessionStart = (endMinute > 0) ? endHour : Math.max(startHour, endHour - 1);

        // Determine current date/time to detect passed sessions
        Calendar now = Calendar.getInstance();
        String todayStr = String.format(Locale.US, "%04d-%02d-%02d",
                now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1, now.get(Calendar.DAY_OF_MONTH));
        boolean isToday = todayStr.equals(tanggalTerpilih);
        boolean isPastDate = tanggalTerpilih.compareTo(todayStr) < 0;
        int currentHour = now.get(Calendar.HOUR_OF_DAY);

        // Build session list
        ArrayList<Integer> hours = new ArrayList<>();
        ArrayList<Integer> remainingList = new ArrayList<>();
        ArrayList<Boolean> passedList = new ArrayList<>();

        String firstAvailableJam = "";
        boolean selectedStillValid = false;

        for (int h = startHour; h <= lastSessionStart; h++) {
            String jamKey = String.format(Locale.US, "%02d:00", h);
            String jamPrefix = String.format(Locale.US, "%02d%%", h);

            Cursor cSlot = db.rawQuery("SELECT COUNT(*) FROM tb_booking WHERE kategori=? AND tanggal=? AND jam LIKE ? AND status != 'Dibatalkan'",
                    new String[]{kategoriTerpilih, tanggalTerpilih, jamPrefix});
            int terisi = cSlot.moveToFirst() ? cSlot.getInt(0) : 0;
            cSlot.close();

            int sisa = Math.max(0, maksKuota - terisi);
            boolean sudahLewat = isPastDate || (isToday && currentHour >= h);

            hours.add(h);
            remainingList.add(sisa);
            passedList.add(sudahLewat);

            if (!sudahLewat && sisa > 0) {
                if (firstAvailableJam.isEmpty()) firstAvailableJam = jamKey;
                if (jamKey.equals(jamTerpilih)) selectedStillValid = true;
            }
        }

        if (!selectedStillValid) {
            jamTerpilih = firstAvailableJam;
        }

        // Render 2-column vertical grid (rows stacked downward, no horizontal scroll!)
        int cols = 2;
        for (int i = 0; i < hours.size(); i += cols) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams lpRow = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lpRow.setMargins(0, 0, 0, dp(8));
            row.setLayoutParams(lpRow);

            for (int c = 0; c < cols; c++) {
                int idx = i + c;
                if (idx < hours.size()) {
                    int h = hours.get(idx);
                    int sisa = remainingList.get(idx);
                    boolean sudahLewat = passedList.get(idx);
                    View slotCard = buatKartuSesiJam(h, sisa, sudahLewat);
                    LinearLayout.LayoutParams lpSlot = new LinearLayout.LayoutParams(
                            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                    if (c == 0) {
                        lpSlot.setMargins(0, 0, dp(5), 0);
                    } else {
                        lpSlot.setMargins(dp(5), 0, 0, 0);
                    }
                    row.addView(slotCard, lpSlot);
                } else {
                    // Empty placeholder to keep grid aligned
                    View spacer = new View(this);
                    LinearLayout.LayoutParams lpSpacer = new LinearLayout.LayoutParams(0, 1, 1f);
                    lpSpacer.setMargins(dp(5), 0, 0, 0);
                    row.addView(spacer, lpSpacer);
                }
            }
            llContainerJam.addView(row);
        }
    }

    private LinearLayout buatKartuSesiJam(int startHour, int sisaSlot, boolean sudahLewat) {
        String jamKey = String.format(Locale.US, "%02d:00", startHour);
        String rangeLabel = String.format(Locale.US, "%02d.00 - %02d.00", startHour, startHour + 1);
        boolean isPenuh = !sudahLewat && sisaSlot <= 0;
        boolean isSelected = !sudahLewat && !isPenuh && jamKey.equals(jamTerpilih);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(10), dp(12), dp(10), dp(12));

        if (isSelected) {
            box.setBackgroundResource(R.drawable.bg_slot_selected);
        } else if (sudahLewat) {
            box.setBackgroundResource(R.drawable.bg_slot_passed);
        } else if (isPenuh) {
            box.setBackgroundResource(R.drawable.bg_slot_full);
        } else {
            box.setBackgroundResource(R.drawable.bg_role_card);
        }

        // Top row: Clock icon + Time range
        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER);

        ImageView ivClock = new ImageView(this);
        ivClock.setImageResource(R.drawable.ic_clock_blue);
        int iconColor;
        if (isSelected) {
            iconColor = Color.WHITE;
        } else if (sudahLewat) {
            iconColor = Color.parseColor("#CBD5E1");
        } else if (isPenuh) {
            iconColor = Color.parseColor("#EF4444");
        } else {
            iconColor = Color.parseColor("#64748B");
        }
        ivClock.setImageTintList(ColorStateList.valueOf(iconColor));
        LinearLayout.LayoutParams lpClk = new LinearLayout.LayoutParams(dp(15), dp(15));
        lpClk.setMargins(0, 0, dp(6), 0);
        topRow.addView(ivClock, lpClk);

        TextView tvRange = new TextView(this);
        tvRange.setText(rangeLabel);
        tvRange.setTextSize(13);
        tvRange.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        if (isSelected) {
            tvRange.setTextColor(Color.WHITE);
        } else if (sudahLewat) {
            tvRange.setTextColor(Color.parseColor("#CBD5E1"));
        } else if (isPenuh) {
            tvRange.setTextColor(Color.parseColor("#B91C1C"));
        } else {
            tvRange.setTextColor(Color.parseColor("#0D214F"));
        }
        topRow.addView(tvRange);
        box.addView(topRow);

        // Bottom line: Slot status
        TextView tvStatus = new TextView(this);
        tvStatus.setTextSize(11);
        tvStatus.setPadding(0, dp(4), 0, 0);

        if (sudahLewat) {
            tvStatus.setText("Sudah lewat");
            tvStatus.setTextColor(Color.parseColor("#CBD5E1"));
        } else if (isPenuh) {
            tvStatus.setText("Penuh");
            tvStatus.setTextColor(Color.parseColor("#EF4444"));
            tvStatus.setTypeface(null, Typeface.BOLD);
        } else {
            String teks = "Sisa " + sisaSlot + " slot";
            SpannableString span = new SpannableString(teks);
            int numStart = 5;
            int numEnd = 5 + String.valueOf(sisaSlot).length();
            span.setSpan(new ForegroundColorSpan(Color.parseColor(isSelected ? "#6EE7B7" : "#10B981")),
                    numStart, numEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            span.setSpan(new StyleSpan(Typeface.BOLD), numStart, numEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            tvStatus.setText(span);
            tvStatus.setTextColor(isSelected ? Color.parseColor("#E0EEFF") : Color.parseColor("#64748B"));
        }
        box.addView(tvStatus);

        if (!sudahLewat && !isPenuh) {
            box.setClickable(true);
            box.setFocusable(true);
            box.setOnClickListener(v -> {
                jamTerpilih = jamKey;
                renderSlotJam();
            });
        }
        return box;
    }

    private void tampilkanPesanJamTutup(String pesan) {
        TextView tv = new TextView(this);
        tv.setText(pesan);
        tv.setTextColor(Color.parseColor("#B91C1C"));
        tv.setTextSize(13);
        tv.setGravity(Gravity.CENTER);
        tv.setBackgroundResource(R.drawable.bg_slot_full);
        tv.setPadding(dp(16), dp(18), dp(16), dp(18));
        llContainerJam.addView(tv);
    }

    private int parseHour(String timeStr, int fallback) {
        try {
            return Integer.parseInt(timeStr.split(":")[0].trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    private int parseMinute(String timeStr, int fallback) {
        try {
            return Integer.parseInt(timeStr.split(":")[1].trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    private void hitungTotal() {
        if (indeksLayananTerpilih >= 0 && indeksLayananTerpilih < daftarHargaPaket.size()) {
            totalHarga = daftarHargaPaket.get(indeksLayananTerpilih);
        } else {
            totalHarga = 0;
        }
        tvTotalBayar.setText("Total Estimasi: Rp " + UIHelper.formatRupiah(totalHarga));
    }

    private void simpanBooking() {
        if (indeksLayananTerpilih < 0 || indeksLayananTerpilih >= daftarNamaPaket.size()) {
            Toast.makeText(this, "Pilih 1 layanan terlebih dahulu!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (tanggalTerpilih.isEmpty() || jamTerpilih.isEmpty()) {
            Toast.makeText(this, "Pilih tanggal dan sesi jam yang tersedia!", Toast.LENGTH_SHORT).show();
            return;
        }

        String paketDipilih = daftarNamaPaket.get(indeksLayananTerpilih);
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

        // 2. Validasi Jadwal Mingguan & Kuota
        int maksKuota = 2;
        try {
            String[] pTgl = tanggalTerpilih.split("-");
            Calendar calPilih = Calendar.getInstance();
            calPilih.set(Integer.parseInt(pTgl[0]), Integer.parseInt(pTgl[1]) - 1, Integer.parseInt(pTgl[2]));
            int hariIndex = calPilih.get(Calendar.DAY_OF_WEEK);

            Cursor cMinggu = db.rawQuery("SELECT nama_hari, is_tutup, kuota_per_jam " +
                            "FROM tb_jadwal_mingguan WHERE kategori=? AND hari_index=?",
                    new String[]{kategoriTerpilih, String.valueOf(hariIndex)});
            if (cMinggu.moveToFirst()) {
                String namaHari = cMinggu.getString(0);
                int isTutup = cMinggu.getInt(1);
                maksKuota = cMinggu.getInt(2);

                if (isTutup == 1) {
                    cMinggu.close();
                    Toast.makeText(this, "Layanan " + kategoriTerpilih + " tutup rutin setiap hari " + namaHari + "!", Toast.LENGTH_LONG).show();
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
            Toast.makeText(this, "Kuota sesi jam tersebut penuh. Pilih sesi lain!", Toast.LENGTH_LONG).show();
            renderSlotJam();
            return;
        }

        // 3. Hitung Nomor Antrian & Simpan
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
                new Object[]{kodeBooking, noAntrian, namaUser, kategoriTerpilih, paketDipilih, tanggalTerpilih, jamTerpilih, catatan, totalHarga});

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
