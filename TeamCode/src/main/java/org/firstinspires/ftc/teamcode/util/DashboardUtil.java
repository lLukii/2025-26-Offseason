package org.firstinspires.ftc.teamcode.util;

import com.acmerobotics.dashboard.canvas.Canvas;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

public class DashboardUtil {
    public DashboardUtil(){}
    public static void drawRobot(TelemetryPacket packet, Pose2D t) {
        Canvas c = packet.fieldOverlay();
        final double ROBOT_RADIUS = 9;
        double cx = t.getX(DistanceUnit.INCH);
        double cy = t.getY(DistanceUnit.INCH);
        c.setStrokeWidth(1);
        c.strokeCircle(cx, cy, ROBOT_RADIUS);

        double fx = cx + 4.5 * Math.cos(t.getHeading(AngleUnit.RADIANS));
        double fy = cx + 4.5 * Math.sin(t.getHeading(AngleUnit.RADIANS));
        c.strokeLine(cx, cy, fx, fy);
    }
}