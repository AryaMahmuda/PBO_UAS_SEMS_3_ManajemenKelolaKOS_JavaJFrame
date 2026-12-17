/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author ASUS VIVOBOOK
 */
package com.mycompany.projek_uas_pboii.penyewa;
public class POJOPenyewa {
    private String nik;
    private String namaLengkap;
    private String noWa;
    private String kontakDarurat;
    private String statusAktivitas;
    private String alamatAsal;

    public POJOPenyewa() {
    }

    public POJOPenyewa(String nik, String namaLengkap, String noWa, String kontakDarurat, String statusAktivitas, String alamatAsal) {
        this.nik = nik;
        this.namaLengkap = namaLengkap;
        this.noWa = noWa;
        this.kontakDarurat = kontakDarurat;
        this.statusAktivitas = statusAktivitas;
        this.alamatAsal = alamatAsal;
    }

    public String getNik() {
        return nik;
    }

    public void setNik(String nik) {
        this.nik = nik;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public String getNoWa() {
        return noWa;
    }

    public void setNoWa(String noWa) {
        this.noWa = noWa;
    }

    public String getKontakDarurat() {
        return kontakDarurat;
    }

    public void setKontakDarurat(String kontakDarurat) {
        this.kontakDarurat = kontakDarurat;
    }

    public String getStatusAktivitas() {
        return statusAktivitas;
    }

    public void setStatusAktivitas(String statusAktivitas) {
        this.statusAktivitas = statusAktivitas;
    }

    public String getAlamatAsal() {
        return alamatAsal;
    }

    public void setAlamatAsal(String alamatAsal) {
        this.alamatAsal = alamatAsal;
    }
}
