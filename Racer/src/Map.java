import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

public class Map extends JPanel implements MapFunctionPack {

    public static File tiles = new File("tiles");
    public static Integer width = 900;
    public static Integer height = 1000;
    public static Integer horizontalPadding = 30;
    public static Integer verticalPadding = 15;
    public static Integer rotationState = 0;
    HashMap<String,String> tileData = new HashMap<>();
    ArrayList<BufferedImage> tileSprites = new ArrayList<>();
    ArrayList<String> spriteNames = new ArrayList<>();

    public static ArrayList<Integer[]> placedTilesData = new ArrayList<>();
    public static FlagManager placedCheckpointsData;
    public static BufferedImage FinishImage;
    public static BufferedImage CheckpointImage;
    public static Boolean sizeCheck = true;
    public static Integer[] startPos = {null,null};
    public static String whatIsPlaced;
    Configs configs = new Configs();

    Color lighterOpacity = new Color(255,255,255,51);
    Color darkerOpacity = new Color(0,0,0,51);

    Color flagPreview;
    Color startPosPreview;

    Color flagPosColor = Color.decode("#8aab93");

    public Map(ArrayList<Integer[]> alreadyPlaced, FlagManager alreadyDeclarated){

        this();
        placedTilesData = alreadyPlaced;
        placedCheckpointsData = alreadyDeclarated;
        revalidate();
        repaint();

    }
    public Map() {
        setBackground(Color.darkGray);

        try {
            FinishImage = ImageIO.read( new File("optionImages/FinishFlag.png"));
            CheckpointImage = ImageIO.read( new File("optionImages/CheckpointFlag.png"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        flagPreview = configs.getColorMix(new Color(255,255,0,40),darkerOpacity);
        startPosPreview = configs.getColorMix(new Color(255,0,0,40),lighterOpacity);

        Menu.placingElements.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                System.out.println(e.getItem().toString());
                whatIsPlaced = e.getItem().toString();
            }
        });

        Menu.rotateL.addActionListener(e->rotationState = configs.updateRotation(rotationState,'R'));
        Menu.rotateR.addActionListener(e->rotationState = configs.updateRotation(rotationState,'L'));

        Menu.checkpointCreate.addActionListener(e->this.repaint());
        Menu.trackCreate.addActionListener(e->this.repaint());

        Menu.load.addActionListener(e->SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                repaintItself();
            }
        }));

        placedCheckpointsData = new FlagManager();

        try {
            configs.prepareTiles(tiles,tileData,tileSprites,spriteNames);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        addMouseListener(new MouseAdapter() {//-------------Tile place code------------------
            @Override
            public void mouseReleased(MouseEvent e) {
                super.mouseReleased(e);
                if (!Menu.isCourseSetup) {
                    modifyPlacedTiles(e, verticalPadding, horizontalPadding, width, height, rotationState, placedTilesData, spriteNames);
                } else {
                    if (whatIsPlaced.equals("Flags")) {
                        System.out.println("Flag id: " + Menu.flagIdValue);
                        modifyPlacedChecks(e, verticalPadding, horizontalPadding, width, height, placedCheckpointsData, Menu.flagIdValue);
                    } else if (whatIsPlaced.equals("Start position")) {
                        StartPosition(e,verticalPadding,horizontalPadding,width,height,startPos);
                    }
                    System.out.println(placedCheckpointsData.flags.size());
                }
                revalidate();
                repaint();
            }
        });
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        if (sizeCheck) {
            width = getMapSize().width;
            height = getMapSize().height;
        }

        setUpGrid(g2,horizontalPadding,verticalPadding, (double) this.getWidth() ,(double) this.getHeight(),tileData, true,null);
        drawPlacedTiles(g2,placedTilesData,tileSprites);
        if (Menu.isCourseSetup){
            g2.setPaint(lighterOpacity);
            g2.fillRect(0,0,width,height);
            setUpGrid(g2,horizontalPadding,verticalPadding, (double) this.getWidth() ,(double) this.getHeight(),tileData, true,lighterOpacity);
            drawChecks(g2,placedCheckpointsData,true,null);
        } else {
            drawChecks(g2,placedCheckpointsData,false,flagPreview);
        }
        if (startPos[0] != null && startPos[1] != null){
            g2.setPaint(startPosPreview);
            g2.fillRect(startPos[0],startPos[1],32,32);
        }
    }

    public Dimension getMapSize(){
        return this.getSize();
    }
    private void repaintItself(){
        this.requestFocusInWindow();
        this.repaint();
    }
}