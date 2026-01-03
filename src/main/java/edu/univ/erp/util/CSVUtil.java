package edu.univ.erp.util;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class CSVUtil {
    public static void writeSimpleCSV(String path, List<String[]> rows, String[] header) throws IOException {
        try (FileWriter fw = new FileWriter(path);
                CSVPrinter p = new CSVPrinter(fw, CSVFormat.DEFAULT.withHeader(header))) {
            for (String[] r : rows)
                p.printRecord((Object[]) r);
        }
    }

    public static List<String[]> readCSV(String path) throws IOException {
        java.util.List<String[]> lines = new java.util.ArrayList<>();
        try (java.io.FileReader fr = new java.io.FileReader(path);
                java.io.BufferedReader br = new java.io.BufferedReader(fr)) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty())
                    continue;
                lines.add(line.split(","));
            }
        }
        return lines;
    }
}
