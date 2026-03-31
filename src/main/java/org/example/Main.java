package org.example;

import java.io.IOException;
import static org.example.data.Secuencial.*;
import org.example.data.Extendable;

public class Main {

    public static void main(String[] args) throws IOException {

        resetFiles();
        initializeIndexFile();

        Extendable hash = new Extendable(2);

        // 🔹 Insertar usuarios
        addUser(1112358746L, "Pedro", "pedro@gmail.com");
        addUser(1108336727L, "Luis", "luis@gmail.com");
        addUser(1007108953L, "Daniel", "daniel@gmail.com");
        addUser(1007108953L, "Danilo", "danilo@gmail.com");

        hash.addUser(1112358746L, "Pedro", "pedro@gmail.com");
        hash.addUser(1108336727L, "Luis", "luis@gmail.com");
        hash.addUser(1007108953L, "Daniel", "daniel@gmail.com");
        hash.addUser(1007108953L, "Danilo", "danilo@gmail.com");
        System.out.println("\n----------- BÚSQUEDA -----------\n");

        long ccBuscar = 1112358746L;

        //  HASHING DINÁMICO
        long timeHash = hash.search(ccBuscar);

        //  SECUENCIAL
        long timeSeq = searchWithOutIndex(ccBuscar);

        // OUTPUT FINAL
        if (hash.lastUser != null) {
            System.out.println("Usuario encontrado:");
            System.out.println("Nombre: " + hash.lastUser.name);
            System.out.println("CC: " + hash.lastUser.cc);
            System.out.println("Correo: " + hash.lastUser.email);
            System.out.println("Tiempo búsqueda (Hashing): " + (timeHash / 1_000_000.0) + " ms");
            System.out.println("Tiempo búsqueda (Secuencial): " + (timeSeq / 1_000_000.0) + " ms");
        } else {
            System.out.println("Usuario no encontrado");
        }
    }
}