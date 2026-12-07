package com.pms.view.pages;

import java.util.function.Consumer;

import com.pms.view.components.Sidebar;

/** Halaman Profil Pasien: pilih pasien di kiri, lihat data pribadi dan pemeriksaan terakhir di kanan. */
public class ProfilPasienPanel extends ProfilPanel {

    // Urutan kolom data (nomornya dipakai di bawah)
    // 0 Nama | 1 Jenis Kelamin | 2 Tanggal Lahir | 3 Kontak | 4 Alamat | 5 Tinggi Badan | 6 Berat Badan | 7 Diagnosis Terakhir
    private static final String[] KOLOM = { "Nama", "Jenis Kelamin", "Tanggal Lahir", "Kontak", "Alamat",
            "Tinggi Badan", "Berat Badan", "Diagnosis Terakhir" };

    public ProfilPasienPanel(Consumer<String> onNavigate) {
        super("Profil Pasien", "Lihat data pribadi dan kondisi terakhir pasien",
                "Cari pasien...",
                KOLOM, 1,
                new int[] { 2, 1, 3, 4 },
                "Pemeriksaan Terakhir", new int[] { 5, 6, 7 },
                "Lihat Riwayat Medis", Sidebar.RIWAYAT, onNavigate);
    }

}
