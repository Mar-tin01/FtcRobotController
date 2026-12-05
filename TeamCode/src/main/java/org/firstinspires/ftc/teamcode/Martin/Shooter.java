package org.firstinspires.ftc.teamcode.Martin;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

// Un shooter à vitesse RÉGULÉE (tirs réguliers quelle que soit la batterie)
// + une tourelle pilotée en puissance par un moteur.
public class Shooter {

    // Noms dans la config du robot
    private static final String NOM_SHOOTER = "shooterPollen";
    private static final String NOM_TOURELLE = "tourelle";

    // /!\ À VÉRIFIER AU PREMIER TEST : si ça tourne à l'envers, passer à true
    private static final boolean INVERSER_SHOOTER = false;
    private static final boolean INVERSER_TOURELLE = false;

    private static final double RPM_PAR_DEFAUT = 3000;     // à régler selon le moteur / le tir
    private static final double TOLERANCE = 0.03;          // 3 % autour de la cible = "prêt"
    private static final double TOURELLE_PUISSANCE_MAX = 0.5; // plafond de la tourelle (sécurité)

    private final DcMotorEx shooter;
    private final DcMotor tourelle;

    private double rpmCible = RPM_PAR_DEFAUT;
    private boolean actif = false;

    public Shooter(HardwareMap hardwareMap) {
        shooter = hardwareMap.get(DcMotorEx.class, NOM_SHOOTER);
        tourelle = hardwareMap.get(DcMotor.class, NOM_TOURELLE);

        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        tourelle.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        if (INVERSER_SHOOTER) shooter.setDirection(DcMotor.Direction.REVERSE);
        if (INVERSER_TOURELLE) tourelle.setDirection(DcMotor.Direction.REVERSE);
    }

    public void setRpmCible(double rpm) {
        rpmCible = Math.max(0, rpm);
    }

    public double getRpmCible() {
        return rpmCible;
    }

    // Allume / éteint le shooter (à appeler à chaque boucle)
    public void drive(boolean actif) {
        this.actif = actif;
        if (actif) {
            shooter.setVelocity(rpmCible * 6, AngleUnit.DEGREES); // 1 tr/min = 6 deg/s
        } else {
            shooter.setPower(0);
        }
    }

    // Tourelle : -1..1, limité par TOURELLE_PUISSANCE_MAX
    public void tourelle(double puissance) {
        double p = Math.max(-1, Math.min(1, puissance)) * TOURELLE_PUISSANCE_MAX;
        tourelle.setPower(p);
    }

    public double getRpm() {
        return shooter.getVelocity(AngleUnit.DEGREES) / 6;
    }

    // true si le shooter est allumé et à la vitesse cible
    public boolean pret() {
        return actif && Math.abs(Math.abs(getRpm()) - rpmCible) <= rpmCible * TOLERANCE;
    }
}
