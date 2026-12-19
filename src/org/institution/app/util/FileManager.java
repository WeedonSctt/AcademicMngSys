package org.institution.app.util;

import java.util.Scanner;
import java.io.FileWriter;
import java.io.IOException;
import java.io.File;
import java.io.FileNotFoundException;

public class FileManager {
    

    public FileManager() {}

    public Enum.Error writeToFile(String path, String data) throws IOException {
        File file = new File("data/" + path);
        File filePath = new File("data/" + getFilePath(path));

        if (!file.exists()) {
            if (!filePath.exists()) filePath.mkdirs();
            file.createNewFile();
        }

        try (FileWriter writer = new FileWriter(file)) {
            writer.write(data);
            writer.close();
        } catch (IOException e) {
            return Enum.Error.COULD_NOT_WRITE_TO_FILE;
        }

        return null;
    }


    public String readFromFile(String path) throws FileNotFoundException {
        File file = new File("data/" + path);
        Scanner reader = new Scanner(file);

        if (!file.exists()) {
            reader.close();
            return null;
        }

        StringBuilder string = new StringBuilder();
        while (reader.hasNextLine()) {
            String line = reader.nextLine();
            string.append(line);
            if (reader.hasNextLine()) string.append('\n');
        }

        reader.close();
        return string.toString();

    }

    private static String getFilePath(String path) {
        String filePath = "";
        int dash = 0;

        for (int i = 0; i < path.length(); i++) {
            char c = path.charAt(i);

            if (c == '/') {
                dash = i;
                continue;
            }

            if (c == '.') {
                for (int a = 0; a < dash; a++) {
                    filePath += path.charAt(a);
                }

                break;
            }
        }

        return filePath;
    }

}
