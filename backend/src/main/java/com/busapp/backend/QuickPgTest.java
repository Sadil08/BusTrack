package com.busapp.backend;

import java.sql.*;

public class QuickPgTest {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://db.uwjlaekaynsaekziwkpv.supabase.co:6543/postgres?sslmode=require";
        String user = "postgres.uwjlaekaynsaekziwkpv";
        String pass = "Imation@STC@123";
        System.out.println("Connecting to: " + url + " as " + user);
        try (Connection c = DriverManager.getConnection(url, user, pass)) {
            System.out.println("Connected: " + c.getMetaData().getDatabaseProductName() + " " + c.getMetaData().getDatabaseProductVersion());
        } catch (SQLException e) {
            System.out.println("FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
