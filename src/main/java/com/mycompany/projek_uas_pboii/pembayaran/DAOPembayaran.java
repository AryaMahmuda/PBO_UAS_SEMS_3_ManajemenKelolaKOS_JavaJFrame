/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.projek_uas_pboii.pembayaran;

import com.mycompany.projek_uas_pboii.KONEKDLULE.KONEKDLULE;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

/**
 *
 * @author ASUS VIVOBOOK
 */
public class DAOPembayaran {
    // 1. Ambil seluruh riwayat pembayaran + status sewa terkini

    public List<POJOPembayaran> getAllPembayaran() {
        List<POJOPembayaran> list = new ArrayList<>();
        String sql = "SELECT pb.id_pembayaran, s.id_sewa, p.nik, p.namaleng, k.nomor_kamar, "
                + "k.harga_bulanan, s.tanggal_mulai, s.tanggal_jatuh_tempo, pb.keterangan, "
                + "pb.total_tagihan, pb.nominal_dibayar, pb.metode_pembayaran, pb.status_pembayaran, s.status_sewa "
                + "FROM pembayaran pb "
                + "JOIN sewa s ON pb.id_sewa = s.id_sewa "
                + "JOIN penyewa p ON s.id_penyewa = p.id_penyewa "
                + "JOIN kamar k ON s.id_kamar = k.id_kamar "
                + "ORDER BY pb.id_pembayaran DESC";

        try {
            Connection conn = KONEKDLULE.getConnection();
            if (conn == null) {
                return list;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String jatuhTempo = rs.getString("tanggal_jatuh_tempo");
                    String statusSewa = rs.getString("status_sewa");
                    String statusBayar = rs.getString("status_pembayaran");

                    if ("AKTIF".equalsIgnoreCase(statusSewa) && jatuhTempo != null) {
                        if (LocalDate.now().isAfter(LocalDate.parse(jatuhTempo))) {
                            statusBayar = "MENUNGGAK";
                        }
                    }

                    list.add(new POJOPembayaran(
                            rs.getInt("id_pembayaran"),
                            rs.getInt("id_sewa"),
                            rs.getString("nik"),
                            rs.getString("namaleng"),
                            rs.getString("nomor_kamar"),
                            rs.getInt("harga_bulanan"),
                            rs.getString("tanggal_mulai"),
                            jatuhTempo,
                            rs.getString("keterangan"),
                            rs.getInt("total_tagihan"),
                            rs.getInt("nominal_dibayar"),
                            rs.getString("metode_pembayaran"),
                            statusBayar,
                            statusSewa
                    ));
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error muat Data Pembayaran:\n" + e.getMessage());
        }
        return list;
    }

    // 2. Ambil daftar nomor kamar untuk ComboBox
    public List<String> getDaftarNomorKamar() {
        List<String> listKamar = new ArrayList<>();
        String sql = "SELECT nomor_kamar FROM kamar ORDER BY nomor_kamar ASC";

        try {
            Connection conn = KONEKDLULE.getConnection();
            if (conn == null) {
                return listKamar;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    listKamar.add(rs.getString("nomor_kamar"));
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error muat daftar kamar:\n" + e.getMessage());
        }
        return listKamar;
    }

    // 3. Ambil harga bulanan berdasarkan nomor_kamar
    public int getHargaByNomorKamar(String nomorKamar) {
        String sql = "SELECT harga_bulanan FROM kamar WHERE nomor_kamar = ?";
        try {
            Connection conn = KONEKDLULE.getConnection();
            if (conn == null) {
                return 0;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, nomorKamar);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("harga_bulanan");
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error ambil harga kamar:\n" + e.getMessage());
        }
        return 0;
    }

    // 4. Cek apakah NIK terdaftar di tabel penyewa
    public String getNamaPenyewaByNik(String nik) {
        String sql = "SELECT namaleng FROM penyewa WHERE nik = ?";
        try {
            Connection conn = KONEKDLULE.getConnection();
            if (conn == null) {
                return null;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, nik);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getString("namaleng");
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error cek NIK penyewa:\n" + e.getMessage());
        }
        return null;
    }

    // 5. Cek apakah NIK tersebut sudah punya kontrak sewa AKTIF
    public POJOPembayaran getSewaAktifByNik(String nik) {
        String sql = "SELECT s.id_sewa, p.nik, p.namaleng, k.nomor_kamar, k.harga_bulanan, "
                + "s.tanggal_mulai, s.tanggal_jatuh_tempo, s.status_sewa "
                + "FROM sewa s "
                + "JOIN penyewa p ON s.id_penyewa = p.id_penyewa "
                + "JOIN kamar k ON s.id_kamar = k.id_kamar "
                + "WHERE p.nik = ? AND s.status_sewa = 'AKTIF' LIMIT 1";
        try {
            Connection conn = KONEKDLULE.getConnection();
            if (conn == null) {
                return null;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, nik);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        POJOPembayaran pojo = new POJOPembayaran();
                        pojo.setIdSewa(rs.getInt("id_sewa"));
                        pojo.setNik(rs.getString("nik"));
                        pojo.setNamaPenyewa(rs.getString("namaleng"));
                        pojo.setNomorKamar(rs.getString("nomor_kamar"));
                        pojo.setHargaBulanan(rs.getInt("harga_bulanan"));
                        pojo.setTglMasuk(rs.getString("tanggal_mulai"));
                        pojo.setTglJatuhTempo(rs.getString("tanggal_jatuh_tempo"));
                        pojo.setStatusSewa(rs.getString("status_sewa"));
                        return pojo;
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error cek sewa aktif:\n" + e.getMessage());
        }
        return null;
    }

    // 6. CREATE: Simpan kontrak sewa baru (jika belum ada) + catat transaksi pembayaran
    public boolean simpanPembayaran(POJOPembayaran data, int durasiBulan, int idPengurus) throws SQLException {
        Connection conn = KONEKDLULE.getConnection();
        if (conn == null) {
            return false;
        }

        try {
            conn.setAutoCommit(false);

            int idPenyewa = 0;
            try (PreparedStatement psP = conn.prepareStatement("SELECT id_penyewa FROM penyewa WHERE nik = ?")) {
                psP.setString(1, data.getNik());
                try (ResultSet rsP = psP.executeQuery()) {
                    if (rsP.next()) {
                        idPenyewa = rsP.getInt("id_penyewa");
                    }
                }
            }

            int idKamar = 0;
            int hargaKamar = 0;
            try (PreparedStatement psK = conn.prepareStatement("SELECT id_kamar, harga_bulanan FROM kamar WHERE nomor_kamar = ?")) {
                psK.setString(1, data.getNomorKamar());
                try (ResultSet rsK = psK.executeQuery()) {
                    if (rsK.next()) {
                        idKamar = rsK.getInt("id_kamar");
                        hargaKamar = rsK.getInt("harga_bulanan");
                    }
                }
            }

            if (idPenyewa == 0 || idKamar == 0) {
                JOptionPane.showMessageDialog(null, "Data Penyewa atau Kamar tidak valid!");
                conn.rollback();
                return false;
            }

            int totalTagihan = hargaKamar * durasiBulan;
            boolean isLunas = data.getNominalBayar() >= totalTagihan;
            String statusPembayaran = isLunas ? "LUNAS" : "CICIL";

            int idSewaAktif = data.getIdSewa();
            LocalDate tglAcuan = LocalDate.parse(data.getTglJatuhTempo());
            // Jika LUNAS, jatuh tempo maju sesuai durasi; jika CICIL, jatuh tempo tetap di tanggal tagihan saat ini
            LocalDate jatuhTempoBaru = isLunas ? tglAcuan.plusMonths(durasiBulan) : tglAcuan;

            if (idSewaAktif == 0) {
                String statusSaatIni = "";
                try (PreparedStatement psCek = conn.prepareStatement("SELECT status FROM kamar WHERE id_kamar = ?")) {
                    psCek.setInt(1, idKamar);
                    try (ResultSet rsCek = psCek.executeQuery()) {
                        if (rsCek.next()) {
                            statusSaatIni = rsCek.getString("status");
                        }
                    }
                }

                if (!"KOSONG".equalsIgnoreCase(statusSaatIni)) {
                    JOptionPane.showMessageDialog(null, "Kamar " + data.getNomorKamar() + " tidak tersedia (Status: " + statusSaatIni + ")!");
                    conn.rollback();
                    return false;
                }

                String sqlSewa = "INSERT INTO sewa (id_pengurus, id_penyewa, id_kamar, tanggal_mulai, durasi_bulan, tanggal_jatuh_tempo, uang_deposit, status_sewa) "
                        + "VALUES (?, ?, ?, ?, ?, ?, 0, 'AKTIF')";
                try (PreparedStatement psSewa = conn.prepareStatement(sqlSewa, Statement.RETURN_GENERATED_KEYS)) {
                    psSewa.setInt(1, idPengurus);
                    psSewa.setInt(2, idPenyewa);
                    psSewa.setInt(3, idKamar);
                    psSewa.setString(4, data.getTglMasuk());
                    psSewa.setInt(5, durasiBulan);
                    psSewa.setString(6, jatuhTempoBaru.toString());
                    psSewa.executeUpdate();

                    try (ResultSet keys = psSewa.getGeneratedKeys()) {
                        if (keys.next()) {
                            idSewaAktif = keys.getInt(1);
                        }
                    }
                }

                try (PreparedStatement psKamar = conn.prepareStatement("UPDATE kamar SET status = 'TERISI' WHERE id_kamar = ?")) {
                    psKamar.setInt(1, idKamar);
                    psKamar.executeUpdate();
                }
            } else {
                String sqlUpdateSewa = "UPDATE sewa SET durasi_bulan = durasi_bulan + ?, tanggal_jatuh_tempo = ? WHERE id_sewa = ?";
                try (PreparedStatement psUpd = conn.prepareStatement(sqlUpdateSewa)) {
                    psUpd.setInt(1, isLunas ? durasiBulan : 0);
                    psUpd.setString(2, jatuhTempoBaru.toString());
                    psUpd.setInt(3, idSewaAktif);
                    psUpd.executeUpdate();
                }
            }

            String sqlBayar = "INSERT INTO pembayaran (id_sewa, tanggal_bayar, total_tagihan, nominal_dibayar, metode_pembayaran, status_pembayaran, keterangan) "
                    + "VALUES (?, NOW(), ?, ?, ?, ?, ?)";
            try (PreparedStatement psBayar = conn.prepareStatement(sqlBayar)) {
                psBayar.setInt(1, idSewaAktif);
                psBayar.setInt(2, totalTagihan);
                psBayar.setInt(3, data.getNominalBayar());
                psBayar.setString(4, data.getMetodeBayar());
                psBayar.setString(5, statusPembayaran);
                psBayar.setString(6, data.getPeriode());
                psBayar.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            JOptionPane.showMessageDialog(null, "Gagal menyimpan transaksi pembayaran:\n" + e.getMessage());
            return false;
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // 7. UPDATE: Ubah keterangan periode / metode pembayaran pada transaksi terpilih
    public boolean ubahPembayaran(int idPembayaran, String periode, String metodeBayar) {
        String sql = "UPDATE pembayaran SET keterangan = ?, metode_pembayaran = ? WHERE id_pembayaran = ?";
        try {
            Connection conn = KONEKDLULE.getConnection();
            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, periode);
                ps.setString(2, metodeBayar);
                ps.setInt(3, idPembayaran);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error ubah data pembayaran:\n" + e.getMessage());
            return false;
        }
    }

    // 8. DELETE: Hapus 1 baris transaksi pembayaran
    public boolean hapusPembayaran(int idPembayaran) {
        try {
            Connection conn = KONEKDLULE.getConnection();
            if (conn == null) {
                return false;
            }

            try {
                conn.setAutoCommit(false);

                // 1. Cari id_sewa dan id_kamar dari transaksi yang akan dihapus
                int idSewa = 0;
                int idKamar = 0;
                String sqlInfo = "SELECT s.id_sewa, s.id_kamar "
                        + "FROM pembayaran pb "
                        + "JOIN sewa s ON pb.id_sewa = s.id_sewa "
                        + "WHERE pb.id_pembayaran = ?";
                try (PreparedStatement psInfo = conn.prepareStatement(sqlInfo)) {
                    psInfo.setInt(1, idPembayaran);
                    try (ResultSet rs = psInfo.executeQuery()) {
                        if (rs.next()) {
                            idSewa = rs.getInt("id_sewa");
                            idKamar = rs.getInt("id_kamar");
                        }
                    }
                }

                if (idSewa == 0) {
                    conn.rollback();
                    return false;
                }

                // 2. Hapus baris transaksi di tabel pembayaran
                try (PreparedStatement psHapusBayar = conn.prepareStatement("DELETE FROM pembayaran WHERE id_pembayaran = ?")) {
                    psHapusBayar.setInt(1, idPembayaran);
                    psHapusBayar.executeUpdate();
                }

                // 3. Hitung sisa transaksi pembayaran yang masih menempel pada id_sewa tersebut
                int sisaPembayaran = 0;
                try (PreparedStatement psCek = conn.prepareStatement("SELECT COUNT(*) FROM pembayaran WHERE id_sewa = ?")) {
                    psCek.setInt(1, idSewa);
                    try (ResultSet rsCek = psCek.executeQuery()) {
                        if (rsCek.next()) {
                            sisaPembayaran = rsCek.getInt(1);
                        }
                    }
                }

                // 4. Jika tidak ada lagi pembayaran tersisa -> hapus kontrak sewa & kembalikan kamar jadi 'KOSONG'
                if (sisaPembayaran == 0) {
                    try (PreparedStatement psHapusSewa = conn.prepareStatement("DELETE FROM sewa WHERE id_sewa = ?")) {
                        psHapusSewa.setInt(1, idSewa);
                        psHapusSewa.executeUpdate();
                    }

                    try (PreparedStatement psResetKamar = conn.prepareStatement("UPDATE kamar SET status = 'KOSONG' WHERE id_kamar = ?")) {
                        psResetKamar.setInt(1, idKamar);
                        psResetKamar.executeUpdate();
                    }
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
                JOptionPane.showMessageDialog(null, "Error hapus data pembayaran:\n" + e.getMessage());
                return false;
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        } catch (SQLException ex) {
            System.getLogger(DAOPembayaran.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }

    // 9. SEARCH DINAMIS: Filter berdasarkan NIK, Nomor Kamar, Periode, atau Metode Bayar
    public List<POJOPembayaran> cariPembayaranDinamis(String nik, String nomorKamar, String periode, String metode) {
        List<POJOPembayaran> list = new ArrayList<>();
        List<Object> params = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT pb.id_pembayaran, s.id_sewa, p.nik, p.namaleng, k.nomor_kamar, "
                + "k.harga_bulanan, s.tanggal_mulai, s.tanggal_jatuh_tempo, pb.keterangan, "
                + "pb.total_tagihan, pb.nominal_dibayar, pb.metode_pembayaran, pb.status_pembayaran, s.status_sewa "
                + "FROM pembayaran pb "
                + "JOIN sewa s ON pb.id_sewa = s.id_sewa "
                + "JOIN penyewa p ON s.id_penyewa = p.id_penyewa "
                + "JOIN kamar k ON s.id_kamar = k.id_kamar "
                + "WHERE 1=1 "
        );

        if (nik != null && !nik.isEmpty()) {
            sql.append("AND p.nik LIKE ? ");
            params.add("%" + nik + "%");
        }
        if (nomorKamar != null && !nomorKamar.isEmpty()) {
            sql.append("AND k.nomor_kamar = ? ");
            params.add(nomorKamar);
        }
        if (periode != null && !periode.isEmpty()) {
            sql.append("AND pb.keterangan LIKE ? ");
            params.add("%" + periode + "%");
        }
        if (metode != null && !metode.isEmpty()) {
            sql.append("AND pb.metode_pembayaran = ? ");
            params.add(metode);
        }

        sql.append("ORDER BY pb.id_pembayaran DESC");

        try {
            Connection conn = KONEKDLULE.getConnection();
            if (conn == null) {
                return list;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    ps.setObject(i + 1, params.get(i));
                }

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String jatuhTempo = rs.getString("tanggal_jatuh_tempo");
                        String statusSewa = rs.getString("status_sewa");
                        String statusBayar = rs.getString("status_pembayaran");

                        if ("AKTIF".equalsIgnoreCase(statusSewa) && jatuhTempo != null) {
                            if (LocalDate.now().isAfter(LocalDate.parse(jatuhTempo))) {
                                statusBayar = "MENUNGGAK";
                            }
                        }

                        list.add(new POJOPembayaran(
                                rs.getInt("id_pembayaran"),
                                rs.getInt("id_sewa"),
                                rs.getString("nik"),
                                rs.getString("namaleng"),
                                rs.getString("nomor_kamar"),
                                rs.getInt("harga_bulanan"),
                                rs.getString("tanggal_mulai"),
                                jatuhTempo,
                                rs.getString("keterangan"),
                                rs.getInt("total_tagihan"),
                                rs.getInt("nominal_dibayar"),
                                rs.getString("metode_pembayaran"),
                                statusBayar,
                                statusSewa
                        ));
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error pencarian dinamis Pembayaran:\n" + e.getMessage());
        }
        return list;
    }
}
