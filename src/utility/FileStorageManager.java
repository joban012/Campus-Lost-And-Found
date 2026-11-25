package utility;

import java.io.FileWriter;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FileStorageManager {

    public void writeFile(String fileName, String data) {

        try {
            FileWriter fw = new FileWriter(fileName, true);
            fw.write(data + "\n");
            fw.close();

            System.out.println("Data saved successfully");

        } catch (IOException e) {
            System.out.println("File not found or error reading file.");
        }
    }

    public void readFile(String fileName) {

        try {
            FileReader fr = new FileReader(fileName);
            BufferedReader br = new BufferedReader(fr);

            String line;

            while ((line = br.readLine()) != null) {
                System.out.println(line);
            }

            br.close();

        } catch (IOException e) {
            System.out.println("Error reading file");
        }
    }

    public List<String> readAllLines(String fileName) {

        List<String> lines = new ArrayList<>();

        try {
            FileReader fr = new FileReader(fileName);
            BufferedReader br = new BufferedReader(fr);

            String line;

            while ((line = br.readLine()) != null) {
                lines.add(line);
            }

            br.close();

        } catch (IOException e) {
            System.out.println("Error reading file.");
        }

        return lines;
    }

    public void overwriteFile(String fileName, List<String> lines) {

        try {
            FileWriter fw = new FileWriter(fileName, false);

            for (String line : lines) {
                fw.write(line + "\n");
            }

            fw.close();

            System.out.println("File updated successfully!");

        } catch (IOException e) {
            System.out.println("Error updating file.");
        }
    }
}