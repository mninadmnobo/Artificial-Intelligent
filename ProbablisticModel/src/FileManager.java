import java.io.*;
import java.util.ArrayList;
class FileManager {
    private final String inputFile;
    private final String outputFile;
    public FileManager(String inputFile, String outputFile) {
        this.inputFile = inputFile;
        this.outputFile = outputFile;
    }
    public ArrayList<String> readInput() {
        ArrayList<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(inputFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return lines;
    }
    public void writeOutput(String output) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(outputFile))) {
            bw.write(output);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
