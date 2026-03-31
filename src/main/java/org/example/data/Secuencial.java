package org.example.data;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;

public class Secuencial {
    private static final String USERS_FILE = "user.dat";
    private static final String INDEX_FILE = "index.dat";

    private static final int NUM_BUCKETS = 100;
    private static final long NULL_PTR = -1;

    // Para guardar último usuario encontrado
    public static String lastName = "";
    public static String lastEmail = "";
    public static long lastCC = -1;

    private static int hash(long cc) {
        return (int) (Math.abs(cc) % NUM_BUCKETS);
    }

    public static void resetFiles() throws IOException {
        Files.deleteIfExists(Path.of(USERS_FILE));
        Files.deleteIfExists(Path.of(INDEX_FILE));
    }

    public static void initializeIndexFile() throws IOException{
        try (RandomAccessFile index = new RandomAccessFile(INDEX_FILE, "rw")){
            for (int i = 0; i < NUM_BUCKETS; i++) {
                index.writeLong(NULL_PTR);
            }
        }
    }

    public static void addUser(long cc, String name, String email) throws IOException {

        // Validación de duplicados
        if (existsUser(cc)) {
            System.out.println(" Cédula duplicada: " + cc);
            return;
        }

        long recordOffset;

        try (RandomAccessFile users = new RandomAccessFile(USERS_FILE, "rw")) {
            recordOffset = users.length();
            users.seek(recordOffset);

            users.writeLong(cc);
            users.writeUTF(name);
            users.writeUTF(email);
        }

        int bucket = hash(cc);

        try (RandomAccessFile index = new RandomAccessFile(INDEX_FILE, "rw")) {
            long bucketsPos = (long) bucket * 8;

            index.seek(bucketsPos);
            long oldHead = index.readLong();

            long newNodeOffSet = index.length();
            index.seek(newNodeOffSet);

            index.writeLong(cc);
            index.writeLong(recordOffset);
            index.writeLong(oldHead);

            index.seek(bucketsPos);
            index.writeLong(newNodeOffSet);
        }
    }

    public static boolean existsUser(long ccToFind) throws IOException {

        if (!Files.exists(Path.of(USERS_FILE))) {
            return false;
        }

        try (RandomAccessFile users = new RandomAccessFile(USERS_FILE, "r")) {

            while (users.getFilePointer() < users.length()) {
                long cc = users.readLong();
                users.readUTF(); // nombre
                users.readUTF(); // email

                if (cc == ccToFind) {
                    return true;
                }
            }
        }
        return false;
    }


    public static long searchWithOutIndex(long ccToFind) throws IOException {
        long start = System.nanoTime();

        try (RandomAccessFile users = new RandomAccessFile(USERS_FILE, "r")) {
            while (users.getFilePointer() < users.length()) {

                long cc = users.readLong();
                String name = users.readUTF();
                String email = users.readUTF();

                if (cc == ccToFind) {
                    long end = System.nanoTime();

                    lastCC = cc;
                    lastName = name;
                    lastEmail = email;

                    return (end - start);
                }
            }
        }

        return System.nanoTime() - start;
    }
}