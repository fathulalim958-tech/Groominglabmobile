package com.example.groominglabs;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LupaPasswordActivity extends AppCompatActivity {

    EditText etEmail, etPassBaru;
    Button btnSimpan, btnKembali;
    DBConfig dbConfig;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lupa_password);

        dbConfig = new DBConfig(this);
        etEmail = findViewById(R.id.etEmailReset);
        etPassBaru = findViewById(R.id.etPassBaruReset);
        btnSimpan = findViewById(R.id.btnSimpanPassBaru);
        btnKembali = findViewById(R.id.btnKembaliLoginReset);

        // Tangkap data email dari Intent halaman Login (jika ada)
        String emailDariLogin = getIntent().getStringExtra("EMAIL_INPUT");
        if (emailDariLogin != null) {
            etEmail.setText(emailDariLogin);
        }

        btnSimpan.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String passBaru = etPassBaru.getText().toString().trim();

            if (email.isEmpty() || passBaru.isEmpty()) {
                Toast.makeText(this, "Email dan Kata Sandi Baru wajib diisi!", Toast.LENGTH_SHORT).show();
                return;
            }

            SQLiteDatabase db = dbConfig.getWritableDatabase();
            Cursor c = db.rawQuery("SELECT id_pengguna FROM tb_pengguna WHERE email=?", new String[]{email});
            if (c.moveToFirst()) {
                c.close();
                db.execSQL("UPDATE tb_pengguna SET password=? WHERE email=?", new Object[]{passBaru, email});
                Toast.makeText(this, "Kata sandi berhasil diperbarui!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                c.close();
                Toast.makeText(this, "Email tidak ditemukan!", Toast.LENGTH_SHORT).show();
            }
        });

        btnKembali.setOnClickListener(v -> finish());
    }
}