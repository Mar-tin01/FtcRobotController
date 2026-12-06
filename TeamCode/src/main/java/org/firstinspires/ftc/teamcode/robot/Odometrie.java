package org.firstinspires.ftc.teamcode.robot;

import static org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit.MM;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

/*
 * Odométrie avec le Pinpoint.
 * Repère : X = avant du robot au départ, Y = gauche, cap anti-horaire positif (radians).
 *
 * Deux calculs de position tournent en même temps :
 *  - celui du Pinpoint (1500 fois/s)            -> getXPinpoint()/getYPinpoint()
 *  - celui de notre code (méthode de Martin)    -> getXCalcul()/getYCalcul()
 * Config.ODOMETRIE_PAR_PINPOINT choisit lequel est utilisé par getX()/getY().
 * Les deux sont affichés en télémétrie pour comparer.
 */
public class Odometrie {

    // Reste vrai entre les OpModes : le TeleOp ne refait pas le reset après l'autonome
    private static boolean initialisee = false;

    private final GoBildaPinpointDriver pinpoint;

    public final double circonference_mm = 2 * Math.PI * 16;
    public final double mm_par_tick = circonference_mm / 2000;

    private double x;
    private double y;
    private int tickXprec = 0;
    private int tickYprec = 0;
    private double capPrec = 0;
    private boolean premier = true;

    // Renvoie null si le Pinpoint est absent (et le note dans Materiel.manquants)
    public static Odometrie creer(HardwareMap hardwareMap, boolean forcerReset) {
        try {
            GoBildaPinpointDriver p = hardwareMap.get(GoBildaPinpointDriver.class, Config.PINPOINT);
            return new Odometrie(p, forcerReset || !initialisee);
        } catch (Exception e) {
            Materiel.noterManquant(Config.PINPOINT);
            return null;
        }
    }

    // Le robot doit rester immobile pendant un reset (calibration de l'IMU)
    private Odometrie(GoBildaPinpointDriver pinpoint, boolean reset) {
        this.pinpoint = pinpoint;
        pinpoint.setOffsets(Config.PINPOINT_OFFSET_X_MM, Config.PINPOINT_OFFSET_Y_MM, MM);
        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.FORWARD);
        if (reset) {
            pinpoint.resetPosAndIMU();
            initialisee = true;
        }
        pinpoint.update();
        // Le calcul "maison" repart de la position actuelle du Pinpoint
        x = reset ? 0 : pinpoint.getPosX(MM);
        y = reset ? 0 : pinpoint.getPosY(MM);
    }

    // Ajoute un déplacement robot (mm) en le faisant pivoter par le cap donné
    private void move(double xMm, double yMm, double capRad) {
        x += xMm * Math.cos(capRad) - yMm * Math.sin(capRad);
        y += xMm * Math.sin(capRad) + yMm * Math.cos(capRad);
    }

    public void update() {
        pinpoint.update();

        int tickX = pinpoint.getEncoderX();
        int tickY = pinpoint.getEncoderY();
        double cap = pinpoint.getHeading(AngleUnit.RADIANS);

        if (premier) {
            tickXprec = tickX;
            tickYprec = tickY;
            capPrec = cap;
            premier = false;
            return;
        }

        double deltaX = tickX - tickXprec;
        double deltaY = tickY - tickYprec;
        double deltaCap = cap - capPrec;
        if (deltaCap > Math.PI) deltaCap -= 2 * Math.PI;
        else if (deltaCap < -Math.PI) deltaCap += 2 * Math.PI;

        // Cap moyen du pas : plus juste que le cap de fin quand le robot tourne vite
        double capMoyen = capPrec + deltaCap / 2;

        tickXprec = tickX;
        tickYprec = tickY;
        capPrec = cap;

        // Correction des offsets (les pods bougent aussi quand le robot tourne)
        // /!\ Signes à valider par le test des 360° sur place : X et Y doivent revenir ~0
        double arcX = Config.PINPOINT_OFFSET_X_MM * deltaCap;
        double arcY = Config.PINPOINT_OFFSET_Y_MM * deltaCap;

        double xMm = deltaX * mm_par_tick - arcX;
        double yMm = deltaY * mm_par_tick + arcY;

        move(xMm, yMm, capMoyen);
    }

    // Remet X, Y à 0 sans toucher au cap (pas de recalibration de l'IMU)
    public void resetPosition() {
        pinpoint.setPosX(0, MM);
        pinpoint.setPosY(0, MM);
        x = 0;
        y = 0;
    }

    public double getX() { return Config.ODOMETRIE_PAR_PINPOINT ? getXPinpoint() : x; }
    public double getY() { return Config.ODOMETRIE_PAR_PINPOINT ? getYPinpoint() : y; }
    public double getCap() { return capPrec; }

    public double getXPinpoint() { return pinpoint.getPosX(MM); }
    public double getYPinpoint() { return pinpoint.getPosY(MM); }
    public double getXCalcul() { return x; }
    public double getYCalcul() { return y; }

    public String etat() { return String.valueOf(pinpoint.getDeviceStatus()); }
}
