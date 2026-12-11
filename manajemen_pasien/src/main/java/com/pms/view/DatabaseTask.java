package com.pms.view;

import java.sql.SQLException;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

/** Menjalankan pekerjaan JDBC di luar event thread Swing. */
public final class DatabaseTask {
    private DatabaseTask() {
    }

    public static <T> void run(JComponent parent, Callable<T> work, Consumer<T> success, Runnable finish) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return work.call();
            }

            @Override
            protected void done() {
                try {
                    if (parent.isDisplayable()) {
                        success.accept(get());
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(parent, message(e.getCause()), "Operasi database gagal",
                            JOptionPane.ERROR_MESSAGE);
                } finally {
                    finish.run();
                }
            }
        }.execute();
    }

    private static String message(Throwable error) {
        if (error instanceof SecurityException || error instanceof IllegalArgumentException) {
            return error.getMessage();
        }
        if (error instanceof SQLException) {
            String state = ((SQLException) error).getSQLState();
            if ("02000".equals(state)) {
                return "Data sudah tidak tersedia. Buka kembali halaman untuk memuat ulang.";
            }
            if ("23503".equals(state) || "23502".equals(state)) {
                return "Periksa pilihan dokter atau pasien dan data yang masih merujuk ke baris ini.";
            }
            if ("22001".equals(state) || "22003".equals(state) || "22P02".equals(state)) {
                return "Panjang, ukuran, atau format isian melebihi batas database.";
            }
            if ("23505".equals(state)) {
                return "Data dengan nilai unik tersebut sudah ada.";
            }
            if ("42P01".equals(state) || "42703".equals(state)) {
                return "Tabel atau kolom yang diperlukan belum tersedia di database ini.";
            }
        }
        return "Periksa koneksi, izin pengguna PostgreSQL, dan konfigurasi database.";
    }
}
