
    /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author ASUS VIVOBOOK
 */
package com.mycompany.projek_uas_pboii.Bangunan;

public class POJOBangunan {
    private int idBangunan;
    private String kodeBangun;
    private String namaBangunan;
    private String status;

    public POJOBangunan() {
    }

    public POJOBangunan(String kodeBangun, String namaBangunan, String status) {
        this.kodeBangun = kodeBangun;
        this.namaBangunan = namaBangunan;
        this.status = status;
    }

    public POJOBangunan(int idBangunan, String kodeBangun, String namaBangunan, String status) {
        this.idBangunan = idBangunan;
        this.kodeBangun = kodeBangun;
        this.namaBangunan = namaBangunan;
        this.status = status;
    }

    public int getIdBangunan() {
        return idBangunan;
    }

    public void setIdBangunan(int idBangunan) {
        this.idBangunan = idBangunan;
    }

    public String getKodeBangun() {
        return kodeBangun;
    }

    public void setKodeBangun(String kodeBangun) {
        this.kodeBangun = kodeBangun;
    }

    public String getNamaBangunan() {
        return namaBangunan;
    }

    public void setNamaBangunan(String namaBangunan) {
        this.namaBangunan = namaBangunan;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
