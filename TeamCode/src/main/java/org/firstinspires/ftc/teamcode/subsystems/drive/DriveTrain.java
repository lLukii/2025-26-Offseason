package org.firstinspires.ftc.teamcode.subsystems.drive;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.util.DashboardUtil;

import static org.firstinspires.ftc.teamcode.subsystems.drive.DriveConstants.ODO_ENC_RESOLUTION;

public class DriveTrain {
    private DcMotorEx leftFront, leftBack, rightBack, rightFront;
    private GoBildaPinpointDriver pinpoint;
    private double absX, absY, absHeading;
    private Pose2D prevOdoPose;
    private boolean visionDetected;

    public DriveTrain(HardwareMap hardwareMap){
        leftFront = hardwareMap.get(DcMotorEx.class, "leftFront");
        leftBack = hardwareMap.get(DcMotorEx.class, "leftBack");
        rightBack = hardwareMap.get(DcMotorEx.class, "rightBack");
        rightFront = hardwareMap.get(DcMotorEx.class, "rightFront");

        rightFront.setDirection(DcMotorSimple.Direction.REVERSE);
        rightBack.setDirection(DcMotorSimple.Direction.REVERSE);

        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.REVERSED);
        pinpoint.setEncoderResolution(ODO_ENC_RESOLUTION, DistanceUnit.MM);
        pinpoint.setOffsets(-1.5, -8.1, DistanceUnit.INCH); // taken from PedroPathing constants
        pinpoint.resetPosAndIMU();

        prevOdoPose = new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0);
    }

    public void manualDrive(double y, double x, double rx, boolean fieldCentric){
        double heading = fieldCentric ? getBotPose().getHeading(AngleUnit.RADIANS) : 0;

        // Rotate the movement direction counter to the bot's rotation
        double rotX = x * Math.cos(-heading) - y * Math.sin(-heading);
        double rotY = x * Math.sin(-heading) + y * Math.cos(-heading);
        rotX = rotX * 1.1;  // Counteract imperfect strafing

        // but only if at least one is out of the range [-1, 1]
        double denominator = Math.max(Math.abs(rotY) + Math.abs(rotX) + Math.abs(rx), 1);
        double frontLeftPower = (rotY + rotX + rx) / denominator;
        double backLeftPower = (rotY - rotX + rx) / denominator;
        double frontRightPower = (rotY - rotX - rx) / denominator;
        double backRightPower = (rotY + rotX - rx) / denominator;

        leftFront.setPower(frontLeftPower);
        leftBack.setPower(backLeftPower);
        rightFront.setPower(frontRightPower);
        rightBack.setPower(backRightPower);
        pinpoint.update();
    }

    public Pose2D getBotPose(){
        return pinpoint.getPosition();
    }

    public void telemetry(Telemetry t){
        Pose2D botPose = getBotPose();
        t.addData("----DRIVE----", "");
        t.addData("Vision X:", botPose.getX(DistanceUnit.INCH));
        t.addData("Vision Y:", botPose.getY(DistanceUnit.INCH));
        t.addData("Vision Heading:", botPose.getHeading(AngleUnit.DEGREES));
        TelemetryPacket packet = new TelemetryPacket();
        packet.fieldOverlay().setStroke("#3F51B5");
        DashboardUtil.drawRobot(packet, getBotPose());
        FtcDashboard.getInstance().sendTelemetryPacket(packet);
    }
}