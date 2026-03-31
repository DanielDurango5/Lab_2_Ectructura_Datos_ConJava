package org.example.data;

import java.util.ArrayList;
import java.util.List;

public class Extendable {

    public static class User {
        public long cc;
        public String name;
        public String email;

        User(long cc, String name, String email) {
            this.cc = cc;
            this.name = name;
            this.email = email;
        }
    }

    static class Bucket {
        int localDepth;
        List<User> users;

        Bucket(int depth) {
            this.localDepth = depth;
            this.users = new ArrayList<>();
        }
    }

    private int globalDepth;
    private final int bucketSize;

    private List<Bucket> directory;


    public User lastUser = null;

    public Extendable(int bucketSize) {
        this.globalDepth = 1;
        this.bucketSize = bucketSize;

        directory = new ArrayList<>();

        Bucket b1 = new Bucket(1);
        Bucket b2 = new Bucket(1);

        directory.add(b1);
        directory.add(b2);
    }

    private int hash(long cc) {
        return (int) (cc & ((1 << globalDepth) - 1));
    }

    // 🔹 INSERTAR
    public void addUser(long cc, String name, String email) {

        int index = hash(cc);
        Bucket bucket = directory.get(index);

        // Validar duplicados
        for (User u : bucket.users) {
            if (u.cc == cc) {
                System.out.println("Cédula duplicada: " + cc);
                return;
            }
        }

        if (bucket.users.size() < bucketSize) {
            bucket.users.add(new User(cc, name, email));
        } else {
            split(bucket);
            addUser(cc, name, email);
        }
    }


    private void split(Bucket bucket) {

        int localDepth = bucket.localDepth;

        if (localDepth == globalDepth) {
            globalDepth++;

            List<Bucket> newDirectory = new ArrayList<>();

            for (Bucket b : directory) {
                newDirectory.add(b);
                newDirectory.add(b);
            }

            directory = newDirectory;
        }

        Bucket newBucket = new Bucket(localDepth + 1);
        bucket.localDepth++;

        List<User> temp = new ArrayList<>(bucket.users);
        bucket.users.clear();

        for (User u : temp) {
            int newIndex = hash(u.cc);

            if ((newIndex & (1 << (bucket.localDepth - 1))) == 0) {
                bucket.users.add(u);
            } else {
                newBucket.users.add(u);
            }
        }

        for (int i = 0; i < directory.size(); i++) {
            if (directory.get(i) == bucket) {
                if ((i & (1 << (bucket.localDepth - 1))) != 0) {
                    directory.set(i, newBucket);
                }
            }
        }
    }

    public long search(long cc) {
        long start = System.nanoTime();

        int index = hash(cc);
        Bucket bucket = directory.get(index);

        for (User u : bucket.users) {
            if (u.cc == cc) {
                lastUser = u;
                return System.nanoTime() - start;
            }
        }

        return System.nanoTime() - start;
    }
}