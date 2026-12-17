/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.projek_uas_pboii.pembayaran;

import javax.swing.JFrame;

import com.mycompany.projek_uas_pboii.Login.SesiPengurus;
import java.sql.SQLException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.view.JasperViewer;

/**
 *
 * @author ASUS VIVOBOOK
 */
public class Pembayaran extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Pembayaran.class.getName());

    /**
     * Creates new form Dashboard_Utama
     */
    private final DAOPembayaran DAOPEMBAYARAN = new DAOPembayaran();
    private List<POJOPembayaran> DATA_TAMPIL = new ArrayList<>();
    private int ID_SEWA_AKTIF = 0;
    private int ID_PEMBAYARAN_TERPILIH = 0;

    public Pembayaran() {
        if (!SesiPengurus.cekAkses(this)) {
            return;
        }

        this.getContentPane().setBackground(java.awt.Color.decode("#3E3D3A"));
        initComponents();
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        muatComboKamar();
        muatComboDurasi();
        muatTabelPembayaran();
        resetForm();
        // Klik baris tabel untuk edit / hapus transaksi
        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                pilihBarisTabel();
            }
        });
    }

    private String INFO_FILTER = "Keterangan : Seluruh Data Pembayaran";

    private void muatTabelPembayaran() {
        INFO_FILTER = "Keterangan : Seluruh Data Pembayaran";
        tampilkanKeTabel(DAOPEMBAYARAN.getAllPembayaran());
    }

    @Override
    public void setVisible(boolean b) {
        if (b && !SesiPengurus.isLoggedIn()) {
            return;
        }
        super.setVisible(b);
    }

    private void muatComboKamar() {
        INP_PILNOMORKAMAR.removeAllItems();
        INP_PILNOMORKAMAR.addItem("-+PILIH NOMOR KAMAR+-");
        for (String noKamar : DAOPEMBAYARAN.getDaftarNomorKamar()) {
            INP_PILNOMORKAMAR.addItem(noKamar);
        }
    }

    private void muatComboDurasi() {
        INP_DURASIBAYAR.removeAllItems();
        INP_DURASIBAYAR.addItem("-+PILIH DURASI BAYAR+-");
        INP_DURASIBAYAR.addItem("1 Bulan");
        INP_DURASIBAYAR.addItem("2 Bulan");
        INP_DURASIBAYAR.addItem("3 Bulan");
        INP_DURASIBAYAR.addItem("6 Bulan");
        INP_DURASIBAYAR.addItem("12 Bulan");
    }

    private int getAngkaDurasi() {
        if (INP_DURASIBAYAR.getSelectedIndex() <= 0) {
            return 0;
        }
        String teks = INP_DURASIBAYAR.getSelectedItem().toString();
        return Integer.parseInt(teks.split(" ")[0]);
    }

    private void hitungTotalDanPeriode() {
        String hargaStr = INP_HARGABULANANKAMAR.getText().trim();
        int durasi = getAngkaDurasi();

        if (hargaStr.isEmpty() || durasi == 0) {
            INP_TOTALPEMBAYARAN.setText("");
            INP_NOMINALBAYAR.setText("");
            INP_PERIODEBAYAR.setText("");
            return;
        }

        int totalTagihan = Integer.parseInt(hargaStr) * durasi;
        INP_TOTALPEMBAYARAN.setText(String.valueOf(totalTagihan));
        // Isi default nominal bayar sama dengan total tagihan, tapi tetap bisa diketik manual oleh user
        INP_NOMINALBAYAR.setText(String.valueOf(totalTagihan));

        try {
            LocalDate tglAcuan = LocalDate.parse(INP_TGLJATUHTEMPO.getText().trim());
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMMM yyyy", new Locale("id", "ID"));
            if (durasi == 1) {
                INP_PERIODEBAYAR.setText(tglAcuan.format(fmt));
            } else {
                LocalDate tglAkhir = tglAcuan.plusMonths(durasi - 1);
                INP_PERIODEBAYAR.setText(tglAcuan.format(fmt) + " - " + tglAkhir.format(fmt));
            }
        } catch (Exception e) {
        }
    }

    private void tampilkanKeTabel(List<POJOPembayaran> daftar) {
        this.DATA_TAMPIL = daftar;
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);

        for (POJOPembayaran p : daftar) {
            model.addRow(new Object[]{
                p.getNik(),
                p.getNamaPenyewa(),
                p.getNomorKamar(),
                p.getTglJatuhTempo(),
                p.getPeriode(),
                p.getNominalBayar(),
                p.getStatusBayar(),
                p.getStatusSewa()
            });
        }
    }

    private void resetForm() {
        ID_SEWA_AKTIF = 0;
        ID_PEMBAYARAN_TERPILIH = 0;
        INP_NIKDAFTAR.setText("");
        INP_PILNOMORKAMAR.setSelectedIndex(0);
        INP_PILNOMORKAMAR.setEnabled(true);
        INP_HARGABULANANKAMAR.setText("");
        INP_TGLMASUK.setText(LocalDate.now().toString());
        INP_TGLMASUK.setEditable(true);
        INP_TGLJATUHTEMPO.setText(LocalDate.now().toString());
        INP_DURASIBAYAR.setSelectedIndex(0);
        INP_PERIODEBAYAR.setText("");
        INP_TOTALPEMBAYARAN.setText("");
        INP_NOMINALBAYAR.setText("");
        INP_METODEPEMBAYARAN.setSelectedIndex(0);
        BTN_SIMPAN.setText("SIMPAN");
        INP_NIKDAFTAR.requestFocus();
    }

    private void pilihBarisTabel() {
        int baris = jTable1.getSelectedRow();
        if (baris >= 0 && baris < DATA_TAMPIL.size()) {
            POJOPembayaran p = DATA_TAMPIL.get(baris);
            ID_PEMBAYARAN_TERPILIH = p.getIdPembayaran();
            ID_SEWA_AKTIF = p.getIdSewa();
            INP_NIKDAFTAR.setText(p.getNik());
            INP_PILNOMORKAMAR.setSelectedItem(p.getNomorKamar());
            INP_HARGABULANANKAMAR.setText(String.valueOf(p.getHargaBulanan()));
            INP_TGLMASUK.setText(p.getTglMasuk());
            INP_TGLJATUHTEMPO.setText(p.getTglJatuhTempo());
            INP_PERIODEBAYAR.setText(p.getPeriode());
            INP_TOTALPEMBAYARAN.setText(String.valueOf(p.getTotalTagihan()));
            INP_NOMINALBAYAR.setText(String.valueOf(p.getNominalBayar()));
            INP_METODEPEMBAYARAN.setSelectedItem(p.getMetodeBayar());
            BTN_SIMPAN.setText("UBAH");
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        TMBOL_DASHBOARD = new javax.swing.JButton();
        TMBOL_KAMAR = new javax.swing.JButton();
        TMBOL_BANGUNAN = new javax.swing.JButton();
        PANELKONTEN = new java.awt.Panel();
        TMBOL_PENYEWA = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        INP_NIKDAFTAR = new javax.swing.JTextField();
        jLabel15 = new javax.swing.JLabel();
        INP_PILNOMORKAMAR = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        INP_HARGABULANANKAMAR = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        INP_TGLMASUK = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        INP_TGLJATUHTEMPO = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        INP_DURASIBAYAR = new javax.swing.JComboBox<>();
        jLabel17 = new javax.swing.JLabel();
        INP_PERIODEBAYAR = new javax.swing.JTextField();
        jLabel18 = new javax.swing.JLabel();
        INP_TOTALPEMBAYARAN = new javax.swing.JTextField();
        INP_METODEPEMBAYARAN = new javax.swing.JComboBox<>();
        jLabel19 = new javax.swing.JLabel();
        BTN_KLUAR = new javax.swing.JButton();
        BTN_RESET = new javax.swing.JButton();
        BTN_SIMPAN = new javax.swing.JButton();
        BTN_CARI = new javax.swing.JButton();
        BTN_CETAK = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        INP_NOMINALBAYAR = new javax.swing.JTextField();
        jLabel20 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("LAPAK KOS - Dashboard");

        jLabel1.setFont(new java.awt.Font("Arial", 1, 48)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(5, 185, 245));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        jLabel4.setFont(new java.awt.Font("Arial", 1, 48)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(5, 185, 245));
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/house-line.png"))); // NOI18N
        jLabel4.setText("LAPAK KOS - Data Pembayaran");

        TMBOL_DASHBOARD.setBackground(new java.awt.Color(5, 185, 245));
        TMBOL_DASHBOARD.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/house-fill.png"))); // NOI18N
        TMBOL_DASHBOARD.addActionListener(this::TMBOL_DASHBOARDActionPerformed);

        TMBOL_KAMAR.setBackground(new java.awt.Color(5, 185, 245));
        TMBOL_KAMAR.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/bed-fill.png"))); // NOI18N
        TMBOL_KAMAR.addActionListener(this::TMBOL_KAMARActionPerformed);

        TMBOL_BANGUNAN.setBackground(new java.awt.Color(5, 185, 245));
        TMBOL_BANGUNAN.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/buildings-fill.png"))); // NOI18N
        TMBOL_BANGUNAN.addActionListener(this::TMBOL_BANGUNANActionPerformed);

        PANELKONTEN.setLayout(new java.awt.CardLayout());

        TMBOL_PENYEWA.setBackground(new java.awt.Color(5, 185, 245));
        TMBOL_PENYEWA.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/user-fill.png"))); // NOI18N
        TMBOL_PENYEWA.addActionListener(this::TMBOL_PENYEWAActionPerformed);

        jLabel7.setFont(new java.awt.Font("Corbel", 1, 24)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Dashboard");

        jLabel8.setFont(new java.awt.Font("Corbel", 1, 24)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Penyewa");

        jLabel10.setFont(new java.awt.Font("Corbel", 1, 24)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("Bangunan");

        jLabel11.setFont(new java.awt.Font("Corbel", 1, 24)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setText("Kamar");

        jLabel5.setFont(new java.awt.Font("Arial", 2, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(5, 185, 245));
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("Ketik NIK Terdaftar : ");

        INP_NIKDAFTAR.setBackground(new java.awt.Color(255, 255, 255));
        INP_NIKDAFTAR.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        INP_NIKDAFTAR.addActionListener(this::INP_NIKDAFTARActionPerformed);

        jLabel15.setFont(new java.awt.Font("Arial", 2, 18)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(5, 185, 245));
        jLabel15.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel15.setText("Pilih Nomor Kamar :");

        INP_PILNOMORKAMAR.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-+PILIH NOMOR KAMAR+-" }));
        INP_PILNOMORKAMAR.addActionListener(this::INP_PILNOMORKAMARActionPerformed);

        jLabel6.setFont(new java.awt.Font("Arial", 2, 18)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(204, 204, 0));
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setText("Harga Kamar Bulanan :");

        INP_HARGABULANANKAMAR.setEditable(false);
        INP_HARGABULANANKAMAR.setBackground(new java.awt.Color(255, 255, 255));
        INP_HARGABULANANKAMAR.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        INP_HARGABULANANKAMAR.addActionListener(this::INP_HARGABULANANKAMARActionPerformed);

        jLabel13.setFont(new java.awt.Font("Arial", 2, 18)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(5, 185, 245));
        jLabel13.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel13.setText("Tanggal Masuk :");

        INP_TGLMASUK.setBackground(new java.awt.Color(255, 255, 255));
        INP_TGLMASUK.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        INP_TGLMASUK.addActionListener(this::INP_TGLMASUKActionPerformed);

        jLabel14.setFont(new java.awt.Font("Arial", 2, 18)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(5, 185, 245));
        jLabel14.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel14.setText("Tanggal Jatuh Tempo :");

        INP_TGLJATUHTEMPO.setBackground(new java.awt.Color(255, 255, 255));
        INP_TGLJATUHTEMPO.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        INP_TGLJATUHTEMPO.addActionListener(this::INP_TGLJATUHTEMPOActionPerformed);

        jLabel16.setFont(new java.awt.Font("Arial", 2, 18)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(5, 185, 245));
        jLabel16.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel16.setText("Pilih Durasi Bayar :");

        INP_DURASIBAYAR.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-+PILIH DURASI BAYAR+-" }));
        INP_DURASIBAYAR.addActionListener(this::INP_DURASIBAYARActionPerformed);

        jLabel17.setFont(new java.awt.Font("Arial", 2, 18)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(5, 185, 245));
        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel17.setText("Periode Pembayaran :");

        INP_PERIODEBAYAR.setEditable(false);
        INP_PERIODEBAYAR.setBackground(new java.awt.Color(255, 255, 255));
        INP_PERIODEBAYAR.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        INP_PERIODEBAYAR.addActionListener(this::INP_PERIODEBAYARActionPerformed);

        jLabel18.setFont(new java.awt.Font("Arial", 2, 18)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(5, 185, 245));
        jLabel18.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel18.setText("Total Pembayaran :");

        INP_TOTALPEMBAYARAN.setEditable(false);
        INP_TOTALPEMBAYARAN.setBackground(new java.awt.Color(255, 255, 255));
        INP_TOTALPEMBAYARAN.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        INP_TOTALPEMBAYARAN.addActionListener(this::INP_TOTALPEMBAYARANActionPerformed);

        INP_METODEPEMBAYARAN.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-+PILIH METODE PEMBAYARAN+-", "Tunai", "Transfer Bank", "QRIS" }));
        INP_METODEPEMBAYARAN.addActionListener(this::INP_METODEPEMBAYARANActionPerformed);

        jLabel19.setFont(new java.awt.Font("Arial", 2, 18)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(5, 185, 245));
        jLabel19.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel19.setText("Metode Pembayaran :");

        BTN_KLUAR.setBackground(new java.awt.Color(204, 51, 0));
        BTN_KLUAR.setFont(new java.awt.Font("Leelawadee UI Semilight", 1, 16)); // NOI18N
        BTN_KLUAR.setForeground(new java.awt.Color(255, 255, 255));
        BTN_KLUAR.setText("HAPUS");
        BTN_KLUAR.addActionListener(this::BTN_KLUARActionPerformed);

        BTN_RESET.setBackground(new java.awt.Color(204, 204, 0));
        BTN_RESET.setFont(new java.awt.Font("Leelawadee UI Semilight", 1, 16)); // NOI18N
        BTN_RESET.setForeground(new java.awt.Color(51, 51, 51));
        BTN_RESET.setText("RESET");
        BTN_RESET.addActionListener(this::BTN_RESETActionPerformed);

        BTN_SIMPAN.setBackground(new java.awt.Color(0, 153, 0));
        BTN_SIMPAN.setFont(new java.awt.Font("Leelawadee UI Semilight", 1, 16)); // NOI18N
        BTN_SIMPAN.setForeground(new java.awt.Color(255, 255, 255));
        BTN_SIMPAN.setText("SIMPAN");
        BTN_SIMPAN.addActionListener(this::BTN_SIMPANActionPerformed);

        BTN_CARI.setBackground(new java.awt.Color(0, 102, 153));
        BTN_CARI.setFont(new java.awt.Font("Leelawadee UI Semilight", 1, 16)); // NOI18N
        BTN_CARI.setForeground(new java.awt.Color(255, 255, 255));
        BTN_CARI.setText("CARI");
        BTN_CARI.addActionListener(this::BTN_CARIActionPerformed);

        BTN_CETAK.setBackground(new java.awt.Color(5, 185, 245));
        BTN_CETAK.setFont(new java.awt.Font("Leelawadee UI Semilight", 1, 16)); // NOI18N
        BTN_CETAK.setForeground(new java.awt.Color(51, 51, 51));
        BTN_CETAK.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ikon/printer-fill.png"))); // NOI18N
        BTN_CETAK.addActionListener(this::BTN_CETAKActionPerformed);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "NIK", "Nama Penyewa", "Kamar", "Jatuh Tempo", "Periode", "Nominal Bayar", "Status Bayar", "Status Sewa"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        INP_NOMINALBAYAR.setBackground(new java.awt.Color(255, 255, 255));
        INP_NOMINALBAYAR.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        INP_NOMINALBAYAR.addActionListener(this::INP_NOMINALBAYARActionPerformed);

        jLabel20.setFont(new java.awt.Font("Arial", 2, 18)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(204, 204, 0));
        jLabel20.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel20.setText("Nominal Pembayaran :");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(TMBOL_DASHBOARD, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel7))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(TMBOL_BANGUNAN, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel10))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(TMBOL_KAMAR, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel11))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(TMBOL_PENYEWA, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel8)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(PANELKONTEN, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(106, 106, 106)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(INP_HARGABULANANKAMAR, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 361, Short.MAX_VALUE)
                                    .addComponent(jLabel6, javax.swing.GroupLayout.Alignment.LEADING))
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(INP_PILNOMORKAMAR, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(INP_NIKDAFTAR, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 361, Short.MAX_VALUE)
                                    .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.LEADING)))
                            .addComponent(jLabel15)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(INP_TGLJATUHTEMPO, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 361, Short.MAX_VALUE)
                                    .addComponent(jLabel14, javax.swing.GroupLayout.Alignment.LEADING))
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(INP_TGLMASUK, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 361, Short.MAX_VALUE)
                                    .addComponent(jLabel13, javax.swing.GroupLayout.Alignment.LEADING))))
                        .addGap(30, 30, 30)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(INP_METODEPEMBAYARAN, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel19, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(INP_TOTALPEMBAYARAN, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 361, Short.MAX_VALUE)
                                .addComponent(jLabel16, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(INP_PERIODEBAYAR, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 361, Short.MAX_VALUE)
                                .addComponent(jLabel17, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel18, javax.swing.GroupLayout.Alignment.LEADING))
                            .addComponent(INP_DURASIBAYAR, javax.swing.GroupLayout.PREFERRED_SIZE, 369, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(INP_NOMINALBAYAR, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 361, Short.MAX_VALUE)
                                .addComponent(jLabel20, javax.swing.GroupLayout.Alignment.LEADING))))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(BTN_CETAK)
                        .addGap(18, 18, 18)
                        .addComponent(BTN_CARI)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(BTN_SIMPAN)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(BTN_RESET, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(BTN_KLUAR, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 950, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 34, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(jLabel4))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(121, 121, 121)
                        .addComponent(jLabel1)))
                .addGap(221, 221, 221))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(249, 249, 249)
                                .addComponent(PANELKONTEN, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(128, 128, 128)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(TMBOL_DASHBOARD, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(21, 21, 21)
                                        .addComponent(jLabel7)))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(TMBOL_BANGUNAN, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(22, 22, 22)
                                        .addComponent(jLabel10)))
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(18, 18, 18)
                                        .addComponent(TMBOL_KAMAR, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(36, 36, 36)
                                        .addComponent(jLabel11)))
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(18, 18, 18)
                                        .addComponent(TMBOL_PENYEWA, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(35, 35, 35)
                                        .addComponent(jLabel8)))))
                        .addGap(752, 752, 752)
                        .addComponent(jLabel1)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel16)
                                .addGap(54, 54, 54)
                                .addComponent(jLabel17)
                                .addGap(130, 130, 130))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(71, 71, 71)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(INP_PERIODEBAYAR, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel5)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                            .addComponent(INP_NIKDAFTAR, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(INP_DURASIBAYAR, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jLabel15)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(INP_PILNOMORKAMAR, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel6)
                                    .addComponent(jLabel18))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(INP_HARGABULANANKAMAR, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(INP_TOTALPEMBAYARAN, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addComponent(jLabel19))
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(INP_METODEPEMBAYARAN, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addComponent(jLabel13)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addComponent(INP_TGLMASUK, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel14)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(INP_TGLJATUHTEMPO, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel20)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(INP_NOMINALBAYAR, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(BTN_SIMPAN, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(BTN_CETAK, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(BTN_KLUAR, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(BTN_RESET, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(BTN_CARI, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 209, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(472, 472, 472))))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void TMBOL_DASHBOARDActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TMBOL_DASHBOARDActionPerformed
        // TODO add your handling code here:
        com.mycompany.projek_uas_pboii.Utama.Dashboard_Utama HALUTAMA = new com.mycompany.projek_uas_pboii.Utama.Dashboard_Utama();
        HALUTAMA.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_TMBOL_DASHBOARDActionPerformed

    private void TMBOL_KAMARActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TMBOL_KAMARActionPerformed
        // TODO add your handling code here:
        com.mycompany.projek_uas_pboii.Kamar.Kamar HALKAMAR = new com.mycompany.projek_uas_pboii.Kamar.Kamar();
        HALKAMAR.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_TMBOL_KAMARActionPerformed

    private void TMBOL_BANGUNANActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TMBOL_BANGUNANActionPerformed
        // TODO add your handling code here:
        // 1. Panggil file JFrame tujuan
        com.mycompany.projek_uas_pboii.Bangunan.Bangunan HALBANGUNAN = new com.mycompany.projek_uas_pboii.Bangunan.Bangunan();

        // 2. Tampilkan JFrame tujuan
        HALBANGUNAN.setVisible(true);

        // 3. Tutup JFrame Dashboard saat ini
        this.dispose();
    }//GEN-LAST:event_TMBOL_BANGUNANActionPerformed

    private void TMBOL_PENYEWAActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TMBOL_PENYEWAActionPerformed
        // TODO add your handling code here:
        com.mycompany.projek_uas_pboii.penyewa.Penyewa HALPENYEWA = new com.mycompany.projek_uas_pboii.penyewa.Penyewa();
        HALPENYEWA.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_TMBOL_PENYEWAActionPerformed

    private void INP_NIKDAFTARActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_INP_NIKDAFTARActionPerformed
        String nik = INP_NIKDAFTAR.getText().trim();
        if (nik.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ketik NIK Penyewa terlebih dahulu!");
            return;
        }

        String namaPenyewa = DAOPEMBAYARAN.getNamaPenyewaByNik(nik);
        if (namaPenyewa == null) {
            JOptionPane.showMessageDialog(this, "NIK " + nik + " belum terdaftar di Data Penyewa!");
            return;
        }

        POJOPembayaran sewaAktif = DAOPEMBAYARAN.getSewaAktifByNik(nik);
        if (sewaAktif != null) {
            // Penyewa sudah punya sewa aktif -> kunci kamar & tgl masuk, siap perpanjang bulan berikutnya
            ID_SEWA_AKTIF = sewaAktif.getIdSewa();
            INP_PILNOMORKAMAR.setSelectedItem(sewaAktif.getNomorKamar());
            INP_PILNOMORKAMAR.setEnabled(false);
            INP_HARGABULANANKAMAR.setText(String.valueOf(sewaAktif.getHargaBulanan()));
            INP_TGLMASUK.setText(sewaAktif.getTglMasuk());
            INP_TGLMASUK.setEditable(false);
            INP_TGLJATUHTEMPO.setText(sewaAktif.getTglJatuhTempo());
            JOptionPane.showMessageDialog(this, "Penyewa " + namaPenyewa + " aktif di Kamar " + sewaAktif.getNomorKamar() + ". Silakan pilih durasi bayar.");
        } else {
            // Penyewa baru masuk kos
            ID_SEWA_AKTIF = 0;
            INP_PILNOMORKAMAR.setEnabled(true);
            INP_TGLMASUK.setEditable(true);
            JOptionPane.showMessageDialog(this, "Penyewa " + namaPenyewa + " ditemukan (Kontrak Baru). Silakan pilih kamar.");
        }
    }//GEN-LAST:event_INP_NIKDAFTARActionPerformed

    private void INP_HARGABULANANKAMARActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_INP_HARGABULANANKAMARActionPerformed
        // TODO add your handling code here:

    }//GEN-LAST:event_INP_HARGABULANANKAMARActionPerformed

    private void INP_TGLMASUKActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_INP_TGLMASUKActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_INP_TGLMASUKActionPerformed

    private void INP_TGLJATUHTEMPOActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_INP_TGLJATUHTEMPOActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_INP_TGLJATUHTEMPOActionPerformed

    private void INP_PERIODEBAYARActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_INP_PERIODEBAYARActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_INP_PERIODEBAYARActionPerformed

    private void INP_TOTALPEMBAYARANActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_INP_TOTALPEMBAYARANActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_INP_TOTALPEMBAYARANActionPerformed

    private void INP_PILNOMORKAMARActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_INP_PILNOMORKAMARActionPerformed
        // TODO add your handling code here:
        if (INP_PILNOMORKAMAR.getSelectedIndex() > 0) {
            String noKamar = INP_PILNOMORKAMAR.getSelectedItem().toString();
            int harga = DAOPEMBAYARAN.getHargaByNomorKamar(noKamar);
            INP_HARGABULANANKAMAR.setText(String.valueOf(harga));
            hitungTotalDanPeriode();
        } else {
            INP_HARGABULANANKAMAR.setText("");
            INP_TOTALPEMBAYARAN.setText("");
        }
    }//GEN-LAST:event_INP_PILNOMORKAMARActionPerformed

    private void INP_DURASIBAYARActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_INP_DURASIBAYARActionPerformed
        // TODO add your handling code here:
        hitungTotalDanPeriode();
    }//GEN-LAST:event_INP_DURASIBAYARActionPerformed

    private void BTN_KLUARActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BTN_KLUARActionPerformed
        // TODO add your handling code here:
        if (ID_PEMBAYARAN_TERPILIH == 0) {
            JOptionPane.showMessageDialog(this, "Klik baris transaksi pada tabel yang ingin dihapus terlebih dahulu!");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus transaksi pembayaran periode " + INP_PERIODEBAYAR.getText() + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            if (DAOPEMBAYARAN.hapusPembayaran(ID_PEMBAYARAN_TERPILIH)) {
                JOptionPane.showMessageDialog(this, "Transaksi pembayaran berhasil dihapus!");
                muatTabelPembayaran();
                resetForm();
            }
        }
    }//GEN-LAST:event_BTN_KLUARActionPerformed

    private void BTN_RESETActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BTN_RESETActionPerformed
        resetForm();
        muatTabelPembayaran();
        // TODO add your handling code here:
    }//GEN-LAST:event_BTN_RESETActionPerformed

    private void BTN_SIMPANActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BTN_SIMPANActionPerformed
        try {
            String nik = INP_NIKDAFTAR.getText().trim();
            String periode = INP_PERIODEBAYAR.getText().trim();

            if (nik.isEmpty() || INP_PILNOMORKAMAR.getSelectedIndex() == 0 || INP_METODEPEMBAYARAN.getSelectedIndex() == 0) {
                JOptionPane.showMessageDialog(this, "Lengkapi NIK, Nomor Kamar, dan Metode Pembayaran!");
                return;
            }

            String metode = INP_METODEPEMBAYARAN.getSelectedItem().toString();

            // Mode UBAH transaksi terpilih
            if (ID_PEMBAYARAN_TERPILIH > 0) {
                if (DAOPEMBAYARAN.ubahPembayaran(ID_PEMBAYARAN_TERPILIH, periode, metode)) {
                    JOptionPane.showMessageDialog(this, "Data transaksi pembayaran berhasil diubah!");
                    muatTabelPembayaran();
                    resetForm();
                }
                return;
            }

            // Mode SIMPAN transaksi baru
            int durasi = getAngkaDurasi();
            if (durasi == 0) {
                JOptionPane.showMessageDialog(this, "Pilih Durasi Bayar terlebih dahulu!");
                return;
            }

            String nominalStr = INP_NOMINALBAYAR.getText().trim();
            if (nominalStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Masukkan Nominal Pembayaran terlebih dahulu!");
                INP_NOMINALBAYAR.requestFocus();
                return;
            }

            int totalTagihan;
            int nominalDibayar;
            try {
                totalTagihan = Integer.parseInt(INP_TOTALPEMBAYARAN.getText().trim());
                nominalDibayar = Integer.parseInt(nominalStr);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Nominal Pembayaran harus berupa angka bulat!");
                INP_NOMINALBAYAR.requestFocus();
                return;
            }

            if (nominalDibayar <= 0) {
                JOptionPane.showMessageDialog(this, "Nominal Pembayaran harus lebih dari 0!");
                INP_NOMINALBAYAR.requestFocus();
                return;
            }

            if (nominalDibayar > totalTagihan) {
                JOptionPane.showMessageDialog(this, "Nominal Pembayaran tidak boleh melebihi Total Tagihan (" + totalTagihan + ")!");
                INP_NOMINALBAYAR.requestFocus();
                return;
            }

            POJOPembayaran data = new POJOPembayaran();
            data.setIdSewa(ID_SEWA_AKTIF);
            data.setNik(nik);
            data.setNomorKamar(INP_PILNOMORKAMAR.getSelectedItem().toString());
            data.setTglMasuk(INP_TGLMASUK.getText().trim());
            data.setTglJatuhTempo(INP_TGLJATUHTEMPO.getText().trim());
            data.setPeriode(periode);
            data.setTotalTagihan(totalTagihan);
            data.setNominalBayar(nominalDibayar);
            data.setMetodeBayar(metode);

            if (DAOPEMBAYARAN.simpanPembayaran(data, durasi, SesiPengurus.getIdPengurus())) {
                String statusHasil = (nominalDibayar >= totalTagihan) ? "LUNAS" : "CICIL";
                JOptionPane.showMessageDialog(this, "Transaksi berhasil disimpan dengan status: " + statusHasil);
                muatTabelPembayaran();
                resetForm();
            }
        } catch (SQLException ex) {
            System.getLogger(Pembayaran.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }//GEN-LAST:event_BTN_SIMPANActionPerformed

    private void BTN_CARIActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BTN_CARIActionPerformed
        // TODO add your handling code here:
        String nik = INP_NIKDAFTAR.getText().trim();
        String noKamar = (INP_PILNOMORKAMAR.getSelectedIndex() > 0) ? INP_PILNOMORKAMAR.getSelectedItem().toString() : "";
        String periode = INP_PERIODEBAYAR.getText().trim();
        String metode = (INP_METODEPEMBAYARAN.getSelectedIndex() > 0) ? INP_METODEPEMBAYARAN.getSelectedItem().toString() : "";

        if (nik.isEmpty() && noKamar.isEmpty() && periode.isEmpty() && metode.isEmpty()) {
            muatTabelPembayaran();
            return;
        }

        List<String> teksFilter = new ArrayList<>();
        if (!nik.isEmpty()) {
            teksFilter.add("NIK " + nik);
        }
        if (!noKamar.isEmpty()) {
            teksFilter.add("Kamar " + noKamar);
        }
        if (!periode.isEmpty()) {
            teksFilter.add("Periode " + periode);
        }
        if (!metode.isEmpty()) {
            teksFilter.add("Metode " + metode);
        }
        INFO_FILTER = "Keterangan : " + String.join(", ", teksFilter);

        List<POJOPembayaran> hasil = DAOPEMBAYARAN.cariPembayaranDinamis(nik, noKamar, periode, metode);
        tampilkanKeTabel(hasil);

        if (hasil.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Data pembayaran tidak ditemukan.");
        }
    }//GEN-LAST:event_BTN_CARIActionPerformed

    private void BTN_CETAKActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BTN_CETAKActionPerformed
        // TODO add your handling code here:
       if (DATA_TAMPIL == null || DATA_TAMPIL.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tidak ada data pembayaran di tabel untuk dicetak!");
            return;
        }

        try (InputStream fileJRXML = getClass().getResourceAsStream("LaporanDataPembayaran.jrxml")) {
            if (fileJRXML == null) {
                JOptionPane.showMessageDialog(this, "File LaporanDataPembayaran.jrxml tidak ditemukan! Pastikan proyek sudah di-Build.");
                return;
            }

            JasperReport jasperReport = JasperCompileManager.compileReport(fileJRXML);

            Map<String, Object> parameter = new HashMap<>();
            parameter.put("INFO_FILTER", INFO_FILTER);

            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(DATA_TAMPIL);
            JasperPrint jp = JasperFillManager.fillReport(jasperReport, parameter, dataSource);

            JasperViewer.viewReport(jp, false);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak laporan pembayaran:\n" + e.getMessage());
            e.printStackTrace();
        }
    }//GEN-LAST:event_BTN_CETAKActionPerformed

    private void INP_METODEPEMBAYARANActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_INP_METODEPEMBAYARANActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_INP_METODEPEMBAYARANActionPerformed

    private void INP_NOMINALBAYARActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_INP_NOMINALBAYARActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_INP_NOMINALBAYARActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Pembayaran().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BTN_CARI;
    private javax.swing.JButton BTN_CETAK;
    private javax.swing.JButton BTN_KLUAR;
    private javax.swing.JButton BTN_RESET;
    private javax.swing.JButton BTN_SIMPAN;
    private javax.swing.JComboBox<String> INP_DURASIBAYAR;
    private javax.swing.JTextField INP_HARGABULANANKAMAR;
    private javax.swing.JComboBox<String> INP_METODEPEMBAYARAN;
    private javax.swing.JTextField INP_NIKDAFTAR;
    private javax.swing.JTextField INP_NOMINALBAYAR;
    private javax.swing.JTextField INP_PERIODEBAYAR;
    private javax.swing.JComboBox<String> INP_PILNOMORKAMAR;
    private javax.swing.JTextField INP_TGLJATUHTEMPO;
    private javax.swing.JTextField INP_TGLMASUK;
    private javax.swing.JTextField INP_TOTALPEMBAYARAN;
    private java.awt.Panel PANELKONTEN;
    private javax.swing.JButton TMBOL_BANGUNAN;
    private javax.swing.JButton TMBOL_DASHBOARD;
    private javax.swing.JButton TMBOL_KAMAR;
    private javax.swing.JButton TMBOL_PENYEWA;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}
