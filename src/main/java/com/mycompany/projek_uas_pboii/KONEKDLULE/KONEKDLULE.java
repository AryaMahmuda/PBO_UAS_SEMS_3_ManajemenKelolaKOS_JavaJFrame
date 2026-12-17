/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.projek_uas_pboii.KONEKDLULE;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author ASUS VIVOBOOK
 */
public class KONEKDLULE {
    private static final String URL = "jdbc:mysql://localhost:3306/pboii_manajemen_kos";
    private static final String USER = "root";
    private static final String PASS = "arya20070418";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
