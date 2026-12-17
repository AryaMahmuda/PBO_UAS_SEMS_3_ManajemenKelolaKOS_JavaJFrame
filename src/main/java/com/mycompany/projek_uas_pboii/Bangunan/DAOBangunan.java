/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.projek_uas_pboii.Bangunan;


import com.mycompany.projek_uas_pboii.KONEKDLULE.KONEKDLULE;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author ASUS VIVOBOOK
 */
public class DAOBangunan {
    public List<POJOBangunan> getAll() throws SQLException {
        List<POJOBangunan> daftar = new ArrayList<>();
        String sql = "SELECT id_bangunan, kode_bangun, nama_bangunan, status FROM bangunan ORDER BY id_bangunan ASC";

        try (Connection conn = KONEKDLULE.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                POJOBangunan b = new POJOBangunan(
                        rs.getInt("id_bangunan"),
                        rs.getString("kode_bangun"),
                        rs.getString("nama_bangunan"),
                        rs.getString("status")
                );
                daftar.add(b);
            }
        }
        return daftar;
    }

    // 2. SEARCH BY KODE - Saat tekan Enter di kolom Kode Bangunan
    public POJOBangunan cariByKode(String kode) throws SQLException {
        String sql = "SELECT id_bangunan, kode_bangun, nama_bangunan, status FROM bangunan WHERE kode_bangun = ?";

        try (Connection conn = KONEKDLULE.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new POJOBangunan(
                            rs.getInt("id_bangunan"),
                            rs.getString("kode_bangun"),
                            rs.getString("nama_bangunan"),
                            rs.getString("status")
                    );
                }
            }
        }
        return null;
    }

    // 3. CEK DUPLIKAT KODE
    public boolean isKodeAda(String kode) throws SQLException {
        String sql = "SELECT 1 FROM bangunan WHERE kode_bangun = ?";

        try (Connection conn = KONEKDLULE.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // 4. INSERT - id_bangunan otomatis terisi karena AUTO_INCREMENT
    public boolean insert(POJOBangunan b) throws SQLException {
        String sql = "INSERT INTO bangunan (kode_bangun, nama_bangunan, status) VALUES (?, ?, ?)";

        try (Connection conn = KONEKDLULE.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, b.getKodeBangun());
            ps.setString(2, b.getNamaBangunan());
            ps.setString(3, b.getStatus().toLowerCase()); // Sesuai enum('normal','perbaikan')
            return ps.executeUpdate() > 0;
        }
    }

    // 5. UPDATE
    public boolean update(POJOBangunan b) throws SQLException {
        String sql = "UPDATE bangunan SET nama_bangunan = ?, status = ? WHERE kode_bangun = ?";

        try (Connection conn = KONEKDLULE.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, b.getNamaBangunan());
            ps.setString(2, b.getStatus().toLowerCase());
            ps.setString(3, b.getKodeBangun());
            return ps.executeUpdate() > 0;
        }
    }

    // 6. DELETE
    public int hapus(String kode) throws SQLException {
        String sql = "DELETE FROM bangunan WHERE kode_bangun = ?";

        try (Connection conn = KONEKDLULE.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kode);
            return ps.executeUpdate();
        }
    }
}
