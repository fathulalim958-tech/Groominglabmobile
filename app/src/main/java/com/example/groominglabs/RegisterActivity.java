package com.example.groominglabs;

import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    EditText etNama, etEmail, etHp, etPass;
    Button btnDaftar, btnKembali;
    DBConfig dbConfig;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbConfig = new DBConfig(this);
        etNama = findViewById(R.id.etNamaReg);
        etEmail = findViewById(R.id.etEmailReg);
        etHp = findViewById(R.id.etHpReg);
        etPass = findViewById(R.id.etPassReg);
        btnDaftar = findViewById(R.id.btnDaftarSubmit);
        btnKembali = findViewById(R.id.btnKembaliLoginReg);

        btnDaftar.setOnClickListener(v -> {
            String nama = etNama.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String hp = etHp.getText().toString().trim();
            String pass = etPass.getText().toString().trim();

            if (nama.isEmpty() || email.isEmpty() || hp.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Lengkapi semua data!", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                SQLiteDatabase db = dbConfig.getWritableDatabase();
                db.execSQL("INSERT INTO tb_pengguna (nama, email, no_hp, password, role) VALUES (?, ?, ?, ?, 'pelanggan')",
                        new Object[]{nama, email, hp, pass});
                Toast.makeText(this, "Registrasi berhasil! Silakan login.", Toast.LENGTH_SHORT).show();
                finish();
            } catch (Exception e) {
                Toast.makeText(this, "Email sudah terdaftar!", Toast.LENGTH_SHORT).show();
            }
        });

        btnKembali.setOnClickListener(v -> finish());
    }
}