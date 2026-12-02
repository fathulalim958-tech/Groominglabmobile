package com.example.groominglabs;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.cardview.widget.CardView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DashboardUserActivity extends BaseActivity {

    TextView tvHalo, tvSubtitleHeader;
    ImageView imgHeaderBackdrop, ivHeaderIcon, btnSettingsHeader;
    FrameLayout headerUser, btnNotifHeader;
    LinearLayout llKonten;
    Button btnHome, btnOrder, btnRiwayat, btnProfil;
    DBConfig dbConfig;
    String namaUser = "Pelanggan Demo", emailUser = "";
    int tabAktif = 1; // 1=Home, 2=Tiket, 3=Riwayat, 4=Profil
    String filterRiwayat = "Semua"; // Semua, Barber, MUA
    boolean modeEditProfil = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard_user);

        dbConfig = new DBConfig(this);
        headerUser = findViewById(R.id.headerUser);
        imgHeaderBackdrop = findViewById(R.id.imgHeaderBackdrop);
        ivHeaderIcon = findViewById(R.id.ivHeaderIcon);
        btnNotifHeader = findViewById(R.id.btnNotifHeader);
        btnSettingsHeader = findViewById(R.id.btnSettingsHeader);
        tvHalo = findViewById(R.id.tvHaloUser);
        tvSubtitleHeader = findViewById(R.id.tvSubtitleUser);
        llKonten = findViewById(R.id.llKontenUser);
        btnHome = findViewById(R.id.btnMenuHomeUser);
        btnOrder = findViewById(R.id.btnMenuOrderUser);
        btnRiwayat = findViewById(R.id.btnMenuRiwayatUser);
        btnProfil = findViewById(R.id.btnMenuProfilUser);

        if (getIntent().getStringExtra("NAMA_USER") != null) {
            namaUser = getIntent().getStringExtra("NAMA_USER");
        }
        if (getIntent().getStringExtra("EMAIL_USER") != null) {
            emailUser = getIntent().getStringExtra("EMAIL_USER");
        }

        btnNotifHeader.setOnClickListener(v -> tampilkanNotifikasiDialog());
        btnSettingsHeader.setOnClickListener(v -> {
            modeEditProfil = !modeEditProfil;
            tampilkanProfil();
        });

        tampilkanHome();

        btnHome.setOnClickListener(v -> tampilkanHome());
        btnOrder.setOnClickListener(v -> tampilkanTiketAktif());
        btnRiwayat.setOnClickListener(v -> {
            filterRiwayat = "Semua";
            tampilkanRiwayat();
        });
        btnProfil.setOnClickListener(v -> {
            modeEditProfil = false;
            tampilkanProfil();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (tabAktif == 2) {
            tampilkanTiketAktif();
        } else if (tabAktif == 3) {
            tampilkanRiwayat();
        }
    }

    private void sorotTabAktif(Button tombolAktif) {
        Button[] semuaTab = {btnHome, btnOrder, btnRiwayat, btnProfil};
        for (Button b : semuaTab) {
            if (b == tombolAktif) {
                b.setTextColor(Color.WHITE);
                b.setTypeface(null, Typeface.BOLD);
                b.setBackgroundResource(R.drawable.bg_nav_item_selected);
                b.setCompoundDrawableTintList(ColorStateList.valueOf(Color.WHITE));
            } else {
                b.setTextColor(Color.parseColor("#64748B"));
                b.setTypeface(null, Typeface.NORMAL);
                b.setBackgroundColor(Color.TRANSPARENT);
                b.setCompoundDrawableTintList(ColorStateList.valueOf(Color.parseColor("#64748B")));
            }
        }
    }

    private void configureHeader(int tab, String title, String subtitle, int iconRes) {
        tvHalo.setText(title);
        if (subtitle != null && !subtitle.isEmpty()) {
            tvSubtitleHeader.setText(subtitle);
            tvSubtitleHeader.setVisibility(View.VISIBLE);
        } else {
            tvSubtitleHeader.setVisibility(View.GONE);
        }

        if (iconRes != 0) {
            ivHeaderIcon.setImageResource(iconRes);
            ivHeaderIcon.setVisibility(View.VISIBLE);
        } else {
            ivHeaderIcon.setVisibility(View.GONE);
        }

        imgHeaderBackdrop.setVisibility(tab == 1 ? View.VISIBLE : View.GONE);
        btnNotifHeader.setVisibility(tab == 1 ? View.VISIBLE : View.GONE);
        btnSettingsHeader.setVisibility(tab == 4 ? View.VISIBLE : View.GONE);

        android.view.ViewGroup.LayoutParams params = headerUser.getLayoutParams();
        params.height = dp(tab == 1 ? 148 : 108);
        headerUser.setLayoutParams(params);
    }

    private void tampilkanNotifikasiDialog() {
        SQLiteDatabase db = dbConfig.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT no_antrian, kategori, tanggal, jam, status FROM tb_booking " +
                        "WHERE nama_pelanggan=? AND status IN ('Menunggu', 'Sedang Dilayani') ORDER BY id_booking DESC LIMIT 1",
                new String[]{namaUser});
        String msg;
        if (c.moveToFirst()) {
            msg = "Antrian aktif Anda: " + c.getString(0) + " (" + c.getString(1) + ")\n" +
                    "Jadwal: " + formatTanggalIndo(c.getString(2)) + " • " + c.getString(3) + " WIB\n" +
                    "Status: " + c.getString(4);
        } else {
            msg = "Belum ada notifikasi antrian aktif. Yuk booking layanan Barbershop atau MUA Studio!";
        }
        c.close();

        new AlertDialog.Builder(this)
                .setTitle("Notifikasi GroomingLabs")
                .setMessage(msg)
                .setPositiveButton("Tutup", null)
                .show();
    }

    // ==================== TAB 1: HOME ====================
    private void tampilkanHome() {
        tabAktif = 1;
        configureHeader(1, "👋 Halo, " + namaUser + "!", "GroomingLabs - Barbershop & MUA", 0);
        sorotTabAktif(btnHome);
        llKonten.removeAllViews();

        // Section Header: "| Pilih Layanan Studio"
        LinearLayout sectionRow = new LinearLayout(this);
        sectionRow.setOrientation(LinearLayout.HORIZONTAL);
        sectionRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lpSec = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpSec.setMargins(0, dp(2), 0, dp(14));
        sectionRow.setLayoutParams(lpSec);

        View accentBar = new View(this);
        accentBar.setBackground(UIHelper.buatPillBg("#1D72E8", dp(3)));
        LinearLayout.LayoutParams lpBar = new LinearLayout.LayoutParams(dp(4), dp(18));
        lpBar.setMargins(0, 0, dp(10), 0);
        accentBar.setLayoutParams(lpBar);
        sectionRow.addView(accentBar);

        TextView judul = new TextView(this);
        judul.setText("Pilih Layanan Studio");
        judul.setTextSize(17);
        judul.setTypeface(null, Typeface.BOLD);
        judul.setTextColor(Color.parseColor("#0D214F"));
        sectionRow.addView(judul);
        llKonten.addView(sectionRow);

        // Card 1: Barbershop (Dark Navy Gradient + Scissors Icon)
        llKonten.addView(buatKartuLayananMockup(
                "Barbershop",
                "Potong rambut, cukur jenggot &\nstyling profesional",
                R.drawable.bg_card_barbershop,
                R.drawable.ic_barber_scissors,
                "#0F2B68",
                "Barber"
        ));

        // Card 2: MUA Studio (Bright Royal Blue Gradient + Brushes Icon)
        llKonten.addView(buatKartuLayananMockup(
                "MUA Studio",
                "Make up wisuda, pesta, lamaran\n& hijab-do",
                R.drawable.bg_card_mua,
                R.drawable.ic_mua_brushes,
                "#1D72E8",
                "MUA"
        ));

        // Card 3: Informasi Studio
        tampilkanKartuInfoStudio();
        UIHelper.applyAppSkin(llKonten);
    }

    private CardView buatKartuLayananMockup(String judul, String deskripsi, int bgRes, int iconRes, String ctaTextHex, String kategori) {
        CardView card = new CardView(this);
        card.setRadius(dp(22));
        card.setCardElevation(dp(5));
        card.setCardBackgroundColor(Color.TRANSPARENT);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(14));
        card.setLayoutParams(lp);

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.HORIZONTAL);
        container.setGravity(Gravity.CENTER_VERTICAL);
        container.setBackgroundResource(bgRes);
        container.setPadding(dp(18), dp(20), dp(18), dp(20));

        // Left Illustration Icon
        ImageView icon = new ImageView(this);
        icon.setImageResource(iconRes);
        LinearLayout.LayoutParams lpIcon = new LinearLayout.LayoutParams(dp(64), dp(64));
        lpIcon.setMargins(0, 0, dp(16), 0);
        icon.setLayoutParams(lpIcon);
        container.addView(icon);

        // Right Content
        LinearLayout rightCol = new LinearLayout(this);
        rightCol.setOrientation(LinearLayout.VERTICAL);
        rightCol.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvJudul = new TextView(this);
        tvJudul.setText(judul);
        tvJudul.setTextColor(Color.WHITE);
        tvJudul.setTextSize(19);
        tvJudul.setTypeface(null, Typeface.BOLD);
        rightCol.addView(tvJudul);

        TextView tvDesc = new TextView(this);
        tvDesc.setText(deskripsi);
        tvDesc.setTextColor(Color.parseColor("#E0EEFF"));
        tvDesc.setTextSize(12);
        tvDesc.setLineSpacing(dp(2), 1f);
        tvDesc.setPadding(0, dp(4), 0, dp(12));
        rightCol.addView(tvDesc);

        TextView tvCta = new TextView(this);
        tvCta.setText("Booking Sekarang  →");
        tvCta.setTextColor(Color.parseColor(ctaTextHex));
        tvCta.setTextSize(12);
        tvCta.setTypeface(null, Typeface.BOLD);
        tvCta.setBackground(UIHelper.buatPillBg("#FFFFFF", dp(20)));
        tvCta.setPadding(dp(16), dp(8), dp(16), dp(8));
        tvCta.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        rightCol.addView(tvCta);

        container.addView(rightCol);
        card.addView(container);
        card.setOnClickListener(v -> bukaFormBooking(kategori));
        return card;
    }

    private void tampilkanKartuInfoStudio() {
        String jamBuka = "09:00", jamTutup = "19:30";
        boolean isMember = false;

        SQLiteDatabase db = dbConfig.getReadableDatabase();
        Cursor cJadwal = db.rawQuery("SELECT jam_buka, jam_tutup FROM tb_jadwal WHERE id_jadwal=1", null);
        if (cJadwal.moveToFirst()) {
            jamBuka = cJadwal.getString(0);
            jamTutup = cJadwal.getString(1);
        }
        cJadwal.close();

        Cursor cUser = db.rawQuery("SELECT is_member FROM tb_pengguna WHERE nama=?", new String[]{namaUser});
        if (cUser.moveToFirst()) {
            isMember = (cUser.getInt(0) == 1);
        }
        cUser.close();

        CardView cardInfo = new CardView(this);
        cardInfo.setRadius(dp(20));
        cardInfo.setCardElevation(dp(3));
        cardInfo.setCardBackgroundColor(Color.WHITE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(2), 0, dp(10));
        cardInfo.setLayoutParams(lp);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(16), dp(18), dp(16));

        TextView tvTitle = new TextView(this);
        tvTitle.setText("Informasi Studio");
        tvTitle.setTextColor(Color.parseColor("#0D214F"));
        tvTitle.setTextSize(15);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setPadding(0, 0, 0, dp(12));
        box.addView(tvTitle);

        // Row 1: Jam Operasional
        box.addView(buatInfoRow(
                R.drawable.ic_clock_blue,
                "Jam Operasional",
                jamBuka + " – " + jamTutup + " WIB",
                true
        ));

        View div = new View(this);
        div.setBackgroundColor(Color.parseColor("#EDF2FA"));
        LinearLayout.LayoutParams lpDiv = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        lpDiv.setMargins(0, dp(10), 0, dp(10));
        div.setLayoutParams(lpDiv);
        box.addView(div);

        // Row 2: Status Akun
        box.addView(buatInfoRow(
                R.drawable.ic_star_gold,
                "Status Akun",
                isMember ? "Member Aktif (Diskon 10% Otomatis)" : "Pelanggan Reguler",
                false
        ));

        cardInfo.addView(box);
        llKonten.addView(cardInfo);
    }

    private LinearLayout buatInfoRow(int iconRes, String label, String value, boolean showChevron) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        ImageView iv = new ImageView(this);
        iv.setImageResource(iconRes);
        LinearLayout.LayoutParams lpIv = new LinearLayout.LayoutParams(dp(22), dp(22));
        lpIv.setMargins(0, 0, dp(12), 0);
        iv.setLayoutParams(lpIv);
        row.addView(iv);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvLabel = new TextView(this);
        tvLabel.setText(label);
        tvLabel.setTextColor(Color.parseColor("#64748B"));
        tvLabel.setTextSize(11);
        texts.addView(tvLabel);

        TextView tvVal = new TextView(this);
        tvVal.setText(value);
        tvVal.setTextColor(Color.parseColor("#0D214F"));
        tvVal.setTextSize(13);
        tvVal.setTypeface(null, Typeface.BOLD);
        texts.addView(tvVal);
        row.addView(texts);

        if (showChevron) {
            ImageView chev = new ImageView(this);
            chev.setImageResource(R.drawable.ic_chevron_right);
            row.addView(chev, new LinearLayout.LayoutParams(dp(18), dp(18)));
        }
        return row;
    }

    private void bukaFormBooking(String kategori) {
        Intent i = new Intent(this, BookingActivity.class);
        i.putExtra("NAMA_USER", namaUser);
        i.putExtra("KATEGORI", kategori);
        startActivity(i);
    }

    // ==================== TAB 2: TIKET ====================
    private void tampilkanTiketAktif() {
        tabAktif = 2;
        configureHeader(2, "Tiket", null, R.drawable.ic_nav_ticket);
        sorotTabAktif(btnOrder);
        llKonten.removeAllViews();

        SQLiteDatabase db = dbConfig.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id_booking, kode_booking, no_antrian, kategori, nama_paket, tanggal, jam, total_bayar, status, catatan " +
                        "FROM tb_booking WHERE nama_pelanggan=? AND status IN ('Menunggu', 'Sedang Dilayani') ORDER BY id_booking DESC",
                new String[]{namaUser});

        if (c.getCount() == 0) {
            llKonten.addView(UIHelper.buatKartuKosong(this,
                    "Belum ada tiket antrian aktif.\nSilakan buat booking di menu Home."));
            Button btnBookNow = new Button(this);
            btnBookNow.setText("Booking Sekarang  →");
            btnBookNow.setAllCaps(false);
            btnBookNow.setTextColor(Color.WHITE);
            btnBookNow.setTypeface(null, Typeface.BOLD);
            btnBookNow.setBackgroundResource(R.drawable.bg_btn_navy_pill);
            LinearLayout.LayoutParams lpBtn = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(50));
            lpBtn.setMargins(0, dp(16), 0, 0);
            btnBookNow.setLayoutParams(lpBtn);
            btnBookNow.setOnClickListener(v -> tampilkanHome());
            llKonten.addView(btnBookNow);
            c.close();
            UIHelper.applyAppSkin(llKonten);
            return;
        }

        while (c.moveToNext()) {
            int idBooking = c.getInt(0);
            String kode = c.getString(1);
            String antrian = c.getString(2);
            String kat = c.getString(3);
            String paket = c.getString(4);
            String tgl = c.getString(5);
            String jam = c.getString(6);
            int total = c.getInt(7);
            String status = c.getString(8);
            String catatan = c.getString(9);

            // Query currently served queue for this category & date
            String sedangDilayani = "-";
            Cursor cServe = db.rawQuery("SELECT no_antrian FROM tb_booking WHERE kategori=? AND tanggal=? AND status='Sedang Dilayani' ORDER BY id_booking ASC LIMIT 1",
                    new String[]{kat, tgl});
            if (cServe.moveToFirst()) {
                sedangDilayani = cServe.getString(0);
            } else if ("Sedang Dilayani".equals(status)) {
                sedangDilayani = antrian;
            }
            cServe.close();

            // 1. Hero Queue Card + Overlapping "Saat ini dilayani" Pill
            FrameLayout heroWrapper = new FrameLayout(this);
            LinearLayout.LayoutParams lpWrap = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lpWrap.setMargins(0, 0, 0, dp(14));
            heroWrapper.setLayoutParams(lpWrap);

            CardView heroCard = new CardView(this);
            heroCard.setRadius(dp(24));
            heroCard.setCardElevation(dp(6));
            heroCard.setCardBackgroundColor(Color.TRANSPARENT);
            FrameLayout.LayoutParams lpHero = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
            lpHero.setMargins(0, 0, 0, dp(26));
            heroCard.setLayoutParams(lpHero);

            LinearLayout heroBox = new LinearLayout(this);
            heroBox.setOrientation(LinearLayout.VERTICAL);
            heroBox.setGravity(Gravity.CENTER_HORIZONTAL);
            heroBox.setBackgroundResource(R.drawable.bg_card_ticket_hero);
            heroBox.setPadding(dp(20), dp(22), dp(20), dp(42));

            LinearLayout titleRow = new LinearLayout(this);
            titleRow.setOrientation(LinearLayout.HORIZONTAL);
            titleRow.setGravity(Gravity.CENTER);
            ImageView ivPeople = new ImageView(this);
            ivPeople.setImageResource(R.drawable.ic_people_white);
            LinearLayout.LayoutParams lpP = new LinearLayout.LayoutParams(dp(22), dp(22));
            lpP.setMargins(0, 0, dp(8), 0);
            titleRow.addView(ivPeople, lpP);

            TextView tvLabel = new TextView(this);
            tvLabel.setText("No. Antrian Anda");
            tvLabel.setTextColor(Color.parseColor("#E0EEFF"));
            tvLabel.setTextSize(15);
            tvLabel.setTypeface(null, Typeface.BOLD);
            titleRow.addView(tvLabel);
            heroBox.addView(titleRow);

            TextView tvAntrian = new TextView(this);
            tvAntrian.setText(antrian);
            tvAntrian.setTextColor(Color.WHITE);
            tvAntrian.setTextSize(46);
            tvAntrian.setTypeface(null, Typeface.BOLD);
            tvAntrian.setPadding(0, dp(4), 0, 0);
            heroBox.addView(tvAntrian);

            heroCard.addView(heroBox);
            heroWrapper.addView(heroCard);

            // Overlapping "Saat ini dilayani" Pill Card
            CardView pillServe = new CardView(this);
            pillServe.setRadius(dp(22));
            pillServe.setCardElevation(dp(6));
            pillServe.setCardBackgroundColor(Color.parseColor("#EDF4FF"));
            FrameLayout.LayoutParams lpPill = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
            lpPill.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            pillServe.setLayoutParams(lpPill);

            LinearLayout pillInner = new LinearLayout(this);
            pillInner.setOrientation(LinearLayout.VERTICAL);
            pillInner.setGravity(Gravity.CENTER);
            pillInner.setPadding(dp(28), dp(10), dp(28), dp(10));

            LinearLayout serveLabelRow = new LinearLayout(this);
            serveLabelRow.setOrientation(LinearLayout.HORIZONTAL);
            serveLabelRow.setGravity(Gravity.CENTER);
            ImageView ivClk = new ImageView(this);
            ivClk.setImageResource(R.drawable.ic_clock_blue);
            LinearLayout.LayoutParams lpC = new LinearLayout.LayoutParams(dp(15), dp(15));
            lpC.setMargins(0, 0, dp(6), 0);
            serveLabelRow.addView(ivClk, lpC);

            TextView tvServeLbl = new TextView(this);
            tvServeLbl.setText("Saat ini dilayani");
            tvServeLbl.setTextColor(Color.parseColor("#475569"));
            tvServeLbl.setTextSize(12);
            serveLabelRow.addView(tvServeLbl);
            pillInner.addView(serveLabelRow);

            TextView tvServeNo = new TextView(this);
            tvServeNo.setText(sedangDilayani);
            tvServeNo.setTextColor(Color.parseColor("#0D214F"));
            tvServeNo.setTextSize(17);
            tvServeNo.setTypeface(null, Typeface.BOLD);
            pillInner.addView(tvServeNo);

            pillServe.addView(pillInner);
            heroWrapper.addView(pillServe);
            llKonten.addView(heroWrapper);

            // 2. Ice-Blue Info Banner
            LinearLayout infoBanner = new LinearLayout(this);
            infoBanner.setOrientation(LinearLayout.HORIZONTAL);
            infoBanner.setGravity(Gravity.CENTER_VERTICAL);
            infoBanner.setBackgroundResource(R.drawable.bg_info_banner);
            infoBanner.setPadding(dp(14), dp(12), dp(14), dp(12));
            LinearLayout.LayoutParams lpBanner = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lpBanner.setMargins(0, 0, 0, dp(16));
            infoBanner.setLayoutParams(lpBanner);

            ImageView ivInfo = new ImageView(this);
            ivInfo.setImageResource(R.drawable.ic_info_blue);
            LinearLayout.LayoutParams lpInf = new LinearLayout.LayoutParams(dp(22), dp(22));
            lpInf.setMargins(0, 0, dp(10), 0);
            infoBanner.addView(ivInfo, lpInf);

            TextView tvNotice = new TextView(this);
            tvNotice.setText("Mohon datang 2 nomor sebelum nomor antrian Anda.");
            tvNotice.setTextColor(Color.parseColor("#0D214F"));
            tvNotice.setTextSize(12);
            tvNotice.setTypeface(null, Typeface.BOLD);
            infoBanner.addView(tvNotice);
            llKonten.addView(infoBanner);

            // 3. Detail Tiket Header & White Card
            TextView tvDetTitle = new TextView(this);
            tvDetTitle.setText("Detail Tiket");
            tvDetTitle.setTextColor(Color.parseColor("#0D214F"));
            tvDetTitle.setTextSize(16);
            tvDetTitle.setTypeface(null, Typeface.BOLD);
            tvDetTitle.setPadding(dp(2), 0, 0, dp(10));
            llKonten.addView(tvDetTitle);

            CardView cardDet = new CardView(this);
            cardDet.setRadius(dp(20));
            cardDet.setCardElevation(dp(3));
            cardDet.setCardBackgroundColor(Color.WHITE);
            LinearLayout.LayoutParams lpDet = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lpDet.setMargins(0, 0, 0, dp(14));
            cardDet.setLayoutParams(lpDet);

            LinearLayout detBox = new LinearLayout(this);
            detBox.setOrientation(LinearLayout.VERTICAL);
            detBox.setPadding(dp(18), dp(16), dp(18), dp(16));

            detBox.addView(buatInfoRow(R.drawable.ic_calendar_blue, "Tanggal", formatTanggalIndo(tgl), false));
            detBox.addView(buatSpacer(dp(12)));
            detBox.addView(buatInfoRow(R.drawable.ic_clock_blue, "Jam", jam + " WIB", false));
            detBox.addView(buatSpacer(dp(12)));
            detBox.addView(buatInfoRow(R.drawable.ic_people_blue, "Layanan", paket, false));

            cardDet.addView(detBox);
            llKonten.addView(cardDet);

            // 4. Outlined "Lihat Detail" Pill Button
            Button btnDetail = new Button(this);
            btnDetail.setText("Lihat Detail");
            btnDetail.setAllCaps(false);
            btnDetail.setTextColor(Color.parseColor("#0F2B68"));
            btnDetail.setTextSize(13);
            btnDetail.setTypeface(null, Typeface.BOLD);
            btnDetail.setBackgroundResource(R.drawable.bg_btn_outline_pill);
            LinearLayout.LayoutParams lpBtnDet = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(48));
            lpBtnDet.setMargins(0, 0, 0, dp(22));
            btnDetail.setLayoutParams(lpBtnDet);
            btnDetail.setOnClickListener(v -> {
                AlertDialog.Builder builder = new AlertDialog.Builder(this)
                        .setTitle("Detail Tiket " + antrian)
                        .setMessage("Kode Booking: " + kode + "\n" +
                                "Kategori: " + ("MUA".equals(kat) ? "MUA Studio" : "Barbershop") + "\n" +
                                "Layanan: " + paket + "\n" +
                                "Tanggal: " + formatTanggalIndo(tgl) + "\n" +
                                "Jam: " + jam + " WIB\n" +
                                "Status: " + status + "\n" +
                                "Total: Rp " + UIHelper.formatRupiah(total) +
                                (catatan != null && !catatan.isEmpty() ? "\nCatatan: " + catatan : ""))
                        .setPositiveButton("Tutup", null);
                if ("Menunggu".equals(status)) {
                    builder.setNegativeButton("Batalkan Pesanan", (d, w) -> {
                        SQLiteDatabase dbW = dbConfig.getWritableDatabase();
                        dbW.execSQL("UPDATE tb_booking SET status='Dibatalkan' WHERE id_booking=?", new Object[]{idBooking});
                        Toast.makeText(this, "Pesanan " + antrian + " dibatalkan", Toast.LENGTH_SHORT).show();
                        tampilkanTiketAktif();
                    });
                }
                builder.show();
            });
            llKonten.addView(btnDetail);
        }
        c.close();
        UIHelper.applyAppSkin(llKonten);
    }

    // ==================== TAB 3: RIWAYAT ====================
    private void tampilkanRiwayat() {
        tabAktif = 3;
        configureHeader(3, "Riwayat", null, R.drawable.ic_nav_history);
        sorotTabAktif(btnRiwayat);
        llKonten.removeAllViews();

        // Filter Pill Row: Semua | Barbershop | MUA
        LinearLayout filterRow = new LinearLayout(this);
        filterRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lpFilter = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpFilter.setMargins(0, dp(2), 0, dp(16));
        filterRow.setLayoutParams(lpFilter);

        filterRow.addView(buatFilterPill("Semua", "Semua"));
        filterRow.addView(buatFilterPill("Barbershop", "Barber"));
        filterRow.addView(buatFilterPill("MUA", "MUA"));
        llKonten.addView(filterRow);

        SQLiteDatabase db = dbConfig.getReadableDatabase();
        Cursor c;
        if ("Semua".equals(filterRiwayat)) {
            c = db.rawQuery("SELECT no_antrian, kategori, nama_paket, tanggal, jam, total_bayar, status " +
                            "FROM tb_booking WHERE nama_pelanggan=? AND status IN ('Selesai', 'Dibatalkan') ORDER BY id_booking DESC",
                    new String[]{namaUser});
        } else {
            c = db.rawQuery("SELECT no_antrian, kategori, nama_paket, tanggal, jam, total_bayar, status " +
                            "FROM tb_booking WHERE nama_pelanggan=? AND kategori=? AND status IN ('Selesai', 'Dibatalkan') ORDER BY id_booking DESC",
                    new String[]{namaUser, filterRiwayat});
        }

        if (c.getCount() == 0) {
            llKonten.addView(UIHelper.buatKartuKosong(this, "Belum ada riwayat transaksi untuk filter ini."));
        }

        while (c.moveToNext()) {
            String noAntrian = c.getString(0);
            String kat = c.getString(1);
            String paket = c.getString(2);
            String tgl = c.getString(3);
            String jam = c.getString(4);
            int total = c.getInt(5);
            String statusStr = c.getString(6);

            CardView card = new CardView(this);
            card.setRadius(dp(18));
            card.setCardElevation(dp(3));
            card.setCardBackgroundColor(Color.WHITE);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, dp(12));
            card.setLayoutParams(lp);

            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(dp(14), dp(14), dp(14), dp(14));

            // Thumbnail photo
            CardView thumbnailCard = new CardView(this);
            thumbnailCard.setRadius(dp(14));
            thumbnailCard.setCardElevation(0);
            ImageView thumbnail = new ImageView(this);
            thumbnail.setImageResource("MUA".equals(kat) ? R.drawable.photo_mua : R.drawable.photo_barbershop);
            thumbnail.setScaleType(ImageView.ScaleType.CENTER_CROP);
            thumbnailCard.addView(thumbnail, new CardView.LayoutParams(
                    CardView.LayoutParams.MATCH_PARENT, CardView.LayoutParams.MATCH_PARENT));
            item.addView(thumbnailCard, new LinearLayout.LayoutParams(dp(60), dp(60)));

            // Center text
            LinearLayout details = new LinearLayout(this);
            details.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            detailsParams.setMargins(dp(12), 0, dp(8), 0);
            item.addView(details, detailsParams);

            TextView title = new TextView(this);
            title.setText("MUA".equals(kat) ? "MUA Studio" : "Barbershop");
            title.setTextColor(Color.parseColor("#0D214F"));
            title.setTextSize(15);
            title.setTypeface(null, Typeface.BOLD);
            details.addView(title);

            TextView tvDate = new TextView(this);
            tvDate.setText(formatTanggalIndo(tgl) + " - " + (jam != null ? jam : ""));
            tvDate.setTextColor(Color.parseColor("#64748B"));
            tvDate.setTextSize(11);
            tvDate.setPadding(0, dp(3), 0, 0);
            details.addView(tvDate);

            TextView tvAntri = new TextView(this);
            tvAntri.setText(noAntrian);
            tvAntri.setTextColor(Color.parseColor("#475569"));
            tvAntri.setTextSize(12);
            tvAntri.setTypeface(null, Typeface.BOLD);
            tvAntri.setPadding(0, dp(3), 0, 0);
            details.addView(tvAntri);

            // Top-right Status Pill Badge
            TextView badge = new TextView(this);
            badge.setText(statusStr);
            boolean selesai = "Selesai".equals(statusStr);
            badge.setTextColor(Color.parseColor(selesai ? "#15803D" : "#DC2626"));
            badge.setBackground(UIHelper.buatPillBg(selesai ? "#DCFCE7" : "#FEE2E2", dp(14)));
            badge.setTextSize(11);
            badge.setTypeface(null, Typeface.BOLD);
            badge.setPadding(dp(12), dp(5), dp(12), dp(5));
            LinearLayout.LayoutParams lpBadge = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lpBadge.gravity = Gravity.TOP;
            item.addView(badge, lpBadge);

            card.addView(item);
            card.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setTitle(("MUA".equals(kat) ? "MUA Studio" : "Barbershop") + " (" + noAntrian + ")")
                    .setMessage("Layanan: " + paket + "\nTanggal: " + formatTanggalIndo(tgl) + " • " + jam + " WIB\n" +
                            "Total: Rp " + UIHelper.formatRupiah(total) + "\nStatus: " + statusStr)
                    .setPositiveButton("Tutup", null)
                    .show());
            llKonten.addView(card);
        }
        c.close();
        UIHelper.applyAppSkin(llKonten);
    }

    private TextView buatFilterPill(String label, String value) {
        TextView pill = new TextView(this);
        pill.setText(label);
        pill.setTextSize(12);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(dp(18), dp(9), dp(18), dp(9));
        boolean active = value.equals(filterRiwayat);
        pill.setBackgroundResource(active ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
        pill.setTextColor(active ? Color.WHITE : Color.parseColor("#0D214F"));
        pill.setTypeface(null, active ? Typeface.BOLD : Typeface.NORMAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, dp(10), 0);
        pill.setLayoutParams(lp);
        pill.setOnClickListener(v -> {
            filterRiwayat = value;
            tampilkanRiwayat();
        });
        return pill;
    }

    // ==================== TAB 4: PROFIL ====================
    private void tampilkanProfil() {
        tabAktif = 4;
        configureHeader(4, "Profil", null, R.drawable.ic_nav_profile);
        sorotTabAktif(btnProfil);
        llKonten.removeAllViews();

        SQLiteDatabase db = dbConfig.getReadableDatabase();
        Cursor c;
        if (!emailUser.isEmpty()) {
            c = db.rawQuery("SELECT id_pengguna, nama, email, no_hp, role, is_member FROM tb_pengguna WHERE email=?", new String[]{emailUser});
        } else {
            c = db.rawQuery("SELECT id_pengguna, nama, email, no_hp, role, is_member FROM tb_pengguna WHERE nama=?", new String[]{namaUser});
        }

        if (c.moveToFirst()) {
            int idUser = c.getInt(0);
            String namaSaatIni = c.getString(1);
            String emailSaatIni = c.getString(2);
            String hpSaatIni = c.getString(3);
            int isMember = c.getInt(5);

            if (!modeEditProfil) {
                // 1. Profile Summary Card
                CardView cardProfile = new CardView(this);
                cardProfile.setRadius(dp(20));
                cardProfile.setCardElevation(dp(3));
                cardProfile.setCardBackgroundColor(Color.WHITE);
                LinearLayout.LayoutParams lpProf = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lpProf.setMargins(0, 0, 0, dp(14));
                cardProfile.setLayoutParams(lpProf);

                LinearLayout rowProf = new LinearLayout(this);
                rowProf.setOrientation(LinearLayout.HORIZONTAL);
                rowProf.setGravity(Gravity.CENTER_VERTICAL);
                rowProf.setPadding(dp(16), dp(16), dp(16), dp(16));

                // Circular Avatar
                FrameLayout avatarCircle = new FrameLayout(this);
                avatarCircle.setBackground(UIHelper.buatPillBg("#D7E6FA", dp(28)));
                ImageView ivAvatar = new ImageView(this);
                ivAvatar.setImageResource(R.drawable.ic_user_blue);
                ivAvatar.setImageTintList(ColorStateList.valueOf(Color.parseColor("#0F2B68")));
                FrameLayout.LayoutParams lpAvImg = new FrameLayout.LayoutParams(dp(34), dp(34));
                lpAvImg.gravity = Gravity.CENTER;
                avatarCircle.addView(ivAvatar, lpAvImg);
                LinearLayout.LayoutParams lpAv = new LinearLayout.LayoutParams(dp(56), dp(56));
                lpAv.setMargins(0, 0, dp(14), 0);
                rowProf.addView(avatarCircle, lpAv);

                // Name + Email + Member Badge
                LinearLayout colInfo = new LinearLayout(this);
                colInfo.setOrientation(LinearLayout.VERTICAL);
                colInfo.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

                TextView tvName = new TextView(this);
                tvName.setText(namaSaatIni);
                tvName.setTextColor(Color.parseColor("#0D214F"));
                tvName.setTextSize(17);
                tvName.setTypeface(null, Typeface.BOLD);
                colInfo.addView(tvName);

                TextView tvMail = new TextView(this);
                tvMail.setText(emailSaatIni);
                tvMail.setTextColor(Color.parseColor("#64748B"));
                tvMail.setTextSize(12);
                tvMail.setPadding(0, dp(2), 0, dp(6));
                colInfo.addView(tvMail);

                TextView tvMemberPill = new TextView(this);
                tvMemberPill.setText(isMember == 1 ? "★  Member Aktif" : "Pelanggan Reguler");
                tvMemberPill.setTextColor(Color.parseColor("#0F2B68"));
                tvMemberPill.setTextSize(11);
                tvMemberPill.setTypeface(null, Typeface.BOLD);
                tvMemberPill.setBackgroundResource(R.drawable.bg_member_badge);
                tvMemberPill.setPadding(dp(10), dp(4), dp(10), dp(4));
                tvMemberPill.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
                colInfo.addView(tvMemberPill);
                rowProf.addView(colInfo);

                ImageView chevProf = new ImageView(this);
                chevProf.setImageResource(R.drawable.ic_chevron_right);
                rowProf.addView(chevProf, new LinearLayout.LayoutParams(dp(20), dp(20)));

                cardProfile.addView(rowProf);
                cardProfile.setOnClickListener(v -> {
                    modeEditProfil = true;
                    tampilkanProfil();
                });
                llKonten.addView(cardProfile);

                // 2. Member Premium Gradient Banner Card
                CardView memberCard = new CardView(this);
                memberCard.setRadius(dp(20));
                memberCard.setCardElevation(dp(4));
                memberCard.setCardBackgroundColor(Color.TRANSPARENT);
                LinearLayout.LayoutParams lpMember = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lpMember.setMargins(0, 0, 0, dp(14));
                memberCard.setLayoutParams(lpMember);

                LinearLayout memberBox = new LinearLayout(this);
                memberBox.setGravity(Gravity.CENTER_VERTICAL);
                memberBox.setOrientation(LinearLayout.HORIZONTAL);
                memberBox.setBackgroundResource(R.drawable.bg_card_member_premium);
                memberBox.setPadding(dp(18), dp(18), dp(18), dp(18));

                ImageView ivCrown = new ImageView(this);
                ivCrown.setImageResource(R.drawable.ic_crown_gold);
                LinearLayout.LayoutParams lpCrown = new LinearLayout.LayoutParams(dp(34), dp(34));
                lpCrown.setMargins(0, 0, dp(14), 0);
                memberBox.addView(ivCrown, lpCrown);

                LinearLayout memberDetails = new LinearLayout(this);
                memberDetails.setOrientation(LinearLayout.VERTICAL);
                memberDetails.setLayoutParams(new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

                TextView memberTitle = new TextView(this);
                memberTitle.setText(isMember == 1 ? "Member Premium" : "Jadi Member Premium");
                memberTitle.setTextColor(Color.WHITE);
                memberTitle.setTextSize(15);
                memberTitle.setTypeface(null, Typeface.BOLD);
                memberDetails.addView(memberTitle);

                TextView memberDesc = new TextView(this);
                memberDesc.setText(isMember == 1
                        ? "Diskon 10% untuk semua layanan"
                        : "Aktifkan member untuk diskon 10%");
                memberDesc.setTextColor(Color.parseColor("#D8E8FF"));
                memberDesc.setTextSize(11);
                memberDesc.setPadding(0, dp(3), 0, 0);
                memberDetails.addView(memberDesc);
                memberBox.addView(memberDetails);

                ImageView ivGift = new ImageView(this);
                ivGift.setImageResource(R.drawable.ic_gift_blue);
                memberBox.addView(ivGift, new LinearLayout.LayoutParams(dp(38), dp(38)));

                memberCard.addView(memberBox);
                llKonten.addView(memberCard);

                // 3. Menu List Card (Informasi Akun, Riwayat Transaksi, Pusat Bantuan, Tentang Aplikasi)
                CardView menuCard = new CardView(this);
                menuCard.setRadius(dp(20));
                menuCard.setCardElevation(dp(3));
                menuCard.setCardBackgroundColor(Color.WHITE);
                LinearLayout.LayoutParams lpMenu = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lpMenu.setMargins(0, 0, 0, dp(14));
                menuCard.setLayoutParams(lpMenu);

                LinearLayout menuList = new LinearLayout(this);
                menuList.setOrientation(LinearLayout.VERTICAL);
                menuList.setPadding(dp(16), dp(6), dp(16), dp(6));

                menuList.addView(buatProfileMenuItem(R.drawable.ic_user_blue, "Informasi Akun", () -> {
                    modeEditProfil = true;
                    tampilkanProfil();
                }));
                menuList.addView(buatDivider());
                menuList.addView(buatProfileMenuItem(R.drawable.ic_receipt_blue, "Riwayat Transaksi", () -> {
                    filterRiwayat = "Semua";
                    tampilkanRiwayat();
                }));
                menuList.addView(buatDivider());
                menuList.addView(buatProfileMenuItem(R.drawable.ic_help_blue, "Pusat Bantuan", () ->
                        new AlertDialog.Builder(this)
                                .setTitle("Pusat Bantuan")
                                .setMessage("Butuh bantuan terkait booking atau antrian?\n\nWhatsApp Admin: 0812-0000-001\nJam Layanan: 09:00 – 19:30 WIB")
                                .setPositiveButton("Tutup", null)
                                .show()
                ));
                menuList.addView(buatDivider());
                menuList.addView(buatProfileMenuItem(R.drawable.ic_info_blue, "Tentang Aplikasi", () ->
                        new AlertDialog.Builder(this)
                                .setTitle("Tentang GroomingLabs")
                                .setMessage("GroomingLabs - Barbershop & MUA Studio\nVersi 2.0\n\nAplikasi pemesanan layanan perawatan rambut dan tata rias profesional dengan sistem antrian real-time.")
                                .setPositiveButton("Tutup", null)
                                .show()
                ));

                menuCard.addView(menuList);
                llKonten.addView(menuCard);

                // 4. Soft Red "Keluar" Pill Button
                LinearLayout btnLogout = new LinearLayout(this);
                btnLogout.setOrientation(LinearLayout.HORIZONTAL);
                btnLogout.setGravity(Gravity.CENTER);
                btnLogout.setBackgroundResource(R.drawable.bg_btn_logout_soft);
                btnLogout.setClickable(true);
                btnLogout.setFocusable(true);
                LinearLayout.LayoutParams lpLogout = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(50));
                lpLogout.setMargins(0, dp(2), 0, dp(8));
                btnLogout.setLayoutParams(lpLogout);

                ImageView ivOut = new ImageView(this);
                ivOut.setImageResource(R.drawable.ic_logout_red);
                LinearLayout.LayoutParams lpOut = new LinearLayout.LayoutParams(dp(20), dp(20));
                lpOut.setMargins(0, 0, dp(8), 0);
                btnLogout.addView(ivOut, lpOut);

                TextView tvOut = new TextView(this);
                tvOut.setText("Keluar");
                tvOut.setTextColor(Color.parseColor("#DC2626"));
                tvOut.setTextSize(14);
                tvOut.setTypeface(null, Typeface.BOLD);
                btnLogout.addView(tvOut);

                btnLogout.setOnClickListener(v -> {
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                });
                llKonten.addView(btnLogout);

            } else {
                // ===== MODE EDIT PROFIL =====
                CardView cardEdit = new CardView(this);
                cardEdit.setRadius(dp(20));
                cardEdit.setCardElevation(dp(4));
                cardEdit.setCardBackgroundColor(Color.WHITE);
                LinearLayout.LayoutParams lpCard = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lpCard.setMargins(0, 0, 0, dp(16));
                cardEdit.setLayoutParams(lpCard);

                LinearLayout box = new LinearLayout(this);
                box.setOrientation(LinearLayout.VERTICAL);
                box.setPadding(dp(20), dp(20), dp(20), dp(20));

                TextView tvJudul = new TextView(this);
                tvJudul.setText("Informasi Akun");
                tvJudul.setTextColor(Color.parseColor("#0D214F"));
                tvJudul.setTextSize(18);
                tvJudul.setTypeface(null, Typeface.BOLD);
                box.addView(tvJudul);

                box.addView(buatLabel("Nama Lengkap"));
                EditText etNama = buatInput(namaSaatIni, "Nama Lengkap", InputType.TYPE_CLASS_TEXT);
                box.addView(etNama);

                box.addView(buatLabel("Email"));
                EditText etEmail = buatInput(emailSaatIni, "Alamat Email", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
                box.addView(etEmail);

                box.addView(buatLabel("No. WhatsApp"));
                EditText etHp = buatInput(hpSaatIni != null ? hpSaatIni : "", "Nomor WhatsApp", InputType.TYPE_CLASS_PHONE);
                box.addView(etHp);

                box.addView(buatLabel("Kata Sandi Baru (Opsional)"));
                EditText etPassBaru = buatInput("", "Kosongkan jika tidak ingin mengubah",
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                box.addView(etPassBaru);

                LinearLayout rowBtn = new LinearLayout(this);
                rowBtn.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams lpRow = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lpRow.setMargins(0, dp(20), 0, 0);
                rowBtn.setLayoutParams(lpRow);

                Button btnBatal = new Button(this);
                btnBatal.setText("Batal");
                btnBatal.setAllCaps(false);
                btnBatal.setTextColor(Color.parseColor("#0F2B68"));
                btnBatal.setBackgroundResource(R.drawable.bg_btn_outline_pill);
                LinearLayout.LayoutParams lpBatal = new LinearLayout.LayoutParams(0, dp(48), 1f);
                lpBatal.setMargins(0, 0, dp(8), 0);
                btnBatal.setLayoutParams(lpBatal);
                btnBatal.setOnClickListener(v -> {
                    modeEditProfil = false;
                    tampilkanProfil();
                });
                rowBtn.addView(btnBatal);

                Button btnSimpan = new Button(this);
                btnSimpan.setText("Simpan");
                btnSimpan.setAllCaps(false);
                btnSimpan.setTextColor(Color.WHITE);
                btnSimpan.setTypeface(null, Typeface.BOLD);
                btnSimpan.setBackgroundResource(R.drawable.bg_btn_navy_pill);
                LinearLayout.LayoutParams lpSimpan = new LinearLayout.LayoutParams(0, dp(48), 1f);
                btnSimpan.setLayoutParams(lpSimpan);

                btnSimpan.setOnClickListener(v -> {
                    String namaBaru = etNama.getText().toString().trim();
                    String emailBaru = etEmail.getText().toString().trim();
                    String hpBaru = etHp.getText().toString().trim();
                    String passBaru = etPassBaru.getText().toString().trim();

                    if (namaBaru.isEmpty() || emailBaru.isEmpty()) {
                        Toast.makeText(this, "Nama dan Email tidak boleh kosong!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    try {
                        SQLiteDatabase dbW = dbConfig.getWritableDatabase();
                        if (passBaru.isEmpty()) {
                            dbW.execSQL("UPDATE tb_pengguna SET nama=?, email=?, no_hp=? WHERE id_pengguna=?",
                                    new Object[]{namaBaru, emailBaru, hpBaru, idUser});
                        } else {
                            dbW.execSQL("UPDATE tb_pengguna SET nama=?, email=?, no_hp=?, password=? WHERE id_pengguna=?",
                                    new Object[]{namaBaru, emailBaru, hpBaru, passBaru, idUser});
                        }

                        if (!namaBaru.equals(namaUser)) {
                            dbW.execSQL("UPDATE tb_booking SET nama_pelanggan=? WHERE nama_pelanggan=?",
                                    new Object[]{namaBaru, namaUser});
                        }

                        namaUser = namaBaru;
                        emailUser = emailBaru;
                        modeEditProfil = false;
                        Toast.makeText(this, "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show();
                        tampilkanProfil();
                    } catch (Exception e) {
                        Toast.makeText(this, "Email sudah digunakan akun lain!", Toast.LENGTH_SHORT).show();
                    }
                });
                rowBtn.addView(btnSimpan);
                box.addView(rowBtn);

                cardEdit.addView(box);
                llKonten.addView(cardEdit);
            }
            UIHelper.applyAppSkin(llKonten);
        }
        c.close();
    }

    private LinearLayout buatProfileMenuItem(int iconRes, String title, Runnable onClick) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(2), dp(14), dp(2), dp(14));
        row.setClickable(true);
        row.setFocusable(true);

        ImageView iv = new ImageView(this);
        iv.setImageResource(iconRes);
        LinearLayout.LayoutParams lpIv = new LinearLayout.LayoutParams(dp(22), dp(22));
        lpIv.setMargins(0, 0, dp(14), 0);
        row.addView(iv, lpIv);

        TextView tv = new TextView(this);
        tv.setText(title);
        tv.setTextColor(Color.parseColor("#0D214F"));
        tv.setTextSize(14);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(tv);

        ImageView chev = new ImageView(this);
        chev.setImageResource(R.drawable.ic_chevron_right);
        row.addView(chev, new LinearLayout.LayoutParams(dp(18), dp(18)));

        row.setOnClickListener(v -> onClick.run());
        return row;
    }

    private View buatDivider() {
        View div = new View(this);
        div.setBackgroundColor(Color.parseColor("#EEF3FA"));
        div.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));
        return div;
    }

    private View buatSpacer(int heightPx) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, heightPx));
        return v;
    }

    private TextView buatLabel(String teks) {
        TextView tv = new TextView(this);
        tv.setText(teks);
        tv.setTextSize(12);
        tv.setTextColor(Color.parseColor("#64748B"));
        tv.setPadding(dp(4), dp(12), 0, dp(4));
        return tv;
    }

    private EditText buatInput(String nilaiAwal, String hint, int inputType) {
        EditText et = new EditText(this);
        et.setText(nilaiAwal);
        et.setHint(hint);
        et.setInputType(inputType);
        et.setTextSize(14);
        et.setTextColor(Color.parseColor("#0D214F"));
        et.setBackgroundResource(R.drawable.bg_input_surface);
        et.setPadding(dp(14), dp(12), dp(14), dp(12));
        return et;
    }

    private String formatTanggalIndo(String rawDate) {
        if (rawDate == null || rawDate.isEmpty()) return "-";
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
