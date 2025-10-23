import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class Menu extends JToolBar implements MapFunctionPack, SavingFunctionsPack {

    private static SpinnerNumberModel numberModel = new SpinnerNumberModel(0,0,100,1);
    public static File tiles = new File("tiles");
    //Tile list for every grip Value
    public static JComboBox grassTiles = new JComboBox<>();
    public static JComboBox dirtTiles = new JComboBox<>();
    public static JComboBox roadTiles = new JComboBox<>();
    public static JSpinner flagId = new JSpinner(numberModel);
    public static Integer flagIdValue = 0;

    public static Integer lastSelectedList = 0;

    public static JButton rotateL = new JButton();
    public static JButton rotateR = new JButton();
    JButton exit = new JButton("Wyjście");

    public static JButton play = new JButton("Play");
    public static JLabel time = new JLabel();

    public static JButton create = new JButton("Create");
    public static JButton save = new JButton("Save");
    public static JButton load = new JButton("Load");

    public static JButton trackCreate = new JButton("Map");
    public static JButton checkpointCreate = new JButton("Checks");

    File optionImages = new File("optionImages");
    HashMap<String,String> optionData = new HashMap<>();

    public static Color bc = Color.decode("#599e6b");
    public static Color oc = Color.decode("#1b3021");
    public static JPanel content = new JPanel();

    Configs configs = new Configs();
    Map map = new Map();
    public static Integer rotationState = 0;
    public static Boolean isCourseSetup = false;

    ArrayList<Integer[]> gridToSave = new ArrayList<>();

    public static JList<ScoreEntry> highScores = new JList<>(new DefaultListModel<>());
    public static JList<String> timeStamps = new JList<>(new DefaultListModel<>());
    public static JComboBox<String> placingElements = new JComboBox<>();

    Integer CREATE_STATE = 0;
    Integer PLAY_STATE = 1;
    Integer COURSE_SETUP_STATE = 2;

    public static String grassGrip = "64";
    public static String dirtGrip = "A0";
    public static String roadGrip = "C0";

    public Menu() throws IOException {

        prepareImages();

        content.setMaximumSize(new Dimension(96,content.getMaximumSize().height));
        content.setMinimumSize(new Dimension(96,content.getMaximumSize().height));
        content.setPreferredSize(new Dimension(96,content.getMaximumSize().height));

        setBackground(oc);

        setFloatable(false);
        setMaximumSize(new Dimension(
                Toolkit.getDefaultToolkit().getScreenSize().width - map.width - 20,
                Toolkit.getDefaultToolkit().getScreenSize().height));


        content.setLayout(new BoxLayout(content,BoxLayout.Y_AXIS));
        content.setBackground(bc);

        save.setSize(new Dimension(exit.getMaximumSize().width, exit.getMaximumSize().height));
        save.setAlignmentX(Component.CENTER_ALIGNMENT);

        load.setSize(new Dimension(exit.getMaximumSize().width, exit.getMaximumSize().height));
        load.setAlignmentX(Component.CENTER_ALIGNMENT);
        load.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadTrackWithDialog(highScores);
            }
        });

        placingElements.addItem("Flags");
        placingElements.addItem("Start position");
        placingElements.setMaximumSize(new Dimension(content.getMaximumSize().width,20));
        placingElements.setSelectedIndex(0);
        placingElements.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                Map.whatIsPlaced = e.getItem().toString();
            }
        });

        exit.setSize(new Dimension(exit.getMaximumSize().width, exit.getMaximumSize().height));
        exit.addActionListener(e -> System.exit(0));
        exit.setAlignmentX(Component.CENTER_ALIGNMENT);

        trackCreateMenuSetup();

    }

    public Menu(FlagManager flagManager) {
        gridToSave = setUpGridData();
        gridToSave = placedToGrid(Map.placedTilesData,gridToSave);
        System.out.println("Map placed Checkpoints size: " + flagManager.flags.size());
        gridToSave = flagsToGrid(flagManager,gridToSave);
        for (Integer[] cell : gridToSave){
            if (cell[5] != -1) {
                System.out.println(cell[5]);
            }
        }
        saveTrackWithDialog(gridToSave,highScores,Map.startPos);
    }

    private void prepareImages() throws IOException {


        File[] directoryListing = optionImages.listFiles();
        if (directoryListing != null) {
            for (File tile : directoryListing) {

                String name = tile.getName();
                name = name.replace(".png","");

                BufferedImage image = ImageIO.read(new FileInputStream(tile.getAbsolutePath()));


                optionData.put(name,tile.getPath());

            }
//            for (String element : optionData.keySet()) {
//
//                System.out.println(element);
//
//            }
        } else {
        }
    }
    private DefaultComboBoxModel<Icon> loadImages(String gripType){

        DefaultComboBoxModel<Icon> tilesList = new DefaultComboBoxModel<>();
        File[] tilesDirectory = tiles.listFiles();
        boolean started = false;
        for (File tile : tilesDirectory){
            if (tile.getName().startsWith(gripType)){
                started = true;
                tilesList.addElement(new ImageIcon(String.valueOf(tile.getAbsolutePath())));
            }else {
                if (started){
                    break;
                }
            }
        }
        return tilesList;
    }
    private void rotationRefresh(char direction){

        rotationState = configs.updateRotation(rotationState,direction);
        repaint();

    }

    private void changeTo(Integer state){
        isCourseSetup = false;
        for (ActionListener listener : rotateR.getActionListeners()){
            rotateR.removeActionListener(listener);
        }
        for (ActionListener listener : rotateL.getActionListeners()){
            rotateL.removeActionListener(listener);
        }
        content.removeAll();
        revalidate();
        repaint();
        content.add(Box.createHorizontalGlue());

        if (state == 0){
            trackCreateMenuSetup();
        }
        if (state == 1){
            playMenuSetup();
        }
        if (state == 2){
            isCourseSetup = true;
            checkpointMenu();
        }
        
        revalidate();
        repaint();
    }
    //------Menu for creating-------
    private void trackCreateMenuSetup(){

        JLabel tile = new JLabel("Tile Selection");
        tile.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(tile);
        CustomComboBoxRender comboBoxRender = new CustomComboBoxRender();

        grassTiles.setBackground(bc);
        grassTiles.setModel(loadImages(grassGrip));
        grassTiles.setRenderer(comboBoxRender);
        grassTiles.setMaximumSize(new Dimension(content.getMaximumSize().width, grassTiles.getMinimumSize().height));
        grassTiles.addActionListener(e->lastSelectedList = 1);

        dirtTiles.setBackground(bc);
        dirtTiles.setModel(loadImages(dirtGrip));
        dirtTiles.setRenderer(comboBoxRender);
        dirtTiles.setMaximumSize(new Dimension(content.getMaximumSize().width, grassTiles.getMinimumSize().height));
        dirtTiles.addActionListener(e->lastSelectedList = 2);

        roadTiles.setBackground(bc);
        roadTiles.setModel(loadImages(roadGrip));
        roadTiles.setRenderer(comboBoxRender);
        roadTiles.setMaximumSize(new Dimension(content.getMaximumSize().width, grassTiles.getMinimumSize().height));
        roadTiles.addActionListener(e->lastSelectedList = 3);

        content.add(grassTiles);
        content.add(Box.createRigidArea(Configs.spaceBetween));
        content.add(dirtTiles);
        content.add(Box.createRigidArea(Configs.spaceBetween));
        content.add(roadTiles);

        content.add(Box.createRigidArea(new Dimension(content.getMaximumSize().width,5)));
        content.add(new JSeparator());
        try {
            content.add(new MenuRotationShow());
            content.add(new JSeparator());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        JPanel buttonRotationPack = new JPanel();
        buttonRotationPack.setBackground(bc);
        buttonRotationPack.setMaximumSize(new Dimension(buttonRotationPack.getMaximumSize().width,32));

        rotateL.setPreferredSize(new Dimension(32,32));
        rotateL.setIcon(new ImageIcon(optionData.get("ArrowLeft")));
        rotateL.addActionListener(e->rotationRefresh('R'));
        rotateL.setMnemonic(KeyEvent.VK_LEFT);
        buttonRotationPack.add(rotateL);

        rotateR.setPreferredSize(new Dimension(32,32));
        rotateR.setIcon(new ImageIcon(optionData.get("ArrowRight")));
        rotateR.addActionListener(e->rotationRefresh('L'));
        rotateR.setMnemonic(KeyEvent.VK_RIGHT);
        buttonRotationPack.add(rotateR);

        content.add(buttonRotationPack);

        JLabel rotationShow = new JLabel();
        rotationShow.setMaximumSize(new Dimension(rotationShow.getMaximumSize().width,32));

        content.add(rotationShow);

        content.add(Box.createVerticalGlue());

        checkpointCreate.setAlignmentX(Component.CENTER_ALIGNMENT);
        checkpointCreate.addActionListener(e -> changeTo(COURSE_SETUP_STATE));

        play.setSize(new Dimension(play.getMaximumSize().width, play.getMaximumSize().height));
        play.setAlignmentX(Component.CENTER_ALIGNMENT);
        play.addActionListener(e->changeTo(PLAY_STATE));

        content.add(checkpointCreate);
        content.add(Box.createRigidArea(Configs.spaceBetween));
        content.add(play);
        content.add(Box.createRigidArea(Configs.spaceBetween));
        content.add(save);
        content.add(Box.createRigidArea(Configs.spaceBetween));
        content.add(load);
        content.add(Box.createRigidArea(Configs.spaceBetween));
        content.add(exit);
        add(content);

    }
    //-------Menu for playing-------
    private void playMenuSetup(){

        content.add(Box.createRigidArea(Configs.spaceBetween));
        content.add(Box.createRigidArea(Configs.spaceBetween));

        time.setAlignmentX(Component.CENTER_ALIGNMENT);
        time.setVerticalTextPosition(CENTER);
        configs.fontResize(time,17);
        time.setForeground(Color.DARK_GRAY);
        content.add(time);

        content.add(Box.createRigidArea(Configs.spaceBetween));
        content.add(Box.createRigidArea(Configs.spaceBetween));

        timeStamps.setBackground(bc);
        configs.fontResize(timeStamps,15);
        content.add(timeStamps);

        highScores.setBackground(bc);
        content.add(highScores);

        content.add(Box.createVerticalGlue());

        create.setMaximumSize(new Dimension(content.getMaximumSize().width,32));
        create.setAlignmentX(Component.CENTER_ALIGNMENT);
        create.addActionListener(e->changeTo(CREATE_STATE));

        content.add(create);
        add(content);
    }
    private void checkpointMenu(){

        content.add(Box.createRigidArea(Configs.spaceBetween));
        content.add(Box.createRigidArea(Configs.spaceBetween));

        content.add(placingElements);

        content.add(Box.createRigidArea(Configs.spaceBetween));

        flagId.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                flagIdValue = (int) flagId.getValue();
            }
        });
        flagId.setMaximumSize(new Dimension(content.getMaximumSize().width,20));
        content.add(flagId);

        content.add(Box.createVerticalGlue());

        trackCreate.setAlignmentX(Component.CENTER_ALIGNMENT);
        trackCreate.addActionListener(e -> changeTo(CREATE_STATE));

        play.setSize(new Dimension(play.getMaximumSize().width, play.getMaximumSize().height));
        play.setAlignmentX(Component.CENTER_ALIGNMENT);
        play.addActionListener(e->changeTo(PLAY_STATE));

        content.add(trackCreate);
        content.add(Box.createRigidArea(Configs.spaceBetween));
        content.add(play);
        content.add(Box.createRigidArea(Configs.spaceBetween));
        content.add(exit);

    }
    public Dimension getMenuSize(){
        return this.getSize();
    }
    public void refusePlay(){
        changeTo(CREATE_STATE);
    }
}