package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

// Base mecanum.
// Convention : forward > 0 = avant, strafe > 0 = droite, rotate > 0 = sens horaire.
public class Mecanum {

    public final DcMotorEx frontLeft;
    public final DcMotorEx frontRight;
    public final DcMotorEx backLeft;
    public final DcMotorEx backRight;

    private final Batterie batterie;

    // Limite de vitesse en plus du bridage (mode précision, autonome...)
    private double vitesseMax = 1.0;

    public Mecanum(HardwareMap hardwareMap, Batterie batterie) {
        this.batterie = batterie;

        frontLeft = Materiel.moteur(hardwareMap, Config.MOTEUR_AVANT_GAUCHE);
        frontRight = Materiel.moteur(hardwareMap, Config.MOTEUR_AVANT_DROIT);
        backLeft = Materiel.moteur(hardwareMap, Config.MOTEUR_ARRIERE_GAUCHE);
        backRight = Materiel.moteur(hardwareMap, Config.MOTEUR_ARRIERE_DROIT);

        preparer(frontLeft, Config.INVERSER_AVANT_GAUCHE);
        preparer(frontRight, Config.INVERSER_AVANT_DROIT);
        preparer(backLeft, Config.INVERSER_ARRIERE_GAUCHE);
        preparer(backRight, Config.INVERSER_ARRIERE_DROIT);
    }

    // Toujours le même état au démarrage, quel que soit l'OpMode lancé avant
    private static void preparer(DcMotorEx m, boolean inverser) {
        m.setPower(0);
        m.setDirection(inverser ? DcMotor.Direction.REVERSE : DcMotor.Direction.FORWARD);
        m.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    // 0..1 : plafond de puissance (multiplié par le bridage du menu)
    public void setVitesseMax(double vitesseMax) {
        this.vitesseMax = Math.max(0, Math.min(1, vitesseMax));
    }

    public void drive(double forward, double strafe, double rotate) {

        double fl = forward + strafe + rotate;
        double fr = forward - strafe - rotate;
        double bl = forward - strafe + rotate;
        double br = forward + strafe - rotate;

        // Normalisation : aucune roue ne dépasse 100 %, les proportions sont gardées
        double max = 1.0;
        max = Math.max(max, Math.abs(fl));
        max = Math.max(max, Math.abs(fr));
        max = Math.max(max, Math.abs(bl));
        max = Math.max(max, Math.abs(br));

        double k = vitesseMax * Reglages.baseMax / max;

        frontLeft.setPower(batterie.compenser(fl * k));
        frontRight.setPower(batterie.compenser(fr * k));
        backLeft.setPower(batterie.compenser(bl * k));
        backRight.setPower(batterie.compenser(br * k));
    }

    // Commande dans le repère terrain (cap en radians, anti-horaire positif)
    // forward = vers +X terrain, strafe = vers la droite du terrain (-Y)
    public void driveField(double forward, double strafe, double rotate, double cap) {
        double f = strafe * Math.sin(-cap) + forward * Math.cos(-cap);
        double s = strafe * Math.cos(-cap) - forward * Math.sin(-cap);
        drive(f, s, rotate);
    }

    public void stop() {
        drive(0, 0, 0);
    }

    public double getRpmFL() { return frontLeft.getVelocity(AngleUnit.DEGREES) / 6; }
    public double getRpmFR() { return frontRight.getVelocity(AngleUnit.DEGREES) / 6; }
    public double getRpmBL() { return backLeft.getVelocity(AngleUnit.DEGREES) / 6; }
    public double getRpmBR() { return backRight.getVelocity(AngleUnit.DEGREES) / 6; }
}
