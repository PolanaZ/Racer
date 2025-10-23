import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class Kart extends Vehicle {

    static double maxAcceleration = 100.0;
    static double deceleration = 200.0;// Vehicle's acceleration
    static double breakPower = 10;
    static double rotationPower = 2; // How fast the Vehicle turns
    static double maxSpeed = 100.0; // Maximum speed of the Vehicle
    static double friction = 1;// Adjust this value to control friction
    static double rotationCorrectionSpeed = 2.0;//Speed of correcting rotation spacing
    static double grip = 5.2;

    static BufferedImage image;
    private boolean isFinishing = false;
    private boolean achievedCheck = false;

    Integer lastId;

    FlagManager flagManager;

    public Kart(Double givenX,Double givenY,Double givenRotation,FlagManager flagManager) {

        super(givenX,givenY,maxAcceleration,deceleration,breakPower,rotationPower,maxSpeed,friction,rotationCorrectionSpeed,grip);
        this.flagManager = flagManager;
        this.rotation = givenRotation;

        try {
            image = ImageIO.read(new File("vehicles/kart.png"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void drawVehicle(Graphics2D g2){

        System.out.println("rotation: " + rotation);

        //Apply rotation to the element
        double locationX = image.getWidth() / 2;
        double locationY = image.getWidth() / 2;
        AffineTransform tx = AffineTransform.getRotateInstance(rotation, locationX, locationY);
        AffineTransformOp op = new AffineTransformOp(tx, AffineTransformOp.TYPE_BILINEAR);

        // Drawing the rotated image at the required drawing locations
        g2.drawImage(op.filter(image, null),(int) x,(int) y, null);

    }

    @Override
    void setFinishActivation(boolean state) {
        this.isFinishing = state;
        if (!isFinishing){
            flagManager.deactivateAll();
        }
    }

    @Override
    boolean getFinishingState() {
        return this.isFinishing;
    }

    @Override
    void setGroupAchieved(Integer groupID) {
        flagManager.setGroupStatus(true,groupID);
        this.lastId = groupID;
        achievedCheck = true;
    }

    @Override
    boolean isAllAchieved() {
        return flagManager.isAllAchieved();
    }

    @Override
    double getImagesWidth() {
        return image.getWidth();
    }

    @Override
    double getImagesHeight() {
        return image.getHeight();
    }

    public boolean returnFinishing(){
        return this.isFinishing;
    }

    public boolean returnCheckpointing(){
        return this.achievedCheck;
    }

    public void disableCheckpointing(){
        this.achievedCheck = false;
        this.lastId = 0;
    }

    public Integer returnCheckpointId(){
        return this.lastId;
    }
}
