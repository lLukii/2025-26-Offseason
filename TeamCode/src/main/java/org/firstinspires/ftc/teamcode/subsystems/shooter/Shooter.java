package org.firstinspires.ftc.teamcode.subsystems.shooter;

import static org.firstinspires.ftc.teamcode.subsystems.shooter.ShooterConstants.P;
import static org.firstinspires.ftc.teamcode.subsystems.shooter.ShooterConstants.kF;

import com.pedropathing.control.PIDFCoefficients;
import com.pedropathing.control.PIDFController;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;


public class Shooter {
    private DcMotorEx leftFlywheel, rightFlywheel;
    private Servo hoodServo;

    private PIDFController pidfController;

    public Shooter(HardwareMap hardwareMap){
        leftFlywheel = hardwareMap.get(DcMotorEx.class, "leftFlywheel");
        rightFlywheel = hardwareMap.get(DcMotorEx.class, "rightFlywheel");
        leftFlywheel.setDirection(DcMotorSimple.Direction.REVERSE);
        rightFlywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        pidfController = new PIDFController(new PIDFCoefficients(P, 0, 0, kF));

        hoodServo = hardwareMap.get(Servo.class, "hoodServo");
    }

    public void setFlywheelPower(double targetVelo){
        double curVelo = rightFlywheel.getVelocity();
        pidfController.updateError(targetVelo - curVelo);
        double power = Range.clip(pidfController.run(), -1, 1);
        leftFlywheel.setPower(power);
        rightFlywheel.setPower(power);
    }

    public void setHoodPosition(double pos) {
        hoodServo.setPosition(pos);
    }

    public void telemetry(Telemetry t){
        t.addData("Motor Velocity:", rightFlywheel.getVelocity());
    }
}
