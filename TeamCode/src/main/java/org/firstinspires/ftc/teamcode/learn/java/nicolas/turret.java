package org.firstinspires.ftc.teamcode.learn.java.nicolas;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

// Tourelle : un servo à rotation continue + un encodeur REV sur l'axe du servo.
// La tourelle doit être CENTRÉE quand on lance l'OpMode : c'est là que l'angle vaut 0.
public class turret {

    // Noms dans la config du robot
    static final String NOM_SERVO = "servoTourelle";
    static final String NOM_ENCODEUR = "encodeurTourelle";

    // Conversion encodeur -> angle de la tourelle
    static final double TICKS_PAR_TOUR_ENCODEUR = 8192;  // REV Through Bore en quadrature (à vérifier)
    static final double TOURS_ENCODEUR_PAR_TOUR_TOURELLE = 1.0; // rapport d'engrenage : À RÉGLER
    static final double TICKS_PAR_DEGRE =
            TICKS_PAR_TOUR_ENCODEUR * TOURS_ENCODEUR_PAR_TOUR_TOURELLE / 360.0;

    static final double SENS_ENCODEUR = 1.0;   // mettre -1.0 si l'angle baisse quand on tourne dans le sens +
    static final double SENS_AUTO = 1.0;       // mettre -1.0 si la tourelle s'éloigne du tag

    static final double ANGLE_MAX = 350.0;     // limite côté +
    static final double ANGLE_MIN = -350.0;    // limite côté -

    static final double PUISSANCE_MIN = 0.05;  // un servo continu ne démarre pas en dessous : À RÉGLER

    private CRServo servo;
    private DcMotor encodeur;

    public void init(HardwareMap hdMap) {
        servo = hdMap.get(CRServo.class, NOM_SERVO);
        encodeur = hdMap.get(DcMotor.class, NOM_ENCODEUR);
        encodeur.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER); // position actuelle = 0
        encodeur.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    // Angle actuel de la tourelle, en degrés (0 = position au démarrage)
    public double getAngle() {
        return SENS_ENCODEUR * encodeur.getCurrentPosition() / TICKS_PAR_DEGRE;
    }

    // Envoie la puissance au servo en bloquant tout mouvement qui dépasserait les limites
    private void setPowerLimite(double power) {
        double angle = getAngle();
        if (angle >= ANGLE_MAX && power > 0) {
            power = 0.0;
        }
        if (angle <= ANGLE_MIN && power < 0) {
            power = 0.0;
        }
        // Puissance minimale pour que le servo démarre
        if (power != 0.0 && Math.abs(power) < PUISSANCE_MIN) {
            power = Math.copySign(PUISSANCE_MIN, power);
        }
        servo.setPower(power);
    }

    // Commande manuelle (copilote)
    public void drive(double power) {
        setPowerLimite(power);
    }

    // Commande automatique (correction de la Limelight)
    public void driveAuto(double correction) {
        setPowerLimite(SENS_AUTO * correction);
    }

    public void stop() {
        servo.setPower(0.0);
    }
}