/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.projek_uas_pboii.Kamar;


import com.mycompany.projek_uas_pboii.KONEKDLULE.KONEKDLULE;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;

/**
 *
 * @author ASUS VIVOBOOK
 */
public class DAOKamar {
  // Helper: Konversi kode_bangun (misal "A") menjadi id_bangunan (misal 1)
    private int getIdBangunanByKode(Connection conn, String kodeBangun) throws SQLException {
        String sql = "SELECT id_bangunan FROM bangunan WHERE kode_bangun = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeBangun);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_bangunan");
                }
            }
        }
        return -1;
    }

    // 1. Ambil daftar kode_bangun dari tabel bangunan untuk ComboBox INP_KDBANGUNAN
    public List<String> getListKodeBangunan() {
        List<String> listKode = new ArrayList<>();
        String sql = "SELECT kode_bangun FROM bangunan ORDER BY kode_bangun ASC";

        try {
            Connection conn = KONEKDLULE.getConnection();
            if (conn == null) {
                JOptionPane.showMessageDialog(null, "Koneksi database NULL! Pastikan MySQL aktif.");
                return listKode;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    listKode.add(rs.getString("kode_bangun"));
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error muat Kode Bangunan:\n" + e.getMessage());
        }
        return listKode;
    }

    // 2. Ambil semua data kamar (JOIN dengan tabel bangunan agar kode_bangun tampil)
    public List<POJOKamar> getAllKamar() {
        List<POJOKamar> listKamar = new ArrayList<>();
        String sql = "SELECT b.kode_bangun, k.nomor_kamar, k.fasilitas, k.harga_bulanan, k.status "
                   + "FROM kamar k "
                   + "INNER JOIN bangunan b ON k.id_bangunan = b.id_bangunan "
                   + "ORDER BY b.kode_bangun ASC, k.nomor_kamar ASC";

        try {
            Connection conn = KONEKDLULE.getConnection();
            if (conn == null) return listKamar;

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    POJOKamar k = new POJOKamar(
                        rs.getString("kode_bangun"),
                        rs.getString("nomor_kamar"),
                        rs.getString("fasilitas"),
                        rs.getInt("harga_bulanan"),
                        rs.getString("status")
                    );
                    listKamar.add(k);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error muat Tabel Kamar:\n" + e.getMessage());
        }
        return listKamar;
    }

    // 3. Cari 1 data kamar berdasarkan kode_bangun dan nomor_kamar (misal: "A" dan "A01")
    public POJOKamar cariKamar(String kodeBangunan, String nomorKamar) {
        String sql = "SELECT b.kode_bangun, k.nomor_kamar, k.fasilitas, k.harga_bulanan, k.status "
                   + "FROM kamar k "
                   + "INNER JOIN bangunan b ON k.id_bangunan = b.id_bangunan "
                   + "WHERE b.kode_bangun = ? AND k.nomor_kamar = ?";

        try {
            Connection conn = KONEKDLULE.getConnection();
            if (conn == null) return null;

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, kodeBangunan);
                ps.setString(2, nomorKamar);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new POJOKamar(
                            rs.getString("kode_bangun"),
                            rs.getString("nomor_kamar"),
                            rs.getString("fasilitas"),
                            rs.getInt("harga_bulanan"),
                            rs.getString("status")
                        );
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error cari Kamar:\n" + e.getMessage());
        }
        return null;
    }

    // 4. Tambah data kamar baru (INSERT memakai id_bangunan hasil lookup kode_bangun)
    public boolean tambahKamar(POJOKamar k) {
        String sql = "INSERT INTO kamar (id_bangunan, nomor_kamar, fasilitas, harga_bulanan, status) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try {
            Connection conn = KONEKDLULE.getConnection();
            if (conn == null) return false;

            int idBangunan = getIdBangunanByKode(conn, k.getKodeBangunan());
            if (idBangunan == -1) {
                JOptionPane.showMessageDialog(null, "Kode Bangunan '" + k.getKodeBangunan() + "' tidak ditemukan di tabel bangunan!");
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idBangunan);
                ps.setString(2, k.getNomorKamar());
                ps.setString(3, k.getFasilitas());
                ps.setInt(4, k.getHargaBulanan());
                ps.setString(5, k.getStatusKamar());

                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error tambah Kamar:\n" + e.getMessage());
            return false;
        }
    }

    // 5. Ubah data kamar berdasarkan id_bangunan & nomor_kamar (UPDATE)
    public boolean ubahKamar(POJOKamar k) {
        String sql = "UPDATE kamar SET fasilitas = ?, harga_bulanan = ?, status = ? "
                   + "WHERE id_bangunan = ? AND nomor_kamar = ?";

        try {
            Connection conn = KONEKDLULE.getConnection();
            if (conn == null) return false;

            int idBangunan = getIdBangunanByKode(conn, k.getKodeBangunan());
            if (idBangunan == -1) return false;

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, k.getFasilitas());
                ps.setInt(2, k.getHargaBulanan());
                ps.setString(3, k.getStatusKamar());
                ps.setInt(4, idBangunan);
                ps.setString(5, k.getNomorKamar());

                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error ubah Kamar:\n" + e.getMessage());
            return false;
        }
    }

    // 6. Hapus data kamar berdasarkan id_bangunan & nomor_kamar (DELETE)
    public boolean hapusKamar(String kodeBangunan, String nomorKamar) {
        String sql = "DELETE FROM kamar WHERE id_bangunan = ? AND nomor_kamar = ?";

        try {
            Connection conn = KONEKDLULE.getConnection();
            if (conn == null) return false;

            int idBangunan = getIdBangunanByKode(conn, kodeBangunan);
            if (idBangunan == -1) return false;

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idBangunan);
                ps.setString(2, nomorKamar);

                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error hapus Kamar:\n" + e.getMessage());
            return false;
        }
    }
    
    // 7. Cari data kamar secara dinamis (bisa isi 1 atau lebih kriteria bebas)
    public List<POJOKamar> cariKamarDinamis(String kodeBangun, String nomorKamar, String fasilitas, String hargaBulanan, String status) {
        List<POJOKamar> listKamar = new ArrayList<>();
        List<Object> params = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
            "SELECT b.kode_bangun, k.nomor_kamar, k.fasilitas, k.harga_bulanan, k.status "
          + "FROM kamar k "
          + "INNER JOIN bangunan b ON k.id_bangunan = b.id_bangunan "
          + "WHERE 1=1 "
        );

        if (kodeBangun != null && !kodeBangun.isEmpty()) {
            sql.append("AND b.kode_bangun = ? ");
            params.add(kodeBangun);
        }
        if (nomorKamar != null && !nomorKamar.isEmpty()) {
            sql.append("AND k.nomor_kamar LIKE ? ");
            params.add("%" + nomorKamar + "%");
        }
        if (fasilitas != null && !fasilitas.isEmpty()) {
            sql.append("AND k.fasilitas = ? ");
            params.add(fasilitas);
        }
        if (hargaBulanan != null && !hargaBulanan.isEmpty()) {
            sql.append("AND k.harga_bulanan = ? ");
            params.add(Integer.parseInt(hargaBulanan));
        }
        if (status != null && !status.isEmpty()) {
            sql.append("AND k.status = ? ");
            params.add(status);
        }

        sql.append("ORDER BY b.kode_bangun ASC, k.nomor_kamar ASC");

        try {
            Connection conn = KONEKDLULE.getConnection();
            if (conn == null) return listKamar;

            try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    ps.setObject(i + 1, params.get(i));
                }

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        POJOKamar k = new POJOKamar(
                            rs.getString("kode_bangun"),
                            rs.getString("nomor_kamar"),
                            rs.getString("fasilitas"),
                            rs.getInt("harga_bulanan"),
                            rs.getString("status")
                        );
                        listKamar.add(k);
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error pencarian dinamis Kamar:\n" + e.getMessage());
        }
        return listKamar;
    }
}
