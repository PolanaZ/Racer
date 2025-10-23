import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public interface SavingFunctionsPack {
    default void saveTrackWithDialog(ArrayList<Integer[]> gridData, JList<ScoreEntry> highScoreList, Integer[] startPosition) {
        JFileChooser fileChooser = new JFileChooser();
        File currentDirectory = new File("."); // "." usually means the current working directory
        File tracksFolder = new File(currentDirectory, "tracks");
        fileChooser.setCurrentDirectory(tracksFolder);
        fileChooser.setDialogTitle("Save Your Awesome Track");
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Text Files (*.txt)", "txt");
        fileChooser.setFileFilter(filter);

        int userSelection = fileChooser.showSaveDialog(null); // 'null' can be your main game window if you have one

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            String filename = fileToSave.getAbsolutePath();
            // Make sure the name ends with .txt (you can add it if they didn't)
            if (!filename.toLowerCase().endsWith(".txt")) {
                filename += ".txt";
            }
            saveTrackToFile(gridData, filename, highScoreList, startPosition);
        } else {
            System.out.println("Save operation cancelled by user.");
            // The track is not saved if the user cancels
        }
    }
     default void saveTrackToFile(ArrayList<Integer[]> gridData, String filename, JList<ScoreEntry> highScores, Integer[] startPosition) {
        try (FileWriter writer = new FileWriter(filename)) {
            // Save the track grid data
            for (Integer[] elementData : gridData) {
                StringBuilder line = new StringBuilder();
                for (int i = 0; i < elementData.length; i++) {
                    line.append(elementData[i]);
                    if (i < elementData.length - 1) {
                        line.append(",");
                    }
                }
                writer.write(line.toString());
                writer.write(System.lineSeparator());
            }

            // Add a separator to know where the track data ends and other info begins
            writer.write("---RECORDS_START---");
            writer.write(System.lineSeparator());

            ListModel<ScoreEntry> model = highScores.getModel();
            for (int i = 0; i < model.getSize(); i++) {
                ScoreEntry score = model.getElementAt(i);
                writer.write(score.playerName + "," + score.time);
                writer.write(System.lineSeparator());
            }
            // Add a separator for the start position
            writer.write("---START_POSITION---");
            writer.write(System.lineSeparator());

            // Save the start position (assuming it's an array of two integers: x and y)
            writer.write(startPosition[0] + "," + startPosition[1]);
            writer.write(System.lineSeparator());

            System.out.println("Track data, records, and start position saved to " + filename);

        } catch (IOException e) {
            System.err.println("Error saving to " + filename + ": " + e.getMessage());
        }
    }

    default void loadTrackWithDialog(JList<ScoreEntry> highScores) {
        JFileChooser fileChooser = new JFileChooser();
        File currentDirectory = new File("."); // current working directory
        File tracksFolder = new File(currentDirectory, "tracks");
        fileChooser.setCurrentDirectory(tracksFolder);
        fileChooser.setDialogTitle("Load Your Awesome Track");
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Text Files (*.txt)", "txt");
        fileChooser.setFileFilter(filter);

        int userSelection = fileChooser.showOpenDialog(null); // Use showOpenDialog for loading

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            String filePath = selectedFile.getAbsolutePath();
            loadSavedTrack(filePath, highScores);
            System.out.println("Track loaded from: " + filePath);
        } else {
            System.out.println("Load operation cancelled by user.");
        }
    }

    default void loadSavedTrack(String filePath, JList<ScoreEntry> highScores){
        try {
            Map.placedTilesData.clear();
            Map.placedCheckpointsData.flags.clear();
            highScores.removeAll();
            File trackData = new File(filePath);
            Scanner scanner = new Scanner(trackData);
            Integer currentLine = 0;
            Integer stageOfChecking = 0;
            while (scanner.hasNextLine()){
                String line = scanner.nextLine();

                if (line.equals("---RECORDS_START---")||line.equals("---START_POSITION---")){
                    stageOfChecking = updateCheckingStage(stageOfChecking);
                    continue;
                }

                switch (stageOfChecking){
                    case 0:
                        Integer[] data = getCellData(line,currentLine);
                        //{0,0,100,-1}
                        if (data[3] != 0) {
                            Map.placedTilesData.add(new Integer[]{data[0], data[1], data[2], data[3], data[4]});
                        }
                        if (data[5]>=0) {
                            Map.placedCheckpointsData.addFlag(new Flag(data[5], new Integer[]{data[0], data[1]}, Map.placedCheckpointsData));
                        }
                        break;
                    case 1:
                        getRecordsData(line,highScores);
                        break;
                    case 2:
                        getStartPos(line);
                        break;
                }

                currentLine ++;
            }
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    default Integer[] getCellData(String cell, Integer lineNumber){
        String[] elements = cell.split(",");
        Integer[] values = {0,0,0,0,0,-1};
        for (int i = 0; i < elements.length; i++) {
            values[i] = Integer.valueOf(elements[i]);
        }
        return values;
    }

    default void getRecordsData(String line, JList<ScoreEntry> highScoreList){
        String[] parts = line.split(",");
        if (parts.length == 2) {
            String playerName = parts[0].trim();
            String time = parts[1].trim();
            Track.scoreManager.addScore(new ScoreEntry(playerName,time));
        }
    }

    default void getStartPos(String line){
        String[] coords = line.split(",");
        System.out.println(coords);
        if (coords.length == 2) {
            int startX = Integer.parseInt(coords[0].trim());
            int startY = Integer.parseInt(coords[1].trim());
            System.out.println("Is setting start position, " + startX + " " + startY);
            Map.startPos = new Integer[]{startX, startY};
        }
    }

    default Integer updateCheckingStage(Integer stage){
       return stage + 1;
    }

    //------------------Private Functions-------------------------
}
