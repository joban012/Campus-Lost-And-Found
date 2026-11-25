package utility;

import java.io.FileWriter;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.IOException;

public class FileHandlingPractice {

    public static void main(String[] args) {

        try {
            FileWriter fw = new FileWriter("data/lost_items.txt", true);

            fw.write("Calculator - Block B\n");
            fw.write("Wallet - Library\n");
            fw.write("Earphones - Cafeteria\n");

            fw.close();

            System.out.println("Data saved successfully");

            FileReader fr = new FileReader("data/lost_items.txt");
            BufferedReader br = new BufferedReader(fr);

            String line;

            while ((line = br.readLine()) != null) {
                System.out.println(line);
            }

            br.close();

        } catch (IOException e) {
            System.out.println("Error occurred");
        }
    }
}