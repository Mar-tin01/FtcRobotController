package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

/*
 * Shooter : 2 moteurs (2 roues en sens opposé).
 *
 * Mode RPM (Config.SHOOTER_MODE_RPM = true) : NOTRE régulateur PIDF, réglable par le copilote
 * (menu) et sauvegardé. Chaque roue a son propre régulateur.
 *   puissance = F x consigne          (la puissance "qui devrait suffire", compensée batterie)
 *             + P x erreur            (corrige l'écart)
 *             + I x somme des erreurs (corrige l'écart qui reste ; seulement PRÈS de la consigne)
 *             - D x accélération      (freine les variations brusques)
 *   -> pas de "windup" : l'intégrale ne gonfle pas pendant la montée en vitesse
 *      (c'était la cause du dépassement 800 -> 2500 avec la roue lourde).
 *   -> si la roue va trop vite (consigne baissée), le régulateur FREINE un peu
 *      (puissance négative, au plus Config.SHOOTER_FREIN_MAX) au lieu d'attendre la roue libre.
 *
 * Mode puissance : puissance fixe, compensée par la batterie.
 */
public class Shooter {

    private final DcMotorEx moteur1;
    private final DcMotorEx moteur2;
    private final Batterie batterie;
    private final Regulateur reg1 = new Regulateur();
    private final Regulateur reg2 = new Regulateur();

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
        // Notre propre régulateur : le hub envoie juste la puissance (l'encodeur reste lu)
        m.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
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
                double cible = cible();
                moteur1.setPower(reg1.calculer(cible, getRpm1()));
                moteur2.setPower(reg2.calculer(cible, getRpm2()));
            } else {
                double p = batterie.compenser(Reglages.shooterPuissance);
                moteur1.setPower(p);
                moteur2.setPower(p);
            }
        } else {
            reg1.reset();
            reg2.reset();
            if (arriere) {
                double p = batterie.compenser(-Config.SHOOTER_PUISSANCE_ARRIERE);
                moteur1.setPower(p);
                moteur2.setPower(p);
            } else {
                moteur1.setPower(0);
                moteur2.setPower(0);
            }
        }
    }

    public void stop() {
        drive(false, false);
    }

    // tr/min MOTEUR (avant la réduction éventuelle de l'UltraPlanetary), en valeur absolue
    public double getRpm1() { return Math.abs(moteur1.getVelocity()) * 60.0 / Config.SHOOTER_TICKS_PAR_TOUR; }
    public double getRpm2() { return Math.abs(moteur2.getVelocity()) * 60.0 / Config.SHOOTER_TICKS_PAR_TOUR; }

    // Puissance envoyée par le régulateur (télémétrie, pour régler le PID)
    public double getPuissance1() { return reg1.puissance; }
    public double getPuissance2() { return reg2.puissance; }

    // Consigne bornée (une vieille valeur sauvegardée trop haute est ramenée au max)
    private static double cible() { return Math.max(0, Math.min(Config.SHOOTER_RPM_MAX, Reglages.shooterRpm)); }

    // Texte pour la télémétrie : "1800 tr/min" ou "0.95"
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
                && Math.abs(getRpm1() - cible) <= tol
                && Math.abs(getRpm2() - cible) <= tol;
    }

    // ===== Régulateur PIDF d'une roue =====
    // Gains en "puissance pour 1000 tr/min" pour avoir des chiffres lisibles dans le menu.
    private class Regulateur {
        double integrale = 0;    // tr/min x s
        double rpmPrec = Double.NaN;
        double puissance = 0;
        long tempsPrec = 0;

        void reset() {
            integrale = 0;
            rpmPrec = Double.NaN;
            tempsPrec = 0;
            puissance = 0;
        }

        double calculer(double cible, double rpm) {
            long maintenant = System.nanoTime();
            double dt = tempsPrec == 0 ? 0.02 : Math.max(0.001, Math.min(0.1, (maintenant - tempsPrec) / 1e9));
            tempsPrec = maintenant;
            double erreur = cible - rpm;

            // I : seulement près de la consigne (anti-windup), et bornée
            if (Math.abs(erreur) < Config.SHOOTER_ZONE_INTEGRALE) integrale += erreur * dt;
            else integrale = 0;
            if (Reglages.shooterI > 0) {
                double maxI = Config.SHOOTER_I_MAX * 1000 / Reglages.shooterI;
                integrale = Math.max(-maxI, Math.min(maxI, integrale));
            }

            // D : sur la mesure (pas de coup de boutoir quand on change la consigne)
            double acceleration = Double.isNaN(rpmPrec) ? 0 : (rpm - rpmPrec) / dt;
            rpmPrec = rpm;

            double f = Reglages.shooterF * cible / 1000 * batterie.coefficient();
            double p = Reglages.shooterP * erreur / 1000;
            double i = Reglages.shooterI * integrale / 1000;
            double d = -Reglages.shooterD * acceleration / 1000;
            puissance = Math.max(-Config.SHOOTER_FREIN_MAX, Math.min(1, f + p + i + d));
            return puissance;
        }
    }
}
