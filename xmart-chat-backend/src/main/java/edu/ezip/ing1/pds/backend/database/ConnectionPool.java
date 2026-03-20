package edu.ezip.ing1.pds.backend.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.LinkedList;

public class ConnectionPool {
    private LinkedList<Connection> libres  = new LinkedList<>();
    private LinkedList<Connection> enCours = new LinkedList<>();

    public ConnectionPool(String url, String user, String password, int taille) {
        System.out.println("Initialisation du pool de connexions JDBC...");
        for (int i = 0; i < taille; i++) {
            try {
                Connection conn = DriverManager.getConnection(url, user, password);
                libres.add(conn);
            } catch (SQLException e) {
                System.err.println("Erreur creation connexion : " + e.getMessage());
            }
        }
        System.out.println("Pool initialise avec " + libres.size() + " connexions");
    }

    public synchronized Connection getConnection() {
        if (libres.isEmpty()) {
            System.err.println("Aucune connexion disponible !");
            return null;
        }
        Connection conn = libres.removeFirst();
        enCours.add(conn);
        return conn;
    }

    public synchronized void releaseConnection(Connection conn) {
        if (conn != null) {
            enCours.remove(conn);
            libres.add(conn);
        }
    }

    public synchronized void fermerTout() {
        for (Connection conn : libres)  try { conn.close(); } catch (SQLException ignored) {}
        for (Connection conn : enCours) try { conn.close(); } catch (SQLException ignored) {}
        System.out.println("Toutes les connexions fermees.");
    }

    public synchronized int getNbLibres() { return libres.size(); }
}
