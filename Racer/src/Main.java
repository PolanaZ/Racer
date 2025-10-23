import javax.swing.*;
import javax.swing.text.html.Option;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;

public class Main extends JFrame {

    Integer panelCount = 0;

    JPanel keeper = new JPanel();
    public static ArrayList<Integer[]> placedTilesDataSaved = new ArrayList<>();
    public static FlagManager manager = new FlagManager();

    Configs configs = new Configs();
    Menu menu;

    public Main() throws IOException {

        setSize(new Dimension(
                Toolkit.getDefaultToolkit().getScreenSize().width,
                Toolkit.getDefaultToolkit().getScreenSize().height));
        setResizable(false);
        setUndecorated(true);
        setTitle("Car maker");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());


        keeper.setMinimumSize(getMaximumSize());
        keeper.setPreferredSize(getMaximumSize());
        keeper.setMaximumSize(getMaximumSize());

        keeper.setLayout(new BorderLayout());

        Menu.rotateL.addActionListener(e->Map.rotationState= configs.updateRotation(Map.rotationState,'R'));
        Menu.rotateR.addActionListener(e->Map.rotationState= configs.updateRotation(Map.rotationState,'L'));

        menu = new Menu();
        addMap();
        add(keeper,BorderLayout.CENTER);
        add(menu, BorderLayout.EAST);

        Menu.play.addActionListener(e->changeMap("P"));
        Menu.create.addActionListener(e->changeMap("E"));
        Menu.save.addActionListener(e->saveMap());

        setVisible(true);
    }

    private void saveMap() {
        manager = Map.placedCheckpointsData;
        new Menu(manager);
    }

    public static void main(String[] args) throws IOException {

        new Main();

    }

    private void addMap(){
        Map map;
        if (placedTilesDataSaved == null || manager == null){
            map = new Map();
        }
        else {
            map = new Map(placedTilesDataSaved,manager);
        }
        keeper.add(map);
        panelCount++;
        revalidate();
        repaint();
    }
    private void addTrack(){
        placedTilesDataSaved = Map.placedTilesData;
        manager = Map.placedCheckpointsData;
        Track track = new Track(placedTilesDataSaved,manager);
        keeper.add(track);
        panelCount++;
        revalidate();
        repaint();
    }
    private void removeElement(){

        if (panelCount>0){
            keeper.remove(keeper.getComponent(getComponentCount()-1));
        }
        panelCount--;
        revalidate();
        repaint();

    }

    private void changeMap(String type) {

        if (type.equals("P")){
            removeElement();
            manager = Map.placedCheckpointsData;
            boolean hasFinish = false;
            for (Flag flag : manager.flags){
                if (flag.isFinish()){
                    hasFinish=true;
                }
            }
            System.out.println(Map.startPos[0] + " Position Start " + Map.startPos[1]);
            if (manager.groupsStatus.isEmpty() || !hasFinish || (Map.startPos[0] == null && Map.startPos[1] == null)){
                boolean flagStatus = (manager.groupsStatus.isEmpty() && !hasFinish);
                boolean StartPosStatus = (Map.startPos[0] == null && Map.startPos[1] == null);
                JOptionPane.showMessageDialog(keeper,"Not all requirements are checked: " + "Flags status: " + flagStatus + "Start Position Status: " + StartPosStatus, "Error Occurred", JOptionPane.ERROR_MESSAGE);
                addMap();
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        menu.refusePlay();
                    }
                });
            }
            else {
                addTrack();
            }
        } else if (type.equals("E")) {
            removeElement();
            addMap();
        }
        revalidate();
        repaint();

    }

}