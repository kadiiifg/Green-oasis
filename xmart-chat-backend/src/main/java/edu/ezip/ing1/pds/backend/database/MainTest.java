package edu.ezip.ing1.pds.backend.database;
public class MainTest {
    public static void main(String[] args) {
        // Insert
        Create.insertPlant("Basilic", "Ocimum basilicum");

        // Read
        Read.getAllPlants();

        // Delete l'id 1 par exemple
        Delete.deletePlantById(1);
    }
}
