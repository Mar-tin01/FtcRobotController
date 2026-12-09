package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

/*
 * Tourelle : un servo à rotation continue + un encodeur REV (branché sur le port du moteur intake).
 *
 * ZÉRO DE LA TOURELLE (angle 0 = tourelle centrée) :
 *  - fait automatiquement à l'init de l'AUTONOME (tourelle centrée à la pose du robot) ;
 *  - le TeleOp GARDE ce zéro (l'encodeur continue de compter entre les OpModes) ;
 *  - si aucun zéro n'a été fait depuis l'allumage de l'appli, le TeleOp le fait à son init ;
 *  - le copilote peut le refaire à tout moment : menu réglages -> "Tourelle : zero ici".
 * Limites d'angle : réglables par le copilote (menu) et sauvegardées.
 */
public class Tourelle {

    private static final double TICKS_PAR_DEGRE =
            Config.TOURELLE_TICKS_PAR_TOUR * Config.TOURELLE_RAPPORT / 360.0;

    // Reste vrai entre les OpModes tant que l'appli du Control Hub n'est pas relancée
    private static boolean zeroFait = false;

    private final CRServo servo;
    private final DcMotorEx encodeur;

    // Diagnostic (affiché en télémétrie)
    private double puissanceEnvoyee = 0;
    private String blocage = "";
    private double anglePrec = Double.NaN;
    private double indiceSens = 0; // < 0 : l'angle part à l'envers de la commande

    public Tourelle(HardwareMap hardwareMap, boolean forcerZero) {
        servo = Materiel.servoContinu(hardwareMap, Config.SERVO_TOURELLE);
        servo.setDirection(Config.INVERSER_SERVO_TOURELLE ? DcMotorSimple.Direction.REVERSE : DcMotorSimple.Direction.FORWARD);
        servo.setPower(0);
        encodeur = Materiel.moteur(hardwareMap, Config.ENCODEUR_TOURELLE);
        if (forcerZero || !zeroFait) zeroIci();
    }

    public static boolean zeroDejaFait() {
        return zeroFait;
    }

    // Position actuelle = angle 0
    public void zeroIci() {
        encodeur.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        encodeur.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        zeroFait = true;
    }

    // Angle en degrés (0 = centre)
    public double getAngle() {
        return Config.TOURELLE_SENS_ENCODEUR * encodeur.getCurrentPosition() / TICKS_PAR_DEGRE;
    }

    // Applique les limites (avec ralenti à l'approche) puis envoie au servo
    private void envoyer(double power) {
        double angle = getAngle();
        double max = Reglages.tourelleMax;
        double min = Reglages.tourelleMin;

        // Le sens de l'encodeur correspond-il au sens du servo ? (moyenne glissante)
        if (!Double.isNaN(anglePrec) && Math.abs(puissanceEnvoyee) >= 0.15) {
            double d = angle - anglePrec;
            if (Math.abs(d) > 0.05) indiceSens = 0.97 * indiceSens + 0.03 * Math.signum(d * puissanceEnvoyee);
        }
        anglePrec = angle;

        blocage = "";
        if (power > 0) {
            double reste = max - angle;
            if (reste <= 0) { power = 0; blocage = "BLOQUEE limite +"; }
            else if (reste < Config.TOURELLE_ZONE_RALENTI) power *= reste / Config.TOURELLE_ZONE_RALENTI;
        } else if (power < 0) {
            double reste = angle - min;
            if (reste <= 0) { power = 0; blocage = "BLOQUEE limite -"; }
            else if (reste < Config.TOURELLE_ZONE_RALENTI) power *= reste / Config.TOURELLE_ZONE_RALENTI;
        }

        // Puissance minimale pour que le servo démarre
        if (power != 0.0 && Math.abs(power) < Config.TOURELLE_PUISSANCE_MIN) {
            power = Math.copySign(Config.TOURELLE_PUISSANCE_MIN, power);
        }
        puissanceEnvoyee = Math.max(-1, Math.min(1, power));
        servo.setPower(puissanceEnvoyee);
    }

    // Texte de diagnostic pour la télémétrie
    public String diagnostic() {
        String t = String.format("servo %.2f", puissanceEnvoyee);
        if (!blocage.isEmpty()) t += "  " + blocage + " (menu : zero ici pour debloquer)";
        if (indiceSens < -0.5) t += "  SENS ENCODEUR INVERSE : mets TOURELLE_SENS_ENCODEUR = -1";
        return t;
    }

    // Copilote : stick -1..1, multiplié par la vitesse manuelle du menu
    public void manuel(double stick) {
        envoyer(stick * Reglages.tourelleVitesse);
    }

    // Suivi automatique (correction calculée par la Limelight)
    public void auto(double correction) {
        envoyer(Config.TOURELLE_SENS_AUTO * correction);
    }

    public void stop() {
        servo.setPower(0);
    }
}
