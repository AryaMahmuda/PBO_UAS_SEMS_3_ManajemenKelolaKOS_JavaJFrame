/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author ASUS VIVOBOOK
 */
package com.mycompany.projek_uas_pboii.pembayaran;
public class POJOPembayaran {

    private int idPembayaran;
    private int idSewa;
    private String nik;
    private String namaPenyewa;
    private String nomorKamar;
    private int hargaBulanan;
    private String tglMasuk;
    private String tglJatuhTempo;
    private String periode;
    private int totalTagihan;
    private int nominalBayar;
    private String metodeBayar;
    private String statusBayar;
    private String statusSewa;

    public POJOPembayaran() {
    }

    public POJOPembayaran(int idPembayaran, int idSewa, String nik, String namaPenyewa, String nomorKamar,
            int hargaBulanan, String tglMasuk, String tglJatuhTempo, String periode,
            int totalTagihan, int nominalBayar, String metodeBayar, String statusBayar, String statusSewa) {
        this.idPembayaran = idPembayaran;
        this.idSewa = idSewa;
        this.nik = nik;
        this.namaPenyewa = namaPenyewa;
        this.nomorKamar = nomorKamar;
        this.hargaBulanan = hargaBulanan;
        this.tglMasuk = tglMasuk;
        this.tglJatuhTempo = tglJatuhTempo;
        this.periode = periode;
        this.totalTagihan = totalTagihan;
        this.nominalBayar = nominalBayar;
        this.metodeBayar = metodeBayar;
        this.statusBayar = statusBayar;
        this.statusSewa = statusSewa;
    }

    public int getIdPembayaran() {
        return idPembayaran;
    }

    public void setIdPembayaran(int idPembayaran) {
        this.idPembayaran = idPembayaran;
    }

    public int getIdSewa() {
        return idSewa;
    }

    public void setIdSewa(int idSewa) {
        this.idSewa = idSewa;
    }

    public String getNik() {
        return nik;
    }

    public void setNik(String nik) {
        this.nik = nik;
    }

    public String getNamaPenyewa() {
        return namaPenyewa;
    }

    public void setNamaPenyewa(String namaPenyewa) {
        this.namaPenyewa = namaPenyewa;
    }

    public String getNomorKamar() {
        return nomorKamar;
    }

    public void setNomorKamar(String nomorKamar) {
        this.nomorKamar = nomorKamar;
    }

    public int getHargaBulanan() {
        return hargaBulanan;
    }

    public void setHargaBulanan(int hargaBulanan) {
        this.hargaBulanan = hargaBulanan;
    }

    public String getTglMasuk() {
        return tglMasuk;
    }

    public void setTglMasuk(String tglMasuk) {
        this.tglMasuk = tglMasuk;
    }

    public String getTglJatuhTempo() {
        return tglJatuhTempo;
    }

    public void setTglJatuhTempo(String tglJatuhTempo) {
        this.tglJatuhTempo = tglJatuhTempo;
    }

    public String getPeriode() {
        return periode;
    }

    public void setPeriode(String periode) {
        this.periode = periode;
    }

    public int getTotalTagihan() {
        return totalTagihan;
    }

    public void setTotalTagihan(int totalTagihan) {
        this.totalTagihan = totalTagihan;
    }

    public int getNominalBayar() {
        return nominalBayar;
    }

    public void setNominalBayar(int nominalBayar) {
        this.nominalBayar = nominalBayar;
    }

    public String getMetodeBayar() {
        return metodeBayar;
    }

    public void setMetodeBayar(String metodeBayar) {
        this.metodeBayar = metodeBayar;
    }

    public String getStatusBayar() {
        return statusBayar;
    }

    public void setStatusBayar(String statusBayar) {
        this.statusBayar = statusBayar;
    }

    public String getStatusSewa() {
        return statusSewa;
    }

    public void setStatusSewa(String statusSewa) {
        this.statusSewa = statusSewa;
    }
}
