/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.projek_uas_pboii.penyewa;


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
public class DAOPenyewa {
    // 1. Ambil semua data penyewa untuk ditampilkan ke tabel
    public List<POJOPenyewa> getAllPenyewa() {
        List<POJOPenyewa> listPenyewa = new ArrayList<>();
        String sql = "SELECT nik, namaleng, no_wa, kontak_darurat, status_aktivitas, alamat_asal "
                   + "FROM penyewa ORDER BY namaleng ASC";

        try {
            Connection conn = KONEKDLULE.getConnection();
            if (conn == null) {
                JOptionPane.showMessageDialog(null, "Koneksi database NULL! Pastikan MySQL aktif.");
                return listPenyewa;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    POJOPenyewa p = new POJOPenyewa(
                        rs.getString("nik"),
                        rs.getString("namaleng"),
                        rs.getString("no_wa"),
                        rs.getString("kontak_darurat"),
                        rs.getString("status_aktivitas"),
                        rs.getString("alamat_asal")
                    );
                    listPenyewa.add(p);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error muat Tabel Penyewa:\n" + e.getMessage());
        }
        return listPenyewa;
    }

    // 2. Cari 1 data penyewa berdasarkan NIK (untuk cek mode SIMPAN / UBAH)
    public POJOPenyewa cariPenyewaByNik(String nik) {
        String sql = "SELECT nik, namaleng, no_wa, kontak_darurat, status_aktivitas, alamat_asal "
                   + "FROM penyewa WHERE nik = ?";

        try {
            Connection conn = KONEKDLULE.getConnection();
            if (conn == null) return null;

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, nik);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new POJOPenyewa(
                            rs.getString("nik"),
                            rs.getString("namaleng"),
                            rs.getString("no_wa"),
                            rs.getString("kontak_darurat"),
                            rs.getString("status_aktivitas"),
                            rs.getString("alamat_asal")
                        );
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error cari Penyewa:\n" + e.getMessage());
        }
        return null;
    }

    // 3. Tambah data penyewa baru (INSERT)
    public boolean tambahPenyewa(POJOPenyewa p) {
        String sql = "INSERT INTO penyewa (nik, namaleng, no_wa, kontak_darurat, status_aktivitas, alamat_asal) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try {
            Connection conn = KONEKDLULE.getConnection();
            if (conn == null) return false;

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, p.getNik());
                ps.setString(2, p.getNamaLengkap());
                ps.setString(3, p.getNoWa());
                ps.setString(4, p.getKontakDarurat());
                ps.setString(5, p.getStatusAktivitas());
                ps.setString(6, p.getAlamatAsal());

                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error tambah Penyewa:\n" + e.getMessage());
            return false;
        }
    }

    // 4. Ubah data penyewa berdasarkan NIK (UPDATE)
    public boolean ubahPenyewa(POJOPenyewa p) {
        String sql = "UPDATE penyewa SET namaleng = ?, no_wa = ?, kontak_darurat = ?, status_aktivitas = ?, alamat_asal = ? "
                   + "WHERE nik = ?";

        try {
            Connection conn = KONEKDLULE.getConnection();
            if (conn == null) return false;

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, p.getNamaLengkap());
                ps.setString(2, p.getNoWa());
                ps.setString(3, p.getKontakDarurat());
                ps.setString(4, p.getStatusAktivitas());
                ps.setString(5, p.getAlamatAsal());
                ps.setString(6, p.getNik());

                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error ubah Penyewa:\n" + e.getMessage());
            return false;
        }
    }

    // 5. Hapus data penyewa berdasarkan NIK (DELETE)
    public boolean hapusPenyewa(String nik) {
        String sql = "DELETE FROM penyewa WHERE nik = ?";

        try {
            Connection conn = KONEKDLULE.getConnection();
            if (conn == null) return false;

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, nik);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error hapus Penyewa:\n" + e.getMessage());
            return false;
        }
    }

    // 6. Pencarian dinamis berdasarkan 1 atau lebih input (siap untuk ditampilkan & dicetak Jasper)
    public List<POJOPenyewa> cariPenyewaDinamis(String nik, String nama, String noWa, String kontakDarurat, String statusAktivitas, String alamatAsal) {
        List<POJOPenyewa> listPenyewa = new ArrayList<>();
        List<Object> params = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
            "SELECT nik, namaleng, no_wa, kontak_darurat, status_aktivitas, alamat_asal "
          + "FROM penyewa WHERE 1=1 "
        );

        if (nik != null && !nik.isEmpty()) {
            sql.append("AND nik LIKE ? ");
            params.add("%" + nik + "%");
        }
        if (nama != null && !nama.isEmpty()) {
            sql.append("AND namaleng LIKE ? ");
            params.add("%" + nama + "%");
        }
        if (noWa != null && !noWa.isEmpty()) {
            sql.append("AND no_wa LIKE ? ");
            params.add("%" + noWa + "%");
        }
        if (kontakDarurat != null && !kontakDarurat.isEmpty()) {
            sql.append("AND kontak_darurat LIKE ? ");
            params.add("%" + kontakDarurat + "%");
        }
        if (statusAktivitas != null && !statusAktivitas.isEmpty()) {
            sql.append("AND status_aktivitas = ? ");
            params.add(statusAktivitas);
        }
        if (alamatAsal != null && !alamatAsal.isEmpty()) {
            sql.append("AND alamat_asal LIKE ? ");
            params.add("%" + alamatAsal + "%");
        }

        sql.append("ORDER BY namaleng ASC");

        try {
            Connection conn = KONEKDLULE.getConnection();
            if (conn == null) return listPenyewa;

            try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    ps.setObject(i + 1, params.get(i));
                }

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        POJOPenyewa p = new POJOPenyewa(
                            rs.getString("nik"),
                            rs.getString("namaleng"),
                            rs.getString("no_wa"),
                            rs.getString("kontak_darurat"),
                            rs.getString("status_aktivitas"),
                            rs.getString("alamat_asal")
                        );
                        listPenyewa.add(p);
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error pencarian dinamis Penyewa:\n" + e.getMessage());
        }
        return listPenyewa;
    }
}
