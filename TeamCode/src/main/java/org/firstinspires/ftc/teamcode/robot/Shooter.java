package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

/*
 * Shooter : 2 moteurs.
 * Mode RPM (Config.SHOOTER_MODE_RPM = true) : le hub RÉGULE la vitesse en tr/min.
 *   -> tirs identiques batterie pleine ou fatiguée, et la roue reprend sa vitesse après chaque balle.
 *   -> la compensation batterie est inutile : la régulation s'en charge.
 * Mode puissance : puissance fixe, compensée par la batterie.
 */
public class Shooter {

    private final DcMotorEx moteur1;
    private final DcMotorEx moteur2;
    private final Batterie batterie;

    private boolean actif = false;

    public Shooter(HardwareMap hardwareMap, Batterie batterie) {
        this.batterie = batterie;
        moteur1 = Materiel.moteur(hardwareMap, Config.MOTEUR_SHOOTER_1);
        moteur2 = Materiel.moteur(hardwareMap, Config.MOTEUR_SHOOTER_2);
        preparer(moteur1, Config.INVERSER_SHOOTER_1);
        preparer(moteur2, Reglages.shooter2Inverse);
        sens2Applique = Reglages.shooter2Inverse;
    }

    // Sens du moteur 2 : réglable dans le menu, appliqué tout de suite
    private boolean sens2Applique;
    private void appliquerSens2() {
        if (Reglages.shooter2Inverse != sens2Applique) {
            sens2Applique = Reglages.shooter2Inverse;
            moteur2.setDirection(sens2Applique ? DcMotor.Direction.REVERSE : DcMotor.Direction.FORWARD);
        }
    }

    private static void preparer(DcMotorEx m, boolean inverser) {
        m.setPower(0);
        m.setDirection(inverser ? DcMotor.Direction.REVERSE : DcMotor.Direction.FORWARD);
        m.setMode(Config.SHOOTER_MODE_RPM ? DcMotor.RunMode.RUN_USING_ENCODER : DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT); // la roue s'arrête en roue libre
    }

    // Un appui Y (+) / X (-) du copilote. La valeur est sauvegardée.
    public void augmenter() { changer(+1); }
    public void diminuer()  { changer(-1); }

    private void changer(int sens) {
        if (Config.SHOOTER_MODE_RPM) {
            Reglages.shooterRpm = Math.max(0, Math.min(Config.SHOOTER_RPM_MAX,
                    Reglages.shooterRpm + sens * Config.SHOOTER_PAS_RPM));
        } else {
            Reglages.shooterPuissance = Math.max(0, Math.min(1,
                    Math.round((Reglages.shooterPuissance + sens * Config.SHOOTER_PAS_PUISSANCE) * 100) / 100.0));
        }
        Reglages.sauver();
    }

    // avant = tir, arriere = sens inverse (bourrage). À appeler à chaque boucle.
    public void drive(boolean avant, boolean arriere) {
        actif = avant;
        appliquerSens2();
        if (avant) {
            if (Config.SHOOTER_MODE_RPM) {
                double ticksParSec = rpmVersTicks(cible());
                moteur1.setVelocity(ticksParSec);
                moteur2.setVelocity(ticksParSec);
            } else {
                double p = batterie.compenser(Reglages.shooterPuissance);
                moteur1.setPower(p);
                moteur2.setPower(p);
            }
        } else if (arriere) {
            double p = batterie.compenser(-Config.SHOOTER_PUISSANCE_ARRIERE);
            moteur1.setPower(p);
            moteur2.setPower(p);
        } else {
            moteur1.setPower(0);
            moteur2.setPower(0);
        }
    }

    public void stop() {
        drive(false, false);
    }

    // En ticks (et pas en degrés) : ne dépend pas du type de moteur choisi dans la config DS.
    // tr/min MOTEUR (avant la réduction éventuelle de l'UltraPlanetary).
    private static double rpmVersTicks(double rpm) { return rpm / 60.0 * Config.SHOOTER_TICKS_PAR_TOUR; }
    public double getRpm1() { return moteur1.getVelocity() * 60.0 / Config.SHOOTER_TICKS_PAR_TOUR; }
    public double getRpm2() { return moteur2.getVelocity() * 60.0 / Config.SHOOTER_TICKS_PAR_TOUR; }

    // Consigne bornée (une vieille valeur sauvegardée trop haute est ramenée au max)
    private static double cible() { return Math.max(0, Math.min(Config.SHOOTER_RPM_MAX, Reglages.shooterRpm)); }

    // Texte pour la télémétrie : "3000 tr/min" ou "0.95"
    public String consigne() {
        return Config.SHOOTER_MODE_RPM
                ? String.format("%.0f tr/min", Reglages.shooterRpm)
                : String.format("puissance %.2f", Reglages.shooterPuissance);
    }

    // true si le shooter tourne et que les DEUX roues sont à la bonne vitesse
    public boolean pret() {
        if (!actif) return false;
        if (!Config.SHOOTER_MODE_RPM) return true;
        double cible = cible();
        double tol = cible * Config.SHOOTER_TOLERANCE;
        return cible > 0
                && Math.abs(Math.abs(getRpm1()) - cible) <= tol
                && Math.abs(Math.abs(getRpm2()) - cible) <= tol;
    }
}
