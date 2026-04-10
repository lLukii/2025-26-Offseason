package org.firstinspires.ftc.teamcode.subsystems.drive;

import com.acmerobotics.dashboard.config.Config;

@Config
public class DriveConstants {
    public static double ODO_ENC_RESOLUTION = 2000 / (48 * Math.PI); // millimeters
    public static double INTAKE_DRIVE_SPEED = 0.8;
    public static double OUTTAKE_DRIVE_SPEED = 1;
}
