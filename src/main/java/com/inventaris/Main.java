
package com.inventaris;

import com.inventaris.config.Database;

public class Main {

    public static void main(String[] args) {

        System.out.println(
            "=== SISTEM INVENTARIS BARANG ELEKTRONIK ===");

        Database.initializeDatabase();

        System.out.println("R5-6 KELOMPOK 4 PBO");
    }
}
