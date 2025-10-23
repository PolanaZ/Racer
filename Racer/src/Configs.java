import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

public class Configs {

    public static Dimension spaceBetween = new Dimension(40,10);//Menu elements spacing Dimension

    public Integer updateRotation(Integer rotationState, char direction) {
    // Updates given rotation state: (from 0 to 3)
        System.out.println(rotationState);
        if (direction == 'R') {
            rotationState -= 1;
            if (rotationState < 0) {
                rotationState = 3;
            }
        } else if (direction == 'L') {
            rotationState += 1;
            if (rotationState > 3) {
                rotationState = 0;
            }
        }
        System.out.println(rotationState + "After");
        Map.rotationState = rotationState;
        return rotationState;
    }

    public void prepareTiles(File file, HashMap<String,String> tileData /* pack of values, to witch are given values that define the tile */, ArrayList<BufferedImage> tileSprites, ArrayList<String> spritesNames) throws IOException {
    //tiles directory reader
        File[] directoryListing = file.listFiles();
        if (directoryListing != null) {
            for (File tile : directoryListing) {

                String name = tile.getName();
                name = name.replace(".png","");

                BufferedImage image = ImageIO.read(new FileInputStream(tile.getAbsolutePath()));

                if (spritesNames != null){
                    spritesNames.add(name);
                }
                tileSprites.add(image);
                tileData.put(name,tile.getPath());

            }
        } else {
        }

    }

    //function to get all surrounding tiles based on start position
    public ArrayList<Integer[]> getSurrounding(Integer[] coordinates){

        ArrayList<Integer[]> value = new ArrayList<>();
        ArrayList<Integer[]> source = Track.gridData;

        Integer x = coordinates[0];
        Integer y = coordinates[1];

        int gridWidth = getWidthOfGrid(source);

        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                Integer[] data = getGridData(source, x + j, y + i, gridWidth);
                value.add(data);
            }
        }
        return value;
    }

    //
    public Integer getWidthOfGrid(ArrayList<Integer[]> gridData){
        if (gridData.isEmpty()) {
            // Handle the case where there are no tiles
            return null;
        }

        int maxGridX = 0;
        int horizontalPadding = Map.horizontalPadding;
        int verticalPadding = Map.verticalPadding;

        int firstY = gridData.getFirst()[1] - horizontalPadding; // Get the first tile's y pos

        for (Integer[] element : gridData) {
            int placedX = element[0] - verticalPadding;
            int placedY = element[1] - horizontalPadding;

            if (placedY == firstY) { // Check if still in the same row
                int gridX = placedX / 32;
                if (gridX > maxGridX) {
                    maxGridX = gridX;
                }
            } else {
                break; // End of the row
            }
        }

        return maxGridX + 1;
    }

    //get data of one element in given position
    public Integer[] getGridData(ArrayList<Integer[]> grid, int objectX, int objectY, int gridWidth){
        objectX = (objectX - Map.verticalPadding) / 32;
        objectY = (objectY - Map.horizontalPadding) / 32;
        int id = objectY * gridWidth + objectX;
        //check if id is in bounds of grid
        if (id >= 0 && id < grid.size()) {
            return grid.get(id);
        } else {
            return null; // Return null if the index is out of bounds.
        }
    }

    //color mixer
    public Color getColorMix(Color ... colors){

        if (colors == null || colors.length==0){
            return new Color(0,0,0,0); //without color, return black with 0 opacity
        }

        float resultRed = 0.0f;
        float resultGreen = 0.0f;
        float resultBlue = 0.0f;
        float resultAlpha = 0.0f;

        for (Color color : colors){
            float alpha = color.getAlpha()/255.0f;
            float newAlpha = alpha * (1 - resultAlpha);
            resultRed += color.getRed() * newAlpha;
            resultGreen += color.getGreen() * newAlpha;
            resultBlue += color.getBlue() * newAlpha;
            resultAlpha += newAlpha;
        }

        int red = (int) (resultRed / resultAlpha);
        int green = (int) (resultGreen / resultAlpha);
        int blue = (int) (resultBlue / resultAlpha);
        int alpha = (int) (resultAlpha * 255);

        return new Color(red, green, blue, alpha);
    }
    // resize of font to given component
    public void fontResize(Component component, Integer size){
        try {
            component.setFont(new Font(component.getFont().getFontName(),component.getFont().getStyle(),size));
        } catch (Exception e){
            System.out.println("Error occurred: " + e.getLocalizedMessage());
        }
    }
}