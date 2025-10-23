import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxEditor;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ExtraClassPack {
}
//Rotated track piece display class
class MenuRotationShow extends JComponent {


    BufferedImage image = ImageIO.read(new File("optionImages/Arrow.png"));
    Dimension size = new Dimension(32,32);

    public MenuRotationShow() throws IOException {
        setMaximumSize(size);
        setMinimumSize(size);
        setPreferredSize(size);

    }

    @Override
    public void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        AffineTransform affineTransform = new AffineTransform();
        affineTransform.translate(Menu.content.getWidth(),96);
        affineTransform.setToRotation(Math.toRadians(90 * Menu.rotationState),image.getHeight() / 2, image.getHeight() / 2);
        g2.drawImage(image,affineTransform,null);
    }
}

//Custom tile ComboBox renders
class CustomComboBoxRender extends DefaultListCellRenderer {

    @Override
    public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
        Component component = null;
        if (list!=null) {
            component = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value != null) {
                component.setBackground(Menu.bc);
            } else if (list != null) {
                component.setBackground(list.getBackground());
            }
        }
        return component;
    }
}
