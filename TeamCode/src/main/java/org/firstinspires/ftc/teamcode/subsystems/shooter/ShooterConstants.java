package org.firstinspires.ftc.teamcode.subsystems.shooter;

import com.acmerobotics.dashboard.config.Config;

@Config
public class ShooterConstants {
    public static double P = 0.003, kF = 0.0006;
    public static int INTAKE_IDLING = 500;
    public static int SHOOTER_CENTER = 1550;
    public static int SHOOTER_AUTO = 1550;
    public static int SHOOTER_FAR = 1700;

    public static long CLOSE_WAITTIME = 175;
    public static long FAR_WAITTIME = 300;

    public static double FAR_HOOD = 0.15, CENTER_HOOD = 0.5;
}
