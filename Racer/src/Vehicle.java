import javax.imageio.ImageIO;
import javax.sound.midi.Soundbank;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public abstract class Vehicle {

    static double x, y; // Vehicle's position
    static Integer width = 10;
    static Integer height = 5; //Vehicle size
    double velocityX, velocityY; // Vehicle's velocity
    double acceleration = 0.0;
    double maxAcceleration = 100.0;
    double deceleration;// Vehicle's deceleration
    double breakPower;
    double frontDirection = 0.0;
    double rotation; // Vehicle's rotation
    double rotationPower; // How fast the Vehicle turns
    double rotationSpeed; // How fast the Vehicle is currently turning
    double previousRotation;
    double maxSpeed; // Maximum speed of the Vehicle
    double dynamicMaxSpeed;
    double desiredMaxSpeed;
    double friction;// Adjust this value to control friction
    double grip;
    double rotationCorrectionSpeed = 2.0;//Speed of correcting rotation spacing
    double lerpSpeed = 2.0;

    double spriteWidth;
    double spriteHeight;

    Configs configs = new Configs();

    public Vehicle(Double givenX,Double givenY,Double maxAcceleration, Double deceleration , Double breakPower, Double rotationPower, Double maxSpeed, Double standardFriction, Double rotationCorrectionSpeed, Double grip) {

        x = givenX;
        y = givenY;

        this.maxAcceleration = maxAcceleration;
        this.deceleration = deceleration;
        this.breakPower = breakPower;
        this.rotationPower = rotationPower;
        this.maxSpeed = maxSpeed;
        this.grip = grip;
        friction = standardFriction;
        this.rotationCorrectionSpeed = rotationCorrectionSpeed;


        dynamicMaxSpeed = maxSpeed;
    }
    //-----------Abstract Functions----------------

    abstract void setFinishActivation(boolean state);
    abstract boolean getFinishingState();
    abstract void setGroupAchieved(Integer groupID);
    abstract boolean isAllAchieved();
    abstract double getImagesWidth();
    abstract double getImagesHeight();

    //--------------------------------------------
    public void update(double deltaTime, boolean accelerating, boolean breaking, int rotationDirection) {
        if (accelerating) {
            // Accelerate if the key is pressed

            double logAcceleration = Math.log10(1 + acceleration) * 100;
            if (logAcceleration == 0){
                acceleration = Math.min(maxAcceleration, logAcceleration+1);
            }
            else {
                acceleration = Math.min(maxAcceleration, logAcceleration);
            }
        } else if (!accelerating && breaking){
            // Decelerate harder if the break key is pressed
            System.out.println("Decelerating : break");
            acceleration = Math.max(0, acceleration - (deceleration*breakPower*10) * deltaTime);
        } else if(!accelerating) {
            System.out.println("Decelerating : no input");
            acceleration = Math.max(0, acceleration - deceleration * deltaTime);
        }

        spriteWidth = getImagesWidth();
        spriteHeight = getImagesHeight();

        //getting the center of cart based of its sprite size
        double kartCenterX = x + (spriteWidth / 2.0f);
        double kartCenterY = y + (spriteHeight / 2.0f);

        //getting touching tile id
        int tileXIndex = (int) ((kartCenterX+ 16) / 32);
        int tileYIndex = (int) (kartCenterY / 32);

        //calculating the center of a tile player is on
        int tileCenterX = tileXIndex * 32 + (32 / 2) + Map.horizontalPadding - 32;
        int tileCenterY = tileYIndex * 32 + (32 / 2) + Map.horizontalPadding - 32;

        //based on snapped to grid position we calculate the surrounding tiles around the player and the one he is at
        Integer[] pos = {tileCenterX, tileCenterY};
        ArrayList<Integer[]> surrounding = configs.getSurrounding(pos);
        //calculating the grip of tile {[4]} that the player is interacting with {get(4)}
        double tileGrip = (double) surrounding.get(4)[4]/192;
        tileGrip*=tileGrip*tileGrip;
        tileGrip = Math.min(2.0,tileGrip);

        desiredMaxSpeed = maxSpeed*(tileGrip*1.2);
//        System.out.println("DesiredMax: " + desiredMaxSpeed);
        dynamicMaxSpeed = dynamicMaxSpeed + (desiredMaxSpeed - dynamicMaxSpeed) * lerpSpeed * deltaTime;
        dynamicMaxSpeed = Math.max(1,dynamicMaxSpeed);
//        System.out.println("Max speed: " +dynamicMaxSpeed);
//
//        System.out.println("Grip value: " + tileGrip);
        // Update velocity based on acceleration and direction
//        System.out.println("Acceleration: " + acceleration);
        velocityX += (acceleration*(grip/1.2)) * Math.cos(rotation) * deltaTime;
        velocityY += (acceleration*(grip/1.2)) * Math.sin(rotation) * deltaTime;
//        System.out.println("velocityX: " + velocityX + ", velocityY: " + velocityY);

        //getting the flag of tile {[5]} that the player is interacting with {get(4)}
        int flagGroup = surrounding.get(4)[5];
        if (flagGroup > 0){//When flag group is checkpoint
            System.out.println("Flag is here! " + surrounding.get(4)[5]);
            setGroupAchieved(flagGroup);
        } else if (surrounding.get(4)[5] ==0){//When flag group is Finish
            if (isAllAchieved()){
                setFinishActivation(true);
            }
        } else if (surrounding.get(4)[5] != 0 && getFinishingState()){//When flag group isn't finished but vehicle is still in finish mode
            setFinishActivation(false);
        }

        //Map border collision check
        if (x - width/2 <= Map.verticalPadding - 4) {//left
            velocityX *= velocityX / 10;
        }
        if (x + width/2 >= Map.width - Map.verticalPadding - 32-4) {//right
            velocityX *= -velocityX / 10;
        }
        if (y - height/2 <= Map.horizontalPadding - 4) {//top
            velocityY *= velocityY / 10;
        }
        if (y + height/2 >= Map.height - Map.horizontalPadding - 32) {//bottom
            velocityY *= -velocityY / 10;
        }

        // Handle input
        if (rotationDirection != 0) {
            frontDirection += (double) rotationDirection / 10;
        } else if (rotationDirection == 0) {
            frontDirection = rotation;
        }

        // Gradual rotation correction
        double rotationDifference = frontDirection - rotation;

        rotation += rotationDifference * rotationCorrectionSpeed * deltaTime;

        // Limit speed to maxSpeed
        double currentSpeed = Math.sqrt(velocityX * velocityX + velocityY * velocityY);
        if (currentSpeed > dynamicMaxSpeed) {
            velocityX = (velocityX / currentSpeed) * dynamicMaxSpeed;
            velocityY = (velocityY / currentSpeed) * dynamicMaxSpeed;
        }

        System.out.println(velocityX + "||" + velocityY);
        // Update position based on velocity
        x += velocityX * deltaTime;
        y += velocityY * deltaTime;

//        System.out.println(velocityX + " |velocities| " + velocityY);
//        System.out.println(x + " |x and y position| " + y);
//        System.out.println(acceleration + "acceleration");

        rotationSpeed = (rotation - previousRotation) / deltaTime;
        previousRotation = rotation;

        // Adjust lerp intensity
        double steerLerp = 0.1 + (Math.abs(rotationSpeed)*0.07) * 0.5;
        steerLerp -= (steerLerp * 0.3) * tileGrip;
        // Update rotation with player input info
        double targetRotation = rotation + ((rotationPower * tileGrip) * rotationDirection) * deltaTime;
        rotation = rotation + (targetRotation - rotation) * steerLerp;

    }
}
