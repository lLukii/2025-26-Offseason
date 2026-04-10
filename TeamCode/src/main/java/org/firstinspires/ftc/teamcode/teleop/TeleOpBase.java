package org.firstinspires.ftc.teamcode.teleop;

import static org.firstinspires.ftc.teamcode.subsystems.drive.DriveConstants.*;
import static org.firstinspires.ftc.teamcode.subsystems.intake.IntakeConstants.*;
import static org.firstinspires.ftc.teamcode.subsystems.shooter.ShooterConstants.*;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Gamepad;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;

import org.firstinspires.ftc.teamcode.util.CommandOpMode;
import org.firstinspires.ftc.teamcode.subsystems.drive.DriveTrain;
import org.firstinspires.ftc.teamcode.subsystems.intake.Intake;
import org.firstinspires.ftc.teamcode.subsystems.shooter.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.spindexer.Spindexer;

@TeleOp
public class TeleOpBase extends CommandOpMode {
    private DriveTrain drive;
    private Shooter shooter;
    private Intake intake;
    private Spindexer spindexer;
    private Gamepad gp1 = new Gamepad();
    private boolean intaking = true, farZone = false;
    public static Command shootSequence(Spindexer spindexer, Intake intake, double waitTime){
        int[][] shootOrder = {{0}, {1, 0}, {1, 0, 2}};
        int shots = spindexer.getCurIntakeSlot();
        Command[] commands = new Command[shots * 6 + 1];
        for(int i = 0; i < shots; i++){
            int idx = shootOrder[shots - 1][i];
            commands[6*i] = instant(() -> spindexer.setPosition(true, idx));
            commands[6*i+1] = waitMs(waitTime);
            commands[6*i+2] = instant(() -> intake.setTransferPos(FLIPPER_TRANSFER));
            commands[6*i+3] = waitMs(waitTime);
            commands[6*i+4] = instant(() -> intake.setTransferPos(FLIPPER_STATIONARY));
            commands[6*i+5] = waitMs(waitTime);
        }
        commands[6*shots] = instant(() -> spindexer.setPosition(false, 0));
        return sequential(commands);
    }

    public enum Alliance{
        RED,
        BLUE
    }

    public void init(){
        drive = new DriveTrain(hardwareMap);
        shooter = new Shooter(hardwareMap);
        intake = new Intake(hardwareMap);
        spindexer = new Spindexer(hardwareMap);

        shooter.setFlywheelPower(0);
        intake.setMotorPower(0);
        intake.setTransferPos(FLIPPER_STATIONARY);
        spindexer.setPosition(false, 0);
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        reset();
    }

    public void runTelemetry(){
        drive.telemetry(telemetry);
        shooter.telemetry(telemetry);
        spindexer.telemetry(telemetry);
        intake.telemetry(telemetry);
        telemetry.update();
    }

    public void loop(){
        super.loop();
        runTelemetry();

        double scale = intaking ? INTAKE_DRIVE_SPEED : OUTTAKE_DRIVE_SPEED;
        drive.manualDrive(
                -scale * gamepad1.right_stick_y,
                scale * gamepad1.right_stick_x,
                scale * gamepad1.left_stick_x,
                true
        );

        if(intaking){
            spindexer.intakeBall();
            int curSlot = spindexer.getCurIntakeSlot();
            shooter.setFlywheelPower(INTAKE_IDLING);
            intake.setMotorPower(INTAKE_POWER);
            intaking = !gamepad1.right_bumper && curSlot < 3;
            if(!intaking){
                gamepad1.rumble(200);
            }
        }
        else{
            shooter.setHoodPosition(farZone ? FAR_HOOD : CENTER_HOOD);
            intake.setMotorPower(0);
            shooter.setFlywheelPower(farZone ? SHOOTER_FAR : SHOOTER_CENTER);
            schedule(sequential(
                    shootSequence(spindexer, intake, farZone
                    ? FAR_WAITTIME : CLOSE_WAITTIME)),
                    instant(() -> intaking = true)
            );
        }

        gp1.copy(gamepad1);
    }

    public Alliance getAlliance(){
        return null;
    }
}
