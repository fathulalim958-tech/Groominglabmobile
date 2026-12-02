package com.example.groominglabs;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;

public class MainActivity extends BaseActivity {

    EditText etEmail, etPassword;
    Button btnLogin;
    LinearLayout btnQuickUser, btnQuickKasir, btnQuickAdmin;
    TextView tvLupaPassword, tvDaftarAkun;
    ImageButton btnTogglePassword;
    boolean passwordVisible = false;
    DBConfig dbConfig;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbConfig = new DBConfig(this);
        etEmail = findViewById(R.id.etEmailLogin);
        etPassword = findViewById(R.id.etPasswordLogin);
        btnLogin = findViewById(R.id.btnLogin);
        tvLupaPassword = findViewById(R.id.tvLupaPassword);
        tvDaftarAkun = findViewById(R.id.tvDaftarAkun);
        btnTogglePassword = findViewById(R.id.btnTogglePassword);

        btnQuickUser = findViewById(R.id.btnQuickUser);
        btnQuickKasir = findViewById(R.id.btnQuickKasir);
        btnQuickAdmin = findViewById(R.id.btnQuickAdmin);

        btnLogin.setOnClickListener(v -> prosesLogin());

        btnTogglePassword.setOnClickListener(v -> {
            passwordVisible = !passwordVisible;
            if (passwordVisible) {
                etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                btnTogglePassword.setContentDescription("Sembunyikan kata sandi");
            } else {
                etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                btnTogglePassword.setContentDescription("Tampilkan kata sandi");
            }
            etPassword.setSelection(etPassword.getText().length());
        });

        // Quick Login 1-Klik
        btnQuickUser.setOnClickListener(v -> {
            etEmail.setText("user@groominglabs.com");
            etPassword.setText("user123");
            prosesLogin();
        });

        btnQuickKasir.setOnClickListener(v -> {
            etEmail.setText("kasir@groominglabs.com");
            etPassword.setText("kasir123");
            prosesLogin();
        });

        btnQuickAdmin.setOnClickListener(v -> {
            etEmail.setText("admin@groominglabs.com");
            etPassword.setText("admin123");
            prosesLogin();
        });

        tvLupaPassword.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LupaPasswordActivity.class);
            intent.putExtra("EMAIL_INPUT", etEmail.getText().toString().trim());
            startActivity(intent);
        });

        tvDaftarAkun.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, RegisterActivity.class))
        );
    }

    private void prosesLogin() {
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();

        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Email dan Kata Sandi wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbConfig.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT nama, role FROM tb_pengguna WHERE email=? AND password=?",
                new String[]{email, pass}
        );

        if (cursor.moveToFirst()) {
            String nama = cursor.getString(0);
            String role = cursor.getString(1);
            cursor.close();

            Toast.makeText(this, "Selamat datang, " + nama, Toast.LENGTH_SHORT).show();

            Intent intent;
            if (role.equals("admin")) {
                intent = new Intent(this, DashboardAdminActivity.class);
            } else if (role.equals("kasir")) {
                intent = new Intent(this, DashboardKasirActivity.class);
            } else {
                intent = new Intent(this, DashboardUserActivity.class);
            }
            intent.putExtra("NAMA_USER", nama);
            intent.putExtra("EMAIL_USER", email);
            startActivity(intent);
            finish();
        } else {
            cursor.close();
            Toast.makeText(this, "Email atau Kata Sandi salah!", Toast.LENGTH_SHORT).show();
        }
    }
}