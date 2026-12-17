/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author ASUS VIVOBOOK
 */
package com.mycompany.projek_uas_pboii.Kamar;
public class POJOKamar {

    private String kodeBangunan;
    private String nomorKamar;
    private String fasilitas;
    private int hargaBulanan;
    private String statusKamar;

    public POJOKamar() {
    }

    public POJOKamar(String kodeBangunan, String nomorKamar, String fasilitas, int hargaBulanan, String statusKamar) {
        this.kodeBangunan = kodeBangunan;
        this.nomorKamar = nomorKamar;
        this.fasilitas = fasilitas;
        this.hargaBulanan = hargaBulanan;
        this.statusKamar = statusKamar;
    }

    public String getKodeBangunan() {
        return kodeBangunan;
    }

    public void setKodeBangunan(String kodeBangunan) {
        this.kodeBangunan = kodeBangunan;
    }

    public String getNomorKamar() {
        return nomorKamar;
    }

    public void setNomorKamar(String nomorKamar) {
        this.nomorKamar = nomorKamar;
    }

    public String getFasilitas() {
        return fasilitas;
    }

    public void setFasilitas(String fasilitas) {
        this.fasilitas = fasilitas;
    }

    public int getHargaBulanan() {
        return hargaBulanan;
    }

    public void setHargaBulanan(int hargaBulanan) {
        this.hargaBulanan = hargaBulanan;
    }

    public String getStatusKamar() {
        return statusKamar;
    }

    public void setStatusKamar(String statusKamar) {
        this.statusKamar = statusKamar;
    }
}
