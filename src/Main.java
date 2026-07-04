

import lesson44.Lesson44Server;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        try {
            Lesson44Server server = new Lesson44Server("localhost", 8080);
            server.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}