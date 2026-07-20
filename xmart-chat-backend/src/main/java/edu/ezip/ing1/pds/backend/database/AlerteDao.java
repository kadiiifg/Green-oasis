package edu.ezip.ing1.pds.backend.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AlerteDao {

    public static class Alerte {
        public int id_alerte;
        public String message;
        public int id_parcelle;
        public String email_destinataire; // Optionnel, selon le besoin
    }

    public static boolean insertAlerte(int idCapteur, String type, String message) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            
            // 1. Trouver la parcelle associée au capteur
            int idParcelle = -1;
            PreparedStatement psP = conn.prepareStatement("SELECT id_parcelle FROM capteurs WHERE id_capteur = ?");
            psP.setInt(1, idCapteur);
            ResultSet rsP = psP.executeQuery();
            if (rsP.next()) {
                idParcelle = rsP.getInt("id_parcelle");
            }
            rsP.close();
            psP.close();
            
            if (idParcelle == -1) return false;

            // 2. Créer un relevé fictif pour l'alerte (car id_releve est NOT NULL dans la table alertes)
            int idReleve = -1;
            PreparedStatement psR = conn.prepareStatement(
                "INSERT INTO releves (date_releve, id_capteur, id_parcelle) VALUES (NOW(), ?, ?)", 
                Statement.RETURN_GENERATED_KEYS
            );
            psR.setInt(1, idCapteur);
            psR.setInt(2, idParcelle);
            psR.executeUpdate();
            ResultSet rsR = psR.getGeneratedKeys();
            if (rsR.next()) {
                idReleve = rsR.getInt(1);
            }
            rsR.close();
            psR.close();

            // 3. Insérer l'alerte
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO alertes (date_alerte, message, seuil_atteint, id_releve, id_parcelle, email_envoye) " +
                "VALUES (NOW(), ?, 0, ?, ?, FALSE)"
            );
            ps.setString(1, message);
            ps.setInt(2, idReleve);
            ps.setInt(3, idParcelle);
            int lignes = ps.executeUpdate();
            ps.close();
            
            return lignes > 0;
        } catch (Exception e) {
            System.err.println("Erreur insertAlerte : " + e.getMessage());
            return false;
        } finally {
            DataSource.releaseConnection(conn);
        }
    }

    public static List<Alerte> getAlertesNonEnvoyees() {
        List<Alerte> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT id_alerte, message, id_parcelle FROM alertes WHERE email_envoye = FALSE"
            );
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Alerte a = new Alerte();
                a.id_alerte = rs.getInt("id_alerte");
                a.message = rs.getString("message");
                a.id_parcelle = rs.getInt("id_parcelle");
                result.add(a);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("email_envoye")) {
                return result;
            }
            System.err.println("Erreur getAlertesNonEnvoyees : " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Erreur getAlertesNonEnvoyees : " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
        return result;
    }

    public static void marquerCommeEnvoyee(int idAlerte) {
        Connection conn = null;
        try {
            conn = DataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE alertes SET email_envoye = TRUE WHERE id_alerte = ?"
            );
            ps.setInt(1, idAlerte);
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("email_envoye")) {
                return;
            }
            System.err.println("Erreur marquerCommeEnvoyee : " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Erreur marquerCommeEnvoyee : " + e.getMessage());
        } finally {
            DataSource.releaseConnection(conn);
        }
    }
}
