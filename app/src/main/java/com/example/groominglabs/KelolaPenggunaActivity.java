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
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class KelolaPenggunaActivity extends BaseActivity {

    CardView cardFormKasir;
    EditText etNama, etEmail, etHp, etPass;
    Button btnBukaFormKasir, btnSimpanKasir, btnBatalKasir, btnKembali;
    Button btnFilterSemua, btnFilterAdmin, btnFilterKasir, btnFilterPelanggan;
    LinearLayout llDaftarPengguna;
    DBConfig dbConfig;
    String filterRole = "SEMUA";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kelola_pengguna);

        dbConfig = new DBConfig(this);
        cardFormKasir = findViewById(R.id.cardFormKasir);
        btnBukaFormKasir = findViewById(R.id.btnBukaFormKasir);
        etNama = findViewById(R.id.etNamaKasirBaru);
        etEmail = findViewById(R.id.etEmailKasirBaru);
        etHp = findViewById(R.id.etHpKasirBaru);
        etPass = findViewById(R.id.etPassKasirBaru);
        btnSimpanKasir = findViewById(R.id.btnSimpanKasirBaru);
        btnBatalKasir = findViewById(R.id.btnBatalKasirBaru);
        btnKembali = findViewById(R.id.btnKembaliPengguna);
        llDaftarPengguna = findViewById(R.id.llDaftarPenggunaAdmin);

        btnFilterSemua = findViewById(R.id.btnFilterSemuaUser);
        btnFilterAdmin = findViewById(R.id.btnFilterAdminUser);
        btnFilterKasir = findViewById(R.id.btnFilterKasirUser);
        btnFilterPelanggan = findViewById(R.id.btnFilterPelangganUser);

        btnBukaFormKasir.setOnClickListener(v -> tampilkanForm(true));
        btnBatalKasir.setOnClickListener(v -> {
            bersihkanForm();
            tampilkanForm(false);
        });

        btnFilterSemua.setOnClickListener(v -> {
            filterRole = "SEMUA";
            sorotFilterAktif(btnFilterSemua);
            muatPengguna();
        });
        btnFilterAdmin.setOnClickListener(v -> {
            filterRole = "admin";
            sorotFilterAktif(btnFilterAdmin);
            muatPengguna();
        });
        btnFilterKasir.setOnClickListener(v -> {
            filterRole = "kasir";
            sorotFilterAktif(btnFilterKasir);
            muatPengguna();
        });
        btnFilterPelanggan.setOnClickListener(v -> {
            filterRole = "pelanggan";
            sorotFilterAktif(btnFilterPelanggan);
            muatPengguna();
        });

        sorotFilterAktif(btnFilterSemua);
        muatPengguna();

        btnSimpanKasir.setOnClickListener(v -> tambahKasir());
        btnKembali.setOnClickListener(v -> finish());
    }

    private void tampilkanForm(boolean tampil) {
        cardFormKasir.setVisibility(tampil ? View.VISIBLE : View.GONE);
        btnBukaFormKasir.setVisibility(tampil ? View.GONE : View.VISIBLE);
    }

    private void bersihkanForm() {
        etNama.setText("");
        etEmail.setText("");
        etHp.setText("");
        etPass.setText("");
    }

    private void sorotFilterAktif(Button tombolAktif) {
        Button[] semuaFilter = {btnFilterSemua, btnFilterAdmin, btnFilterKasir, btnFilterPelanggan};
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

    private void tambahKasir() {
        String nama = etNama.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String hp = etHp.getText().toString().trim();
        String pass = etPass.getText().toString().trim();

        if (nama.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Nama, Email, dan Sandi kasir wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            SQLiteDatabase db = dbConfig.getWritableDatabase();
            db.execSQL("INSERT INTO tb_pengguna (nama, email, no_hp, password, role, is_member) VALUES (?, ?, ?, ?, 'kasir', 0)",
                    new Object[]{nama, email, hp, pass});
            Toast.makeText(this, "Akun Kasir berhasil ditambahkan!", Toast.LENGTH_SHORT).show();
            bersihkanForm();
            tampilkanForm(false);
            muatPengguna();
        } catch (Exception e) {
            Toast.makeText(this, "Email sudah digunakan!", Toast.LENGTH_SHORT).show();
        }
    }

    private void muatPengguna() {
        llDaftarPengguna.removeAllViews();
        SQLiteDatabase db = dbConfig.getReadableDatabase();

        Cursor c;
        if (filterRole.equals("SEMUA")) {
            c = db.rawQuery("SELECT id_pengguna, nama, email, no_hp, role, is_member FROM tb_pengguna ORDER BY role ASC, id_pengguna DESC", null);
        } else {
            c = db.rawQuery("SELECT id_pengguna, nama, email, no_hp, role, is_member FROM tb_pengguna WHERE role=? ORDER BY id_pengguna DESC",
                    new String[]{filterRole});
        }

        if (c.getCount() == 0) {
            llDaftarPengguna.addView(UIHelper.buatKartuKosong(this, "Belum ada akun untuk kategori ini."));
        }

        while (c.moveToNext()) {
            int id = c.getInt(0);
            String nama = c.getString(1);
            String email = c.getString(2);
            String hp = c.getString(3);
            String role = c.getString(4);
            int isMember = c.getInt(5);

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

            TextView tvRoleBadge = new TextView(this);
            tvRoleBadge.setText(role.toUpperCase());
            tvRoleBadge.setTextSize(11);
            tvRoleBadge.setTypeface(null, Typeface.BOLD);
            tvRoleBadge.setPadding(22, 8, 22, 8);
            if ("admin".equals(role)) {
                tvRoleBadge.setBackground(UIHelper.buatPillBg("#FEF3C7", 40f));
                tvRoleBadge.setTextColor(Color.parseColor("#B45309"));
            } else if ("kasir".equals(role)) {
                tvRoleBadge.setBackground(UIHelper.buatPillBg("#E0F2FE", 40f));
                tvRoleBadge.setTextColor(Color.parseColor("#0369A1"));
            } else {
                tvRoleBadge.setBackground(UIHelper.buatPillBg("#F1F5F9", 40f));
                tvRoleBadge.setTextColor(Color.parseColor("#475569"));
            }
            rowTop.addView(tvRoleBadge);
            box.addView(rowTop);

            String infoMember = "";
            if ("pelanggan".equals(role)) {
                infoMember = (isMember == 1) ? "\n⭐ Member Aktif (Diskon 10%)" : "\nStatus: Pelanggan Reguler";
            }

            TextView tvInfo = new TextView(this);
            tvInfo.setText(email + "\nHP: " + (hp != null && !hp.isEmpty() ? hp : "-") + infoMember);
            tvInfo.setTextColor(Color.parseColor("#475569"));
            tvInfo.setTextSize(13);
            tvInfo.setLineSpacing(6f, 1f);
            tvInfo.setPadding(0, 10, 0, 14);
            box.addView(tvInfo);

            if (!"admin".equals(role)) {
                LinearLayout rowBtn = new LinearLayout(this);
                rowBtn.setOrientation(LinearLayout.HORIZONTAL);

                if ("pelanggan".equals(role)) {
                    Button btnMember = new Button(this);
                    btnMember.setText(isMember == 1 ? "Cabut Member" : "Jadikan Member");
                    btnMember.setAllCaps(false);
                    btnMember.setTextColor(Color.parseColor("#0F294A"));
                    btnMember.setTypeface(null, Typeface.BOLD);
                    btnMember.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F59E0B")));
                    LinearLayout.LayoutParams lpM = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.3f);
                    lpM.setMargins(0, 0, 12, 0);
                    btnMember.setLayoutParams(lpM);
                    btnMember.setOnClickListener(v -> {
                        int statusBaru = (isMember == 1) ? 0 : 1;
                        SQLiteDatabase dbW = dbConfig.getWritableDatabase();
                        dbW.execSQL("UPDATE tb_pengguna SET is_member=? WHERE id_pengguna=?", new Object[]{statusBaru, id});
                        Toast.makeText(this, "Status Member diperbarui!", Toast.LENGTH_SHORT).show();
                        muatPengguna();
                    });
                    rowBtn.addView(btnMember);
                }

                Button btnHapus = new Button(this);
                btnHapus.setText("Hapus Akun");
                btnHapus.setAllCaps(false);
                btnHapus.setTextColor(Color.WHITE);
                btnHapus.setTypeface(null, Typeface.BOLD);
                btnHapus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#EF4444")));
                btnHapus.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                btnHapus.setOnClickListener(v -> {
                    SQLiteDatabase dbW = dbConfig.getWritableDatabase();
                    dbW.execSQL("DELETE FROM tb_pengguna WHERE id_pengguna=?", new Object[]{id});
                    Toast.makeText(this, "Akun dihapus!", Toast.LENGTH_SHORT).show();
                    muatPengguna();
                });
                rowBtn.addView(btnHapus);

                box.addView(rowBtn);
            }

            card.addView(box);
            llDaftarPengguna.addView(card);
        }
        c.close();
        UIHelper.applyAppSkin(llDaftarPengguna);
    }
}
