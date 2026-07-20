package edu.ezip.ing1.pds.backend.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CapteurDao {

    // YAHYA — SELECT capteurs d'une parcelle
    public static List<String> selectByParcelle(int idParcelle) {
        List<String> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT c.id_capteur, c.reference, c.type, c.modele, c.activite, " +
                            "       s.valeur_min, s.valeur_max " +
                            "FROM capteurs c " +
                            "LEFT JOIN seuil s ON s.id_capteur = c.id_capteur " +
                            "WHERE c.id_parcelle = ?");
            ps.setInt(1, idParcelle);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                result.add(rs.getInt("id_capteur")
                        + "|" + rs.getString("reference")
                        + "|" + rs.getString("type")
                        + "|" + rs.getString("modele")
                        + "|" + rs.getBoolean("activite")
                        + "|" + rs.getDouble("valeur_min")
                        + "|" + rs.getDouble("valeur_max"));
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            System.err.println("Erreur SELECT capteurs : " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
        return result;
    }

    // YAHYA — SELECT tous les capteurs (admin dashboard)
    public static int countActifs() {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                    "SELECT COUNT(*) AS nb FROM capteurs WHERE activite = true");
            if (rs.next()) {
                int nb = rs.getInt("nb");
                rs.close();
                stmt.close();
                return nb;
            }
        } catch (Exception e) {
            System.err.println("Erreur COUNT capteurs : " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
        return 0;
    }

    // NOUVEAU — Valider les seuils
    public static boolean validateSeuil(double min, double max) {
        return min <= max;
    }

    // ILYAS — UPDATE seuil d'un capteur (admin)
    public static int updateSeuil(int idCapteur, double min, double max) {
        int lignes = 0;
        if (!validateSeuil(min, max)) {
            System.err.println("Erreur UPDATE seuil : seuil_min > seuil_max");
            return -1;
        }
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE seuil SET valeur_min = ?, valeur_max = ? WHERE id_capteur = ?");
            ps.setDouble(1, min);
            ps.setDouble(2, max);
            ps.setInt(3, idCapteur);
            lignes = ps.executeUpdate();
            ps.close();
        } catch (Exception e) {
            System.err.println("Erreur UPDATE seuil : " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
        return lignes;
    }

    // INSERT — Créer un capteur + son seuil associé
    public static String insertWithSeuil(String reference, String type, String modele, boolean actif,
                                 int idParcelle, double seuilMin, double seuilMax) {
        if (!validateSeuil(seuilMin, seuilMax)) {
            return "ERROR:Le seuil minimum ne peut pas être supérieur au seuil maximum";
        }
        Connection conn = null;
        try {
            conn = DataSource.getConnection();

            // Vérifier que la parcelle existe
            PreparedStatement checkP = conn.prepareStatement(
                    "SELECT COUNT(*) FROM PARCELLE WHERE id_parcelle = ?");
            checkP.setInt(1, idParcelle);
            ResultSet rsP = checkP.executeQuery();
            if (rsP.next() && rsP.getInt(1) == 0) {
                rsP.close(); checkP.close();
                return "PARCELLE_NOT_FOUND";
            }
            rsP.close(); checkP.close();

            // Insérer le capteur
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO capteurs (reference, type, modele, date_installation, activite, id_parcelle) " +
                    "VALUES (?, ?, ?, CURDATE(), ?, ?)", Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, reference);
            ps.setString(2, type);
            ps.setString(3, modele);
            ps.setBoolean(4, actif);
            ps.setInt(5, idParcelle);
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            int newId = -1;
            if (keys.next()) {
                newId = keys.getInt(1);
            }
            keys.close();
            ps.close();

            // Insérer le seuil associé
            if (newId > 0) {
                PreparedStatement psSeuil = conn.prepareStatement(
                        "INSERT INTO seuil (type_capteur, valeur_min, valeur_max, id_capteur) VALUES (?, ?, ?, ?)");
                psSeuil.setString(1, type);
                psSeuil.setDouble(2, seuilMin);
                psSeuil.setDouble(3, seuilMax);
                psSeuil.setInt(4, newId);
                psSeuil.executeUpdate();
                psSeuil.close();
            }

            return "OK";
        } catch (Exception e) {
            System.err.println("Erreur INSERT capteur : " + e.getMessage());
            return "ERROR:" + e.getMessage();
        } finally {
            DataSource.releaseConnection(conn);
        }
    }

    // DELETE — Supprimer un capteur et son seuil
    public static String delete(int idCapteur) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();

            // Vérifier s'il y a des relevés liés
            PreparedStatement checkR = conn.prepareStatement(
                    "SELECT COUNT(*) FROM releves WHERE id_capteur = ?");
            checkR.setInt(1, idCapteur);
            ResultSet rsR = checkR.executeQuery();
            if (rsR.next() && rsR.getInt(1) > 0) {
                // Supprimer les alertes liées aux relevés de ce capteur
                conn.prepareStatement(
                    "DELETE FROM alertes WHERE id_releve IN (SELECT id_releve FROM releves WHERE id_capteur = " + idCapteur + ")"
                ).executeUpdate();
                // Supprimer les relevés
                conn.prepareStatement(
                    "DELETE FROM releves WHERE id_capteur = " + idCapteur
                ).executeUpdate();
            }
            rsR.close(); checkR.close();

            // Supprimer le seuil
            PreparedStatement psSeuil = conn.prepareStatement(
                    "DELETE FROM seuil WHERE id_capteur = ?");
            psSeuil.setInt(1, idCapteur);
            psSeuil.executeUpdate();
            psSeuil.close();

            // Supprimer le capteur
            PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM capteurs WHERE id_capteur = ?");
            ps.setInt(1, idCapteur);
            int lignes = ps.executeUpdate();
            ps.close();

            return lignes > 0 ? "OK" : "NOT_FOUND";
        } catch (Exception e) {
            System.err.println("Erreur DELETE capteur : " + e.getMessage());
            return "ERROR:" + e.getMessage();
        } finally {
            DataSource.releaseConnection(conn);
        }
    }
}