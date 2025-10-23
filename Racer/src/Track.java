import javax.swing.*;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.PlainDocument;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

public class Track extends JPanel implements KeyListener, Runnable, MapFunctionPack {

    public static File tiles = new File("tiles");
    public static Integer width = 900;
    public static Integer height = 1000;
    HashMap<String,String> tileData = new HashMap<>();
    ArrayList<BufferedImage> tileSprites = new ArrayList<>();
    BufferedImage track;

    public static ArrayList<Integer[]> placedTilesData;
    public static ArrayList<Integer[]> gridData = new ArrayList<>();

    boolean isAccelerating = false;
    boolean isBreaking = false;
    Integer rotationDirection = 0;
    Integer[] startPos;

    long lastTime = System.nanoTime();
    FlagManager manager;
    boolean running = false;
    boolean timeCounting = true;
    boolean allAchieved = false;
    String playerName;

    Integer[] time = {0,0,0};//Frames | seconds | minutes | hours
    public static ScoreManager scoreManager = new ScoreManager(10);
    DefaultListModel<String> checkpointsStumps = new DefaultListModel<String>();

    Thread gameThread = new Thread(this);
    Kart kart;

    public Track(ArrayList<Integer[]> placedTilesData,FlagManager manager) {

        this.placedTilesData = placedTilesData;
        this.manager = manager;
        startPos = Map.startPos;

        gridData = setUpGridData();
        gridData = placedToGrid(placedTilesData,gridData);
        gridData = flagsToGrid(manager,gridData);

        for (Integer[] square : gridData){
            for (int i = 0; i < square.length; i++) {
                System.out.print(i+": "+square[i]+"||");
            }
            System.out.println("");
        }

        setFocusable(true);
        setPreferredSize(new Dimension(width,height));
        setBackground(Color.darkGray);

        Configs configs = new Configs();

        try {
            configs.prepareTiles(tiles,tileData,tileSprites,null);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        try {
            Thread.sleep(100000 / 60);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        clearStumps();

        Menu.create.addActionListener(e->gameStop());

        playerNicknameDialog dialog = new playerNicknameDialog(null);
        dialog.setVisible(true);
        playerName = dialog.getNickname();
        System.out.println("Player name is: " + playerName);

        kart = new Kart((double) startPos[0]+8, (double) startPos[1]+4,0.0,manager);
        addKeyListener(this);
        System.out.println(this.isFocusable() + " Is focuss able?");
        requestFocusInWindow();
        SwingUtilities.invokeLater(() -> requestFocusInWindow());
        startGame();
    }

    private ActionListener gameStop() {
        running = false;
        try {
            gameThread.join(); // Wait for the game thread to finish
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        lastTime = 0;
        kart = null;
        System.out.println("Removing KeyListener...");
        removeKeyListener(this);
        System.out.println("KeyListener count: " + getKeyListeners().length);
        return null;
    };

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        setUpGrid(g2,Map.horizontalPadding,Map.verticalPadding,(double) Map.width, (double) Map.height,tileData,false,null);
        drawPlacedTiles(g2,placedTilesData,tileSprites);

        kart.drawVehicle(g2);

        }

    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {
        System.out.println(e.getKeyCode());
        if (e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_W){
            isAccelerating = true;
            System.out.println("--------Holding Forward--------");
        }
        if (e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_A){
            rotationDirection = -1;
            System.out.println("--------Holding Left--------");
        }
        else if (e.getKeyCode() == KeyEvent.VK_RIGHT || e.getKeyCode() == KeyEvent.VK_D){
            rotationDirection = 1;
            System.out.println("--------Holding Right--------");
        }
        if (e.getKeyCode() == KeyEvent.VK_DOWN || e.getKeyCode() == KeyEvent.VK_S){
            isBreaking = true;
            System.out.println("--------Holding Back--------");
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {

        if (e.getKeyCode() == KeyEvent.VK_UP){
            isAccelerating = false;
            System.out.println("--------Relesed Forward--------");
        }
        if (e.getKeyCode() == KeyEvent.VK_DOWN){
            isBreaking = true;
            System.out.println("--------Relesed Back--------");
        }
        if (e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_RIGHT ){
            rotationDirection = 0;
        }

    }

    @Override
    public void run() {
        double dummy = 0;
        while (running) {
            long now = System.nanoTime();
            double deltaTime = (now - lastTime) / 1000000000.0;
            lastTime = now;

            kart.update(deltaTime,isAccelerating,isBreaking,rotationDirection);

            dummy = Math.sin(dummy + deltaTime); // Dummy calculation
            System.out.println(dummy);

            try {
                Thread.sleep(1000 / 60);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            if (kart.returnFinishing()){
                if (timeCounting){
                    scoreManager.addScore(new ScoreEntry(playerName,time[2]+":"+time[1]+":"+time[0]));
                    for (int i = 0; i < time.length; i++) {
                        time[i] = 0;
                    }
                    clearStumps();
                }
                timeCounting = false;
            } else {
                timeCounting = true;
            }

            if (kart.returnCheckpointing()){
                if (checkpointsStumps.getElementAt(kart.returnCheckpointId()) == null) {
                    checkpointsStumps.setElementAt( kart.returnCheckpointId() + " - " + time[2] + ":" + time[1] + ":" + time[0], kart.returnCheckpointId());
                }
                kart.disableCheckpointing();
            }

            if (timeCounting){
                TimeUpdate(time);
            }

            System.out.println("Is finishing: " + kart.returnFinishing());
            System.out.println(kart.isAllAchieved() + " All achieved");
            System.out.println("DeltaTime: " + deltaTime);
            Menu.time.setText(time[2]+":"+time[1]+":"+time[0]);

            Menu.highScores.setModel(scoreManager.getListedHighScores());
            Menu.timeStamps.setModel(checkpointsStumps);

            revalidate();
            repaint();
        }
    }
    public void startGame() {
        running = true;
        gameThread.start();
    }
    private void TimeUpdate(Integer[] timePack){
        time[0] ++;
        if (time[0] >= 60){
            time[0] = 0;
            time[1] ++;
            if (time[1] >= 60){
                time[1] = 0;
                time[2] ++;
            }
        }
    }
    private void clearStumps(){
        checkpointsStumps.clear();
        for (Flag flag : manager.flags){
            checkpointsStumps.addElement(null);
        }
    }
}

class playerNicknameDialog extends JDialog implements ActionListener{

    private JTextField char1Field;
    private JTextField char2Field;
    private JTextField char3Field;
    private JButton submitButton;
    private String nickname;

    public playerNicknameDialog(Frame owner) {
        super(owner, "Set player name", true);

        JPanel panel = new JPanel(new GridLayout(3,3,50,25));

        panel.add(new JLabel("Player Nick:"));
        panel.add(new JLabel(""));
        panel.add(new JLabel(""));

        char1Field = new JTextField(1);
        char1Field.setDocument(new LimitedDocument(1)); // Use LimitedDocument to restrict length
        char1Field.setBorder(BorderFactory.createEmptyBorder(0,0,0,25));
        panel.add(char1Field);

        char2Field = new JTextField(1);
        char2Field.setDocument(new LimitedDocument(1)); // Use LimitedDocument to restrict length
        panel.add(char2Field);

        char3Field = new JTextField(1);
        char3Field.setDocument(new LimitedDocument(1)); // Use LimitedDocument to restrict length
        char3Field.setBorder(BorderFactory.createEmptyBorder(0,25,0,0));
        panel.add(char3Field);

        KeyAdapter autoSteps = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                autoSteps(e);
            }
        };

        char1Field.addKeyListener(autoSteps);
        char2Field.addKeyListener(autoSteps);
        char3Field.addKeyListener(autoSteps);

        panel.add(new JLabel(""));
        submitButton = new JButton("OK");
        submitButton.addActionListener(this);
        panel.add(submitButton);
        panel.add(new JLabel(""));

        add(panel);
        pack();
        setLocationRelativeTo(null);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == submitButton){
            String char1 = char1Field.getText();
            if (char1 == null || char1.equals("") || char1.equals(" ")){
                char1 = "_";
            }
            String char2 = char2Field.getText();
            if (char2 == null || char2.equals("") || char2.equals(" ")){
                char2 = "_";
            }
            String char3 = char3Field.getText();
            if (char3 == null || char3.equals("") || char3.equals(" ")){
                char3 = "_";
            }
            nickname = char1 + char2 + char3;
            setVisible(false);
        }
    }

    private void autoSteps(KeyEvent e){
        if (e.getKeyCode() == KeyEvent.VK_ENTER){
            if (e.getSource() == char1Field){
                char2Field.requestFocusInWindow();
            } else if (e.getSource() == char2Field) {
                char3Field.requestFocusInWindow();
            } else if (e.getSource() == char3Field) {
                submitButton.doClick();
            }
        }
    }

    public String getNickname() {
        return nickname;
    }

    // Helper class to limit the number of characters in a JTextField
    static class LimitedDocument extends PlainDocument {
        private int limit;

        LimitedDocument(int limit) {
            super();
            this.limit = limit;
        }

        @Override
        public void insertString(int offset, String str, AttributeSet attr) throws BadLocationException {
            if (str == null) {
                return;
            }

            if ((getLength() + str.length()) <= limit) {
                super.insertString(offset, str, attr);
            }
        }
    }

}