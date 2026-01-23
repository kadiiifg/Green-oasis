package edu.ezip.ing1.pds.backend.database;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class Delete
{
    public static void deleteParcelle(int id) {
        // Mise à jour de la requête SQL pour cibler la table 'parcelles'
        String sql = "DELETE FROM parcelles WHERE id = ?";

        try (Connection conn = Geeks.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int rows = stmt.executeUpdate();

            System.out.println(rows + " parcelle supprimée avec succès.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
