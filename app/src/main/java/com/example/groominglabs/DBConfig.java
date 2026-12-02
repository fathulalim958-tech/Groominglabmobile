package com.example.groominglabs;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBConfig extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "groominglabs.db";
    private static final int DATABASE_VERSION = 3;

    public DBConfig(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Tabel Pengguna
        db.execSQL("CREATE TABLE tb_pengguna (" +
                "id_pengguna INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nama TEXT, " +
                "email TEXT UNIQUE, " +
                "no_hp TEXT, " +
                "password TEXT, " +
                "role TEXT, " +
                "is_member INTEGER DEFAULT 0)");

        // 2. Tabel Layanan
        db.execSQL("CREATE TABLE tb_layanan (" +
                "id_layanan INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "kategori TEXT, " +
                "nama_paket TEXT, " +
                "harga INTEGER, " +
                "durasi_menit INTEGER, " +
                "status_aktif INTEGER DEFAULT 1)");

        // 3. Tabel Booking & Antrean
        db.execSQL("CREATE TABLE tb_booking (" +
                "id_booking INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "kode_booking TEXT, " +
                "no_antrian TEXT, " +
                "nama_pelanggan TEXT, " +
                "kategori TEXT, " +
                "nama_paket TEXT, " +
                "tanggal TEXT, " +
                "jam TEXT, " +
                "catatan TEXT, " +
                "total_bayar INTEGER, " +
                "status TEXT)");

        // 4. Tabel Ringkasan Jadwal Default (untuk Info Dashboard User)
        db.execSQL("CREATE TABLE tb_jadwal (" +
                "id_jadwal INTEGER PRIMARY KEY, " +
                "jam_buka TEXT, " +
                "jam_tutup TEXT, " +
                "kuota_per_jam INTEGER)");

        // 5. Tabel Jadwal Mingguan Per Kategori (hari_index: 1=Minggu .. 7=Sabtu)
        db.execSQL("CREATE TABLE tb_jadwal_mingguan (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "kategori TEXT, " +
                "hari_index INTEGER, " +
                "nama_hari TEXT, " +
                "jam_buka TEXT, " +
                "jam_tutup TEXT, " +
                "is_tutup INTEGER DEFAULT 0, " +
                "kuota_per_jam INTEGER DEFAULT 2)");

        // 6. Tabel Hari Libur Khusus
        db.execSQL("CREATE TABLE tb_hari_libur (" +
                "id_libur INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "tanggal TEXT UNIQUE, " +
                "keterangan TEXT)");

        // Seed Akun Default
        db.execSQL("INSERT INTO tb_pengguna (nama, email, no_hp, password, role, is_member) VALUES " +
                "('Administrator', 'admin@groominglabs.com', '08120000001', 'admin123', 'admin', 0), " +
                "('Kasir Front-Desk', 'kasir@groominglabs.com', '08120000002', 'kasir123', 'kasir', 0), " +
                "('Pelanggan Demo', 'user@groominglabs.com', '08120000003', 'user123', 'pelanggan', 1)");

        // Seed Katalog Layanan
        db.execSQL("INSERT INTO tb_layanan (kategori, nama_paket, harga, durasi_menit) VALUES " +
                "('Barber', 'Gentlemen Cut', 35000, 30), " +
                "('Barber', 'Hair Wash & Styling', 20000, 15), " +
                "('Barber', 'Gentlemen Shaving', 25000, 20), " +
                "('MUA', 'Graduation Make Up', 250000, 60), " +
                "('MUA', 'Party Soft Makeup', 180000, 45)");

        // Seed Jadwal Default
        db.execSQL("INSERT INTO tb_jadwal (id_jadwal, jam_buka, jam_tutup, kuota_per_jam) VALUES (1, '09:00', '19:30', 2)");

        // Seed Jadwal Mingguan (Barber & MUA)
        String[] hari = {"Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"};
        String[] kategoriList = {"Barber", "MUA"};
        for (String kat : kategoriList) {
            for (int i = 0; i < hari.length; i++) {
                int tutup = (i == 0) ? 1 : 0; // Minggu default Tutup
                String jamTutup = (i == 0) ? "18:00" : "19:30";
                db.execSQL("INSERT INTO tb_jadwal_mingguan (kategori, hari_index, nama_hari, jam_buka, jam_tutup, is_tutup, kuota_per_jam) " +
                        "VALUES (?, ?, ?, '09:00', ?, ?, 2)", new Object[]{kat, i + 1, hari[i], jamTutup, tutup});
            }
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS tb_pengguna");
        db.execSQL("DROP TABLE IF EXISTS tb_layanan");
        db.execSQL("DROP TABLE IF EXISTS tb_booking");
        db.execSQL("DROP TABLE IF EXISTS tb_jadwal");
        db.execSQL("DROP TABLE IF EXISTS tb_jadwal_mingguan");
        db.execSQL("DROP TABLE IF EXISTS tb_hari_libur");
        onCreate(db);
    }
}