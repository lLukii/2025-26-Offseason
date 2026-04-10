package org.firstinspires.ftc.teamcode.subsystems.spindexer;

import static org.firstinspires.ftc.teamcode.subsystems.spindexer.SpindexerConstants.*;

import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Spindexer {
    private ServoImplEx spindexer;
    private DistanceSensor distanceSensor;
    private double curDist;
    private double[] intakePositions = {intake1, intake2, intake3};
    private double[] transferPositions = {transfer1, transfer2, transfer3};

    private int curIntakeSlot = 0;
    private ElapsedTime timer;
    private boolean automatic = true;


    public Spindexer(HardwareMap hardwareMap){
        spindexer = hardwareMap.get(ServoImplEx.class, "spindexer");
        spindexer.setPwmRange(new PwmControl.PwmRange(500, 2500));
        distanceSensor = hardwareMap.get(DistanceSensor.class, "distanceSensor");
        timer = new ElapsedTime();
    }

    public void setPosition(boolean transfer, int idx){
        setCurIntakeSlot(idx);
        spindexer.setPosition(transfer
                ? transferPositions[idx] : intakePositions[idx]
        );
    }

    public void telemetry(Telemetry t){
        t.addData("Intake slot", curIntakeSlot);
        t.addData("Distance sensor", curDist);
    }

    public int getCurIntakeSlot(){
        return curIntakeSlot;
    }

    public void setCurIntakeSlot(int idx){
        curIntakeSlot = idx;
    }

    public void intakeBall(){
        curDist = distanceSensor.getDistance(DistanceUnit.INCH);
        if (curDist < DIST_THRESHOLD && timer.seconds() > SPINDEXER_COOLDOWN){
            timer.reset();
            curIntakeSlot++;
            if(curIntakeSlot == 3) return;
            setPosition(false, curIntakeSlot);
        }
    }
}
