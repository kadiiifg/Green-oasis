package edu.ezip.ing1.pds.backend.database;

import java.util.List;

public class MainTest {
    public static void main(String[] args) {
        // Initialiser le pool avant toute opération
        DataSource.initialize();

        // CREATE : Ajouter une plante
        System.out.println("\n=== CREATE ===");
        Create.insertPlant("Ficus", "Ficus elastica");
        Create.insertPlant("Rosier", "Rosa canina");

        // READ : Lire toutes les plantes
        System.out.println("\n=== READ ALL PLANTS ===");
        List<String> plants = Read.getAllPlants();
        for (String p : plants) {
            System.out.println(p);
        }

        // READ : Lire par ID
        System.out.println("\n=== READ PLANT BY ID ===");
        System.out.println(Read.getPlantById(1));

        // DELETE : Supprimer la plante d'ID 1
        System.out.println("\n=== DELETE ===");
        Delete.deletePlantById(1);

        // Fermer proprement le pool
        DataSource.shutdown();
    }
}
