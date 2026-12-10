package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

/*
 * SHOOTER : 2 moteurs, 2 roues qui tournent en sens opposé.
 * Chaque roue a son PID : elle garde la vitesse voulue, même quand la batterie baisse
 * et même juste après un tir (la roue ralentit -> le PID remet de la puissance).
 */
public class Shooter {

    private final DcMotorEx moteur1, moteur2;
    private final Robot robot;                   // pour connaître la tension de la batterie
    private final Pid pid1 = new Pid();
    private final Pid pid2 = new Pid();

    private double consigne = Config.SHOOTER_RPM;   // tr/min voulus
    private boolean enMarche = false;
    private final ElapsedTime chronoMarche = new ElapsedTime();   // depuis quand le shooter tourne
    private double puissance1 = 0, puissance2 = 0;  // affichées sur la Driver Station

    Shooter(HardwareMap hardwareMap, Robot robot) {
        this.robot = robot;
        moteur1 = Robot.moteur(hardwareMap, Config.SHOOTER_1, Config.INVERSER_SHOOTER_1);
        moteur2 = Robot.moteur(hardwareMap, Config.SHOOTER_2, Config.INVERSER_SHOOTER_2);
        // Roue libre à l'arrêt (pas de frein brutal sur une roue lourde)
        moteur1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        moteur2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
    }

    // ===================== VITESSE VOULUE (boutons du copilote) =====================
    public void plusVite()        { consigne = Math.min(consigne + Config.SHOOTER_PAS_RPM, Config.SHOOTER_RPM_MAX); }
    public void moinsVite()       { consigne = Math.max(consigne - Config.SHOOTER_PAS_RPM, 0); }
    public void vitesseDeDepart() { consigne = Config.SHOOTER_RPM; }
    public double consigne()      { return consigne; }

    // ===================== MARCHE / ARRIÈRE / ARRÊT (à appeler à chaque boucle) =====================
    public void tourner() {
        if (!enMarche) chronoMarche.reset();
        enMarche = true;
        double coefBatterie = Config.TENSION_REFERENCE / robot.tension();
        if (Config.SHOOTER_MODE_RPM) {
            puissance1 = pid1.calculer(consigne, rpm1(), coefBatterie);
            puissance2 = pid2.calculer(consigne, rpm2(), coefBatterie);
        } else {
            // Mode SECOURS : la puissance "normale" pour cette vitesse, sans mesurer la vitesse
            puissance1 = puissance2 = Range.clip(Config.SHOOTER_F * consigne / 1000 * coefBatterie, 0, 1);
        }
        moteur1.setPower(puissance1);
        moteur2.setPower(puissance2);
    }

    public void reculer() {
        arreter();
        puissance1 = puissance2 = robot.compenser(-Config.SHOOTER_PUISSANCE_ARRIERE);
        moteur1.setPower(puissance1);
        moteur2.setPower(puissance2);
    }

    public void arreter() {
        enMarche = false;
        pid1.reset();
        pid2.reset();
        puissance1 = puissance2 = 0;
        moteur1.setPower(0);
        moteur2.setPower(0);
    }

    // ===================== MESURES =====================
    // Vitesse de chaque roue en tr/min (toujours positive)
    public double rpm1() { return Math.abs(moteur1.getVelocity()) * 60 / Config.SHOOTER_TICKS_PAR_TOUR; }
    public double rpm2() { return Math.abs(moteur2.getVelocity()) * 60 / Config.SHOOTER_TICKS_PAR_TOUR; }
    public double puissance1() { return puissance1; }
    public double puissance2() { return puissance2; }

    // Prêt à tirer : en marche et les 2 roues à moins de 5 % de la vitesse voulue
    public boolean pret() {
        if (!enMarche || consigne <= 0) return false;
        if (!Config.SHOOTER_MODE_RPM) return chronoMarche.seconds() > 2;   // secours : on ne mesure pas
        double tolerance = consigne * Config.SHOOTER_TOLERANCE;
        return Math.abs(rpm1() - consigne) <= tolerance
            && Math.abs(rpm2() - consigne) <= tolerance;
    }

    /*
     * ===================== PID D'UNE ROUE =====================
     * puissance = F x consigne            la puissance "normale" pour cette vitesse (compensée batterie)
     *           + P x erreur              corrige l'écart tout de suite
     *           + I x somme des erreurs   efface le petit écart qui reste
     *           + D x variation de l'erreur
     * erreur = vitesse voulue - vitesse mesurée. Gains en "puissance pour 1000 tr/min" (voir Config).
     */
    private static class Pid {
        private double somme = 0;          // somme des erreurs (tr/min x secondes)
        private double erreurPrec = 0;
        private boolean premier = true;
        private final ElapsedTime chrono = new ElapsedTime();

        void reset() {
            somme = 0;
            premier = true;
            chrono.reset();
        }

        double calculer(double consigne, double mesure, double coefBatterie) {
            double dt = Range.clip(chrono.seconds(), 0.001, 0.1);   // temps depuis la boucle d'avant
            chrono.reset();
            double erreur = consigne - mesure;

            // I travaille seulement PRÈS de la consigne. Sinon la somme gonfle pendant que la roue
            // lourde change de vitesse, et la roue dépasse ensuite (le 800 -> 2500 tr/min).
            if (Math.abs(erreur) < Config.SHOOTER_ZONE_I) somme += erreur * dt;
            else somme = 0;
            // ... et I n'ajoute jamais plus que SHOOTER_I_MAX de puissance
            if (Config.SHOOTER_I > 0) {
                double sommeMax = Config.SHOOTER_I_MAX * 1000 / Config.SHOOTER_I;
                somme = Range.clip(somme, -sommeMax, sommeMax);
            }

            double variation = premier ? 0 : (erreur - erreurPrec) / dt;
            erreurPrec = erreur;
            premier = false;

            double f = Config.SHOOTER_F * consigne / 1000 * coefBatterie;
            double p = Config.SHOOTER_P * erreur / 1000;
            double i = Config.SHOOTER_I * somme / 1000;
            double d = Config.SHOOTER_D * variation / 1000;

            // Roue trop rapide (vitesse baissée) : puissance un peu négative = on la freine
            return Range.clip(f + p + i + d, -Config.SHOOTER_FREIN_MAX, 1);
        }
    }
}
