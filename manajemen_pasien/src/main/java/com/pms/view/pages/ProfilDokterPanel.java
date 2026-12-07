package com.pms.view.pages;

import java.util.function.Consumer;

import com.pms.view.components.Sidebar;

/** Halaman Profil Dokter: pilih dokter di kiri, lihat data dan ringkasan tugas di kanan. */
public class ProfilDokterPanel extends ProfilPanel {

    // 0 Nama | 1 Spesialisasi | 2 Kontak | 3 Alamat | 4 Sif Hari Ini | 5 Pasien Ditangani | 6 Jadwal Hari Ini
    private static final String[] KOLOM = { "Nama", "Spesialisasi", "Kontak", "Alamat",
            "Sif Hari Ini", "Pasien Ditangani", "Jadwal Hari Ini" };

    public ProfilDokterPanel(Consumer<String> onNavigate) {
        super("Profil Dokter", "Lihat data dokter dan ringkasan tugasnya",
                "Cari dokter...",
                KOLOM, 1,
                new int[] { 1, 2, 3 },
                "Ringkasan Tugas", new int[] { 4, 5, 6 },
                "Lihat Sif Dokter", Sidebar.SIF, onNavigate);
    }

}
