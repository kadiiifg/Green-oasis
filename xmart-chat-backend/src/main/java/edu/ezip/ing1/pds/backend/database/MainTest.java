package edu.ezip.ing1.pds.backend.database;
public class MainTest {
    public static void main(String[] args) {
        // Insert
        Create.insertPlant("Basilic", "Ocimum basilicum");

        // Read
        Read.getAllPlants();

        // Update id 1 par exemple
        Update.updatePlant(1, "Basilic Grand Vert", "Ocimum basilicum");

        // Delete l'id 1 par exemple
        Delete.deletePlantById(1);

        // Afficher les statistiques du pool
        DataSource.printPoolStats();

        // Fermer proprement toutes les connexions
        DataSource.shutdown();
    }
}
