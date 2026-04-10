package org.firstinspires.ftc.teamcode.subsystems.intake;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class Intake {
    private DcMotorEx intakeMotor;
    private Servo intakeTransfer;
    private boolean intakeLoad = false;

    public Intake(HardwareMap hardwareMap){
        intakeMotor = hardwareMap.get(DcMotorEx.class, "intakeMotor");
        intakeTransfer = hardwareMap.get(Servo.class, "intakeTransfer");
    }

    public void setMotorPower(double power){
        intakeMotor.setPower(power);
    }

    public void setTransferPos(double pos){
        intakeTransfer.setPosition(pos);
    }

    public void telemetry(Telemetry t){
        //t.addData("Servo Position: ", intakeTransfer.getPosition());
    }
}
