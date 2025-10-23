import javax.swing.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;

public class ScoreManager {
    private ArrayList<ScoreEntry> highScores = new ArrayList<>();
    Integer size;
    TimeComparator comparator = new TimeComparator();

    public ScoreManager(Integer size) {
        this.size = size;
    }

    public void addScore(ScoreEntry entry){
        this.highScores.add(entry);
        Collections.sort(this.highScores,comparator);
        if (highScores.size() >= size){
            this.highScores.removeLast();
        }
    }

    public ArrayList<ScoreEntry> getHighScores(){
        return highScores;
    }

    public DefaultListModel<ScoreEntry> getListedHighScores(){
        DefaultListModel<ScoreEntry> model = new DefaultListModel<>();
        for (ScoreEntry score : this.highScores) {
            model.addElement(score);
        }
        return model;
    }

    public void resetScores(){
        this.highScores.clear();
    }
}

class TimeComparator implements Comparator<ScoreEntry> {
    @Override
    public int compare(ScoreEntry score1, ScoreEntry score2) {
        String[] time1Parts = score1.time.split("\\s*:\\s*");
        String[] time2Parts = score2.time.split("\\s*:\\s*");

        for (int i = 0; i < time1Parts.length; i++) {
            System.out.println(time1Parts[i] + " Time checked.");
        }

        int minutes1 = Integer.parseInt(time1Parts[0].trim());
        int seconds1 = Integer.parseInt(time1Parts[1].trim());
        int frames1 = Integer.parseInt(time1Parts[2].trim());

        int minutes2 = Integer.parseInt(time2Parts[0].trim());
        int seconds2 = Integer.parseInt(time2Parts[1].trim());
        int frames2 = Integer.parseInt(time2Parts[2].trim());

        if (minutes1 != minutes2) {
            return Integer.compare(minutes1, minutes2);
        } else if (seconds1 != seconds2) {
            return Integer.compare(seconds1, seconds2);
        } else {
            return Integer.compare(frames1, frames2);
        }
    }
}

class ScoreEntry{
    String playerName;
    String time;

    public ScoreEntry(String name, String t) {
        playerName = name;
        time = t;
    }

    // Simplified way to get desired values
    @Override
    public String toString() {
        return playerName + " - " + time;
    }
}