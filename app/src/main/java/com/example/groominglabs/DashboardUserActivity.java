package com.example.groominglabs;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class DashboardUserActivity extends AppCompatActivity {

    TextView tvHalo;
    LinearLayout llKonten;
    Button btnHome, btnOrder, btnRiwayat, btnProfil;
    DBConfig dbConfig;
    String namaUser = "Pelanggan", emailUser = "";
    int tabAktif = 1; // 1=Home, 2=Tiket, 3=Riwayat, 4=Profil
    boolean modeEditProfil = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard_user);

        dbConfig = new DBConfig(this);
        tvHalo = findViewById(R.id.tvHaloUser);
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
        tvHalo.setText("Halo, " + namaUser + "!");

        tampilkanHome();

        btnHome.setOnClickListener(v -> tampilkanHome());
        btnOrder.setOnClickListener(v -> tampilkanTiketAktif());
        btnRiwayat.setOnClickListener(v -> tampilkanRiwayat());
        btnProfil.setOnClickListener(v -> {
            modeEditProfil = false;
            tampilkanProfil();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (tabAktif == 2) tampilkanTiketAktif();
    }

    private void sorotTabAktif(Button tombolAktif) {
        Button[] semuaTab = {btnHome, btnOrder, btnRiwayat, btnProfil};
        for (Button b : semuaTab) {
            if (b == tombolAktif) {
                b.setTextColor(Color.parseColor("#F59E0B"));
                b.setTypeface(null, Typeface.BOLD);
            } else {
                b.setTextColor(Color.parseColor("#94A3B8"));
                b.setTypeface(null, Typeface.NORMAL);
            }
        }
    }

    private void tampilkanHome() {
        tabAktif = 1;
        sorotTabAktif(btnHome);
        llKonten.removeAllViews();

        TextView judul = new TextView(this);
        judul.setText("Pilih Layanan Studio");
        judul.setTextSize(17);
        judul.setTypeface(null, Typeface.BOLD);
        judul.setTextColor(Color.parseColor("#0F294A"));
        judul.setPadding(4, 0, 0, 20);
        llKonten.addView(judul);

        llKonten.addView(buatKartuLayanan(
                "✂️  Barbershop",
                "Potong rambut, cukur jenggot & styling profesional",
                "Booking Sekarang →",
                "#0F294A",
                "#CBD5E1",
                "Barber"
        ));

        llKonten.addView(buatKartuLayanan(
                "💄  MUA Studio",
                "Make up wisuda, pesta, lamaran & hijab-do",
                "Booking Sekarang →",
                "#0284C7",
                "#E0F2FE",
                "MUA"
        ));

        tampilkanKartuInfoStudio();
    }

    private CardView buatKartuLayanan(String judul, String deskripsi, String cta, String warnaBg, String warnaSub, String kategori) {
        CardView card = new CardView(this);
        card.setRadius(36f);
        card.setCardElevation(8f);
        card.setCardBackgroundColor(Color.parseColor(warnaBg));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, 28);
        card.setLayoutParams(lp);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(44, 40, 44, 40);

        TextView tvJudul = new TextView(this);
        tvJudul.setText(judul);
        tvJudul.setTextColor(Color.WHITE);
        tvJudul.setTextSize(19);
        tvJudul.setTypeface(null, Typeface.BOLD);
        box.addView(tvJudul);

        TextView tvDesc = new TextView(this);
        tvDesc.setText(deskripsi);
        tvDesc.setTextColor(Color.parseColor(warnaSub));
        tvDesc.setTextSize(13);
        tvDesc.setPadding(0, 10, 0, 22);
        box.addView(tvDesc);

        TextView tvCta = new TextView(this);
        tvCta.setText(cta);
        tvCta.setTextColor(Color.parseColor("#F59E0B"));
        tvCta.setTextSize(13);
        tvCta.setTypeface(null, Typeface.BOLD);
        box.addView(tvCta);

        card.addView(box);
        card.setOnClickListener(v -> bukaFormBooking(kategori));
        return card;
    }

    private void tampilkanKartuInfoStudio() {
        String jamBuka = "09:00", jamTutup = "21:00";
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
        cardInfo.setRadius(32f);
        cardInfo.setCardElevation(4f);
        cardInfo.setCardBackgroundColor(Color.WHITE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 8, 0, 16);
        cardInfo.setLayoutParams(lp);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(40, 34, 40, 34);

        TextView tvTitle = new TextView(this);
        tvTitle.setText("Informasi Studio");
        tvTitle.setTextColor(Color.parseColor("#0F294A"));
        tvTitle.setTextSize(15);
        tvTitle.setTypeface(null, Typeface.BOLD);
        box.addView(tvTitle);

        TextView tvDetail = new TextView(this);
        tvDetail.setPadding(0, 14, 0, 0);
        tvDetail.setTextSize(13);
        tvDetail.setTextColor(Color.parseColor("#475569"));
        tvDetail.setLineSpacing(8f, 1f);
        tvDetail.setText(
                "🕒  Jam Operasional: " + jamBuka + " – " + jamTutup + " WIB\n" +
                        "⭐  Status Akun: " + (isMember ? "Member Aktif (Diskon 10% Otomatis)" : "Pelanggan Reguler")
        );
        box.addView(tvDetail);

        cardInfo.addView(box);
        llKonten.addView(cardInfo);
    }

    private void bukaFormBooking(String kategori) {
        Intent i = new Intent(this, BookingActivity.class);
        i.putExtra("NAMA_USER", namaUser);
        i.putExtra("KATEGORI", kategori);
        startActivity(i);
    }

    private void tampilkanTiketAktif() {
        tabAktif = 2;
        sorotTabAktif(btnOrder);
        llKonten.removeAllViews();

        SQLiteDatabase db = dbConfig.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id_booking, kode_booking, no_antrian, kategori, nama_paket, tanggal, jam, total_bayar, status " +
                        "FROM tb_booking WHERE nama_pelanggan=? AND status IN ('Menunggu', 'Sedang Dilayani') ORDER BY id_booking DESC",
                new String[]{namaUser});

        if (c.getCount() == 0) {
            llKonten.addView(UIHelper.buatKartuKosong(this, "Belum ada tiket antrean aktif.\nSilakan buat booking di menu Home."));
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

            CardView card = new CardView(this);
            card.setRadius(32f);
            card.setCardElevation(6f);
            card.setCardBackgroundColor(Color.WHITE);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, 24);
            card.setLayoutParams(lp);

            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(36, 32, 36, 32);

            TextView tvAntrian = new TextView(this);
            tvAntrian.setText(antrian + "  •  " + kat);
            tvAntrian.setTextColor(Color.parseColor("#0F294A"));
            tvAntrian.setTextSize(18);
            tvAntrian.setTypeface(null, Typeface.BOLD);
            box.addView(tvAntrian);

            TextView tvInfo = new TextView(this);
            tvInfo.setPadding(0, 12, 0, 16);
            tvInfo.setLineSpacing(6f, 1f);
            tvInfo.setText("Kode: " + kode + "  |  Status: " + status + "\n" +
                    "Jadwal: " + tgl + " pukul " + jam + "\n" +
                    "Layanan: " + paket + "\n" +
                    "Total: Rp " + UIHelper.formatRupiah(total));
            tvInfo.setTextColor(Color.parseColor("#334155"));
            box.addView(tvInfo);

            if ("Menunggu".equals(status)) {
                Button btnBatal = new Button(this);
                btnBatal.setText("Batalkan Pesanan");
                btnBatal.setAllCaps(false);
                btnBatal.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#EF4444")));
                btnBatal.setTextColor(Color.WHITE);
                btnBatal.setOnClickListener(v -> {
                    SQLiteDatabase dbW = dbConfig.getWritableDatabase();
                    dbW.execSQL("UPDATE tb_booking SET status='Dibatalkan' WHERE id_booking=?", new Object[]{idBooking});
                    Toast.makeText(this, "Pesanan " + antrian + " dibatalkan", Toast.LENGTH_SHORT).show();
                    tampilkanTiketAktif();
                });
                box.addView(btnBatal);
            }

            card.addView(box);
            llKonten.addView(card);
        }
        c.close();
    }

    private void tampilkanRiwayat() {
        tabAktif = 3;
        sorotTabAktif(btnRiwayat);
        llKonten.removeAllViews();

        SQLiteDatabase db = dbConfig.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT no_antrian, kategori, nama_paket, tanggal, total_bayar, status " +
                        "FROM tb_booking WHERE nama_pelanggan=? AND status IN ('Selesai', 'Dibatalkan') ORDER BY id_booking DESC",
                new String[]{namaUser});

        if (c.getCount() == 0) {
            llKonten.addView(UIHelper.buatKartuKosong(this, "Belum ada riwayat transaksi selesai/batal."));
        }

        while (c.moveToNext()) {
            CardView card = new CardView(this);
            card.setRadius(28f);
            card.setCardElevation(4f);
            card.setCardBackgroundColor(Color.WHITE);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, 18);
            card.setLayoutParams(lp);

            TextView item = new TextView(this);
            item.setPadding(36, 28, 36, 28);
            item.setLineSpacing(6f, 1f);
            item.setTextColor(Color.parseColor("#334155"));
            item.setText("[" + c.getString(5) + "]  " + c.getString(0) + " • " + c.getString(1) + "\n" +
                    c.getString(2) + "\n" + c.getString(3) + " — Rp " + UIHelper.formatRupiah(c.getInt(4)));
            card.addView(item);
            llKonten.addView(card);
        }
        c.close();
    }

    private void tampilkanProfil() {
        tabAktif = 4;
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
            String role = c.getString(4);
            int isMember = c.getInt(5);

            String memberText = (isMember == 1) ? "⭐ Member Aktif (Diskon 10%)" : "Pelanggan Reguler";

            CardView card = new CardView(this);
            card.setRadius(32f);
            card.setCardElevation(5f);
            card.setCardBackgroundColor(Color.WHITE);
            LinearLayout.LayoutParams lpCard = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lpCard.setMargins(0, 0, 0, 24);
            card.setLayoutParams(lpCard);

            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(40, 36, 40, 36);

            if (!modeEditProfil) {
                // ===== MODE LIHAT PROFIL (DEFAULT) =====
                TextView tvJudul = new TextView(this);
                tvJudul.setText("Profil Akun");
                tvJudul.setTextColor(Color.parseColor("#0F294A"));
                tvJudul.setTextSize(18);
                tvJudul.setTypeface(null, Typeface.BOLD);
                box.addView(tvJudul);

                TextView tvBadge = new TextView(this);
                tvBadge.setText(role.toUpperCase() + "  •  " + memberText);
                tvBadge.setTextColor(Color.parseColor("#0284C7"));
                tvBadge.setTextSize(12);
                tvBadge.setTypeface(null, Typeface.BOLD);
                tvBadge.setPadding(0, 6, 0, 24);
                box.addView(tvBadge);

                TextView tvDetail = new TextView(this);
                tvDetail.setTextSize(14);
                tvDetail.setLineSpacing(12f, 1f);
                tvDetail.setTextColor(Color.parseColor("#334155"));
                tvDetail.setText(
                        "Nama Lengkap\n" + namaSaatIni + "\n\n" +
                                "Email\n" + emailSaatIni + "\n\n" +
                                "No. WhatsApp\n" + (hpSaatIni != null && !hpSaatIni.isEmpty() ? hpSaatIni : "-")
                );
                box.addView(tvDetail);

                Button btnBukaEdit = new Button(this);
                btnBukaEdit.setText("✏️  Edit Profil");
                btnBukaEdit.setAllCaps(false);
                btnBukaEdit.setTextColor(Color.WHITE);
                btnBukaEdit.setTypeface(null, Typeface.BOLD);
                btnBukaEdit.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#0F294A")));
                LinearLayout.LayoutParams lpEdit = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lpEdit.setMargins(0, 28, 0, 0);
                btnBukaEdit.setLayoutParams(lpEdit);
                btnBukaEdit.setOnClickListener(v -> {
                    modeEditProfil = true;
                    tampilkanProfil();
                });
                box.addView(btnBukaEdit);

            } else {
                // ===== MODE EDIT PROFIL =====
                TextView tvJudul = new TextView(this);
                tvJudul.setText("Edit Profil Akun");
                tvJudul.setTextColor(Color.parseColor("#0F294A"));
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
                lpRow.setMargins(0, 24, 0, 0);
                rowBtn.setLayoutParams(lpRow);

                Button btnBatal = new Button(this);
                btnBatal.setText("Batal");
                btnBatal.setAllCaps(false);
                btnBatal.setTextColor(Color.WHITE);
                btnBatal.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#64748B")));
                LinearLayout.LayoutParams lpBatal = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                lpBatal.setMargins(0, 0, 12, 0);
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
                btnSimpan.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#0284C7")));
                LinearLayout.LayoutParams lpSimpan = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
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
                        tvHalo.setText("Halo, " + namaUser + "!");
                        modeEditProfil = false;
                        Toast.makeText(this, "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show();
                        tampilkanProfil();
                    } catch (Exception e) {
                        Toast.makeText(this, "Email sudah digunakan akun lain!", Toast.LENGTH_SHORT).show();
                    }
                });
                rowBtn.addView(btnSimpan);

                box.addView(rowBtn);
            }

            card.addView(box);
            llKonten.addView(card);

            if (!modeEditProfil) {
                Button btnLogout = new Button(this);
                btnLogout.setText("Logout dari Akun");
                btnLogout.setAllCaps(false);
                btnLogout.setTextColor(Color.WHITE);
                btnLogout.setTypeface(null, Typeface.BOLD);
                btnLogout.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#EF4444")));
                LinearLayout.LayoutParams lpLogout = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 130);
                lpLogout.setMargins(0, 4, 0, 16);
                btnLogout.setLayoutParams(lpLogout);
                btnLogout.setOnClickListener(v -> {
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                });
                llKonten.addView(btnLogout);
            }
        }
        c.close();
    }

    private TextView buatLabel(String teks) {
        TextView tv = new TextView(this);
        tv.setText(teks);
        tv.setTextSize(12);
        tv.setTextColor(Color.parseColor("#64748B"));
        tv.setPadding(4, 14, 0, 4);
        return tv;
    }

    private EditText buatInput(String nilaiAwal, String hint, int inputType) {
        EditText et = new EditText(this);
        et.setText(nilaiAwal);
        et.setHint(hint);
        et.setInputType(inputType);
        et.setTextSize(14);
        et.setTextColor(Color.parseColor("#0F172A"));
        et.setBackgroundResource(android.R.drawable.edit_text);
        et.setPadding(24, 20, 24, 20);
        return et;
    }
}
