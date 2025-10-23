import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;

public interface MapFunctionPack {


    default void setUpGrid(Graphics2D g2, Integer horizontalPadding, Integer verticalPadding, Double containerWidth, Double containerHeight, HashMap<String,String> tileData, Boolean withGridNet, Color gridColor){
        //Grid setup system
        boolean withColor = false;
        int sizeX = (int) Math.min(40*32,containerWidth);
        int sizeY = (int) Math.min(30*32,containerHeight);
        if (gridColor != null){
            withColor = true;
        }
        for (int i = horizontalPadding; i + 32 < sizeY - horizontalPadding; i+=32) {
            for (int j = verticalPadding; j + 32 < sizeX - verticalPadding; j+=32) {

                if (!withColor){
                    g2.drawImage(new ImageIcon(tileData.get("64.000")).getImage(),j,i,null);
                }else {
                    g2.setPaint(gridColor);
                    g2.drawRect(j,i,32,32);
                }
                g2.setPaint(Color.black);
                if (withGridNet){
                    g2.drawRect(j, i, 32,32);
                }
            }
        }
    }
    default ArrayList<Integer[]> setUpGridData(){
        Map map = new Map();
        System.out.println(map.width + "||" + map.height);
        ArrayList<Integer[]> gridData = new ArrayList<>();
        for (int i = Map.horizontalPadding; i + 32 < map.height - Map.horizontalPadding; i+=32) {
            for (int j = Map.verticalPadding; j + 32 < map.width - Map.verticalPadding; j += 32) {
                gridData.add(new Integer[]{j,i,0,0,100,-1});//Element data:{x position, y position, rotation, image index, tile grip, Flag group}
            }
        }
        return gridData;
    }

     default void modifyPlacedTiles(MouseEvent e, Integer verticalPadding, Integer horizontalPadding, Integer width, Integer height, Integer rotationState , ArrayList<Integer[]> placedTilesData, ArrayList<String> spriteNames) {
        boolean isOccupied = false;

        int x = (e.getX() - 16) - ((e.getX() - 16) % 32) + verticalPadding;
        int y = e.getY() - (e.getY() % 32) + horizontalPadding - 32;

        if (x > verticalPadding / 2 && x < width + 32 - Menu.content.getWidth() && y > horizontalPadding / 2 && y < height - horizontalPadding - 32) {
            if (SwingUtilities.isLeftMouseButton(e)) {//Left click place choosen object
                for (Integer[] cordinates : placedTilesData) {
                    if (cordinates[0] == x && cordinates[1] == y) {

                        isOccupied = true;
                        break;
                    }
                }

                if (!isOccupied) {
                    Integer selectedGrassTile = Menu.grassTiles.getSelectedIndex();
                    Integer selectedDirtTile = Menu.dirtTiles.getSelectedIndex();
                    Integer selectedRoadTile = Menu.roadTiles.getSelectedIndex();
                    int selection = 0;
                    if (Menu.lastSelectedList == 1) {
                        selection = selectedGrassTile;
                        placedTilesData.add(new Integer[]{x, y, rotationState, selection, Integer.parseInt(spriteNames.get(selection).substring(0, spriteNames.get(selection).indexOf(".")), 16)});
                    } else if (Menu.lastSelectedList == 2) {
                        selection = selectedDirtTile + Menu.grassTiles.getItemCount();
                        placedTilesData.add(new Integer[]{x, y, rotationState, selection, Integer.parseInt(spriteNames.get(selection).substring(0, spriteNames.get(selection).indexOf(".")), 16)});
                    } else if (Menu.lastSelectedList == 3) {
                        selection = selectedRoadTile + Menu.grassTiles.getItemCount() + Menu.dirtTiles.getItemCount();
                        placedTilesData.add(new Integer[]{x, y, rotationState, selection, Integer.parseInt(spriteNames.get(selection).substring(0, spriteNames.get(selection).indexOf(".")), 16)});
                    }
                }
            }
            if (SwingUtilities.isRightMouseButton(e)) {//Right click remove object
                for (Integer[] cordinates : placedTilesData) {
                    if (cordinates[0] == x && cordinates[1] == y) {

                        removeByCordinates(placedTilesData, cordinates);
                        break;
                    }
                }
            }
        }

    }

    default void modifyPlacedChecks(MouseEvent e, Integer verticalPadding, Integer horizontalPadding, Integer width, Integer height , FlagManager flagManager, Integer id) {
        boolean isOccupied = false;

        int x = (e.getX() - 16) - ((e.getX() - 16) % 32) + verticalPadding;
        int y = e.getY() - (e.getY() % 32) + horizontalPadding - 32;

        if (x > verticalPadding / 2 && x < width + 32 - Menu.content.getWidth() && y > horizontalPadding / 2 && y < height - horizontalPadding - 32) {
            if (SwingUtilities.isLeftMouseButton(e)) {//Left click place choosen object
                for (Flag flag : flagManager.flags) {
                    if (flag.pos[0] == x && flag.pos[1] == y) {
                        isOccupied = true;
                        break;
                    }
                }
                if (!isOccupied) {
                    flagManager.addFlag(new Flag(id,new Integer[]{x,y},flagManager));
                }
            }

            if (SwingUtilities.isRightMouseButton(e)) {//Right click remove object
                for (Flag flag : flagManager.flags) {
                    if (flag.pos[0] == x && flag.pos[1] == y) {
                        flagManager.flags.remove(flag);
                        break;
                    }
                }
            }
        }
    }

    default void StartPosition(MouseEvent e, Integer verticalPadding, Integer horizontalPadding, Integer width, Integer height, Integer[] position) {
        boolean isOccupied = false;

        int x = (e.getX() - 16) - ((e.getX() - 16) % 32) + verticalPadding;
        int y = e.getY() - (e.getY() % 32) + horizontalPadding - 32;

        if (x > verticalPadding / 2 && x < width + 32 - Menu.content.getWidth() && y > horizontalPadding / 2 && y < height - horizontalPadding - 32) {
            if (SwingUtilities.isLeftMouseButton(e)) {//Left click place choosen object
                if (position[0] != null && position[1] != null) {
                    if (position[0] == x && position[1] == y) {
                        isOccupied = true;
                    }
                }
                if (!isOccupied) {
                    position[0] = x;
                    position[1] = y;
                }
            }

            if (SwingUtilities.isRightMouseButton(e)) {//Right click remove object
                position[0] = null;
                position[1] = null;
            }
        }
    }

    default ArrayList<Integer[]> placedToGrid(ArrayList<Integer[]> placedTilesData,ArrayList<Integer[]> gridData){
        int horizontalPadding = Map.horizontalPadding;
        int verticalPadding = Map.verticalPadding;
        Configs configs = new Configs();
        for (Integer[] element : placedTilesData){
            int placedX = element[0] - verticalPadding;
            int placedY = element[1] - horizontalPadding;

            // Calculate grid indices
            int gridX = placedX / 32;
            int gridY = placedY / 32;
            int gridWidth = configs.getWidthOfGrid(gridData);

            // Calculate ID
            int id = gridY * gridWidth + gridX;

            // Update fullGrid
            for (int i = 2; i < element.length; i++) {
                gridData.get(id)[i] = element[i];
            }
        }
        return gridData;
    }

    default ArrayList<Integer[]> flagsToGrid(FlagManager flagManager,ArrayList<Integer[]> gridData){
        int horizontalPadding = Map.horizontalPadding;
        int verticalPadding = Map.verticalPadding;
        Configs configs = new Configs();
        for (Flag flag : flagManager.flags){

            System.out.println(flag.pos[0] + "||" + flag.pos[1] + "||" + flag.group);
            int placedX = flag.pos[0] - verticalPadding;
            int placedY = flag.pos[1] - horizontalPadding;

            // Calculate grid indices
            int gridX = placedX / 32;
            int gridY = placedY / 32;
            int gridWidth = configs.getWidthOfGrid(gridData);

            // Calculate ID
            int id = gridY * gridWidth + gridX;

            // Update fullGrid
            gridData.get(id)[gridData.get(id).length-1] = flag.group;
        }
        return gridData;
    }


    // ------------------------------------Drawing Functions----------------------------------------

    default void drawPlacedTiles(Graphics2D g2,ArrayList<Integer[]> placedTilesData,ArrayList<BufferedImage> tileSprites){
        //Go through all placed tiles
        for (Integer[] object : placedTilesData){

            BufferedImage image = tileSprites.get(object[3]);
            Integer rotation = object[2];

            //Apply rotation to the element
            double rotationRequired = Math.toRadians (90*rotation);
            double locationX = image.getWidth() / 2;
            double locationY = image.getHeight() / 2;
            AffineTransform tx = AffineTransform.getRotateInstance(rotationRequired, locationX, locationY);
            AffineTransformOp op = new AffineTransformOp(tx, AffineTransformOp.TYPE_BILINEAR);

            // Drawing the rotated image at the required drawing locations
            g2.drawImage(op.filter(image, null), object[0], object[1], null);
        }
    }

    default void drawChecks(Graphics2D g2, FlagManager flagManager,Boolean isEditing, Color color){
        for (Flag flag : flagManager.flags){
            if (isEditing) {
                if (flag.isFinish()) {
                    g2.drawImage(Map.FinishImage, flag.pos[0], flag.pos[1], null);
                } else {
                    g2.drawImage(Map.CheckpointImage, flag.pos[0], flag.pos[1], null);
                    int posX = flag.pos[0] + 10;
                    int posY = flag.pos[1] + 30;
                    g2.drawString(String.valueOf(flag.group), posX, posY);
                }
            } else {
                g2.setPaint(color);
                g2.fillRect(flag.pos[0], flag.pos[1], 32, 32);
            }
        }
    }

    // ------------------------------------Private Functions----------------------------------------

    private void removeByCordinates(ArrayList<Integer[]> arrayList, Integer[] cordinates){
        for (Integer[] objects : arrayList){
            if (objects[0].equals(cordinates[0]) && objects[1].equals(cordinates[1])) {
                arrayList.remove(objects);
                break;
            }
        }
    }
}