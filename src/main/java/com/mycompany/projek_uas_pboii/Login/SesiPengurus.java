/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.projek_uas_pboii.Login;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

/**
 *
 * @author ASUS VIVOBOOK
 */
public class SesiPengurus {
  private static int idPengurus = 0;
    private static String username = null;
    private static String namaLengkap = null;
    private static String namaPanggilan = null;
    private static String noWa = null;

    // Mencatat data pengurus ke memori sesi saat login berhasil
    public static void setSession(int id, String user, String namaLkp, String namaPgl, String wa) {
        idPengurus = id;
        username = user;
        namaLengkap = namaLkp;
        namaPanggilan = namaPgl;
        noWa = wa;
    }

    // Menghapus sesi saat logout
    public static void clearSession() {
        idPengurus = 0;
        username = null;
        namaLengkap = null;
        namaPanggilan = null;
        noWa = null;
    }

    // Mengecek apakah sudah ada pengguna yang login
    public static boolean isLoggedIn() {
        return idPengurus > 0 && username != null && !username.trim().isEmpty();
    }

    // Mengambil Nama Lengkap untuk ditampilkan di Dashboard
    public static String getNamaLengkap() {
        if (namaLengkap != null && !namaLengkap.trim().isEmpty()) {
            return namaLengkap.trim();
        }
        return (username != null) ? username.trim() : "";
    }

    public static int getIdPengurus() {
        return idPengurus;
    }

    public static String getUsername() {
        return username;
    }

    public static String getNamaPanggilan() {
        return namaPanggilan;
    }

    public static String getNoWa() {
        return noWa;
    }

    // Gerbang akses untuk semua JFrame: lempar ke Login jika belum ada sesi
    public static boolean cekAkses(JFrame halamanTujuan) {
        if (!isLoggedIn()) {
            JOptionPane.showMessageDialog(
                null,
                "Akses ditolak! Silakan login terlebih dahulu.",
                "Sesi Tidak Ditemukan",
                JOptionPane.WARNING_MESSAGE
            );

            Login_DluLeee halamanLogin = new Login_DluLeee();
            halamanLogin.setLocationRelativeTo(null);
            halamanLogin.setVisible(true);

            if (halamanTujuan != null) {
                halamanTujuan.dispose();
            }
            return false;
        }
        return true;
    }
}
