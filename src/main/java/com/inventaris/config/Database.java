/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.inventaris.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.IOException;

public class Database {

    private static final Path DB_FOLDER =
            Paths.get(System.getProperty("user.home"),
                    "InventarisElektronik");

    private static final Path DB_PATH =
            DB_FOLDER.resolve("inventaris.db");

    private static final String DB_URL =
            "jdbc:sqlite:" + DB_PATH.toAbsolutePath();

    public static Connection getConnection()
            throws SQLException {

        try {
            Files.createDirectories(DB_FOLDER);
        } catch (IOException e) {
            throw new SQLException(
                    "folder database gagal", e);
        }

        Connection conn =
                DriverManager.getConnection(DB_URL);

        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            conn.close();
            throw e;
        }

        return conn;
    }

    public static void initializeDatabase() {

        String sqlKategori = """
            CREATE TABLE IF NOT EXISTS kategori (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nama_kategori TEXT NOT NULL UNIQUE
            )
            """;

        String sqlBarang = """
            CREATE TABLE IF NOT EXISTS barang (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                kode_barang TEXT NOT NULL UNIQUE,
                nama_barang TEXT NOT NULL,
                kategori_id INTEGER NOT NULL,
                merk TEXT,
                stok INTEGER NOT NULL DEFAULT 0
                    CHECK (stok >= 0),
                harga INTEGER NOT NULL DEFAULT 0
                    CHECK (harga >= 0),
                lokasi TEXT,
                FOREIGN KEY (kategori_id)
                    REFERENCES kategori(id)
            )
            """;

        String sqlBarangMasuk = """
            CREATE TABLE IF NOT EXISTS barang_masuk (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                barang_id INTEGER NOT NULL,
                jumlah INTEGER NOT NULL
                    CHECK (jumlah > 0),
                tanggal TEXT NOT NULL DEFAULT
                    (datetime('now','localtime')),
                keterangan TEXT,
                FOREIGN KEY (barang_id)
                    REFERENCES barang(id)
            )
            """;

        String sqlBarangKeluar = """
            CREATE TABLE IF NOT EXISTS barang_keluar (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                barang_id INTEGER NOT NULL,
                jumlah INTEGER NOT NULL
                    CHECK (jumlah > 0),
                tanggal TEXT NOT NULL DEFAULT
                    (datetime('now','localtime')),
                keterangan TEXT,
                FOREIGN KEY (barang_id)
                    REFERENCES barang(id)
            )
            """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(sqlKategori);
            stmt.execute(sqlBarang);
            stmt.execute(sqlBarangMasuk);
            stmt.execute(sqlBarangKeluar);
            
            
            stmt.executeUpdate("""
                INSERT OR IGNORE INTO kategori
                (id, nama_kategori)
                VALUES
                (1, 'Laptop'),
                (2, 'Monitor'),
                (3, 'Printer'),
                (4, 'Keyboard'),
                (5, 'Mouse'),
                (6, 'Lainnya')
                """);


            System.out.println("Koneksi SQLite bisa");
            System.out.println("Tabel berhasil dimuat");
            System.out.println("Lokasi: " + DB_PATH);

        } catch (SQLException e) {
            System.err.println(
                    "Database error: " + e.getMessage());
            throw new IllegalStateException(
                    "database gagal dimulai", e);
        }
    }
}
