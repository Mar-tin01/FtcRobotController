package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

/*
 * LE ROBOT : tout le matériel + les actions de base.
 * Le TeleOp et l'autonome créent tous les deux un Robot : il est préparé pareil à chaque fois.
 */
public class Robot {

    // Base mecanum
    private final DcMotorEx avantGauche, avantDroit, arriereGauche, arriereDroit;
    // Pilote
    private final DcMotorEx moteurIntake, moteurConvoyeur;
    // Copilote
    public final Shooter shooter;
    private final CRServo servoTourelle;
    private double positionTourelle = Config.TOURELLE_DEPART;   // 0 = un bout, 0.5 = milieu, 1 = l'autre bout
    private Servo servoFleur;                                   // null si "fleur" n'est pas dans la config
    private double positionFleur = Config.FLEUR_HAUT;

    // Batterie
    private final VoltageSensor capteurBatterie;
    private double tension;
    private final ElapsedTime chronoBatterie = new ElapsedTime();

    // Odométrie : null si le Pinpoint n'est pas branché (le TeleOp marche quand même)
    private GoBildaPinpointDriver pinpoint;

    public Robot(HardwareMap hardwareMap) {
        // Les hubs envoient toutes leurs mesures d'un coup : la boucle va plus vite
        for (LynxModule hub : hardwareMap.getAll(LynxModule.class)) {
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.AUTO);
        }

        capteurBatterie = hardwareMap.voltageSensor.iterator().next();
        tension = capteurBatterie.getVoltage();

        avantGauche   = moteur(hardwareMap, Config.AVANT_GAUCHE,   Config.INVERSER_AVANT_GAUCHE);
        avantDroit    = moteur(hardwareMap, Config.AVANT_DROIT,    Config.INVERSER_AVANT_DROIT);
        arriereGauche = moteur(hardwareMap, Config.ARRIERE_GAUCHE, Config.INVERSER_ARRIERE_GAUCHE);
        arriereDroit  = moteur(hardwareMap, Config.ARRIERE_DROIT,  Config.INVERSER_ARRIERE_DROIT);
        // Roues : le hub utilise les encodeurs pour que les 4 roues tournent à la même vitesse
        avantGauche.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        avantDroit.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        arriereGauche.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        arriereDroit.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        moteurIntake    = moteur(hardwareMap, Config.INTAKE,    Config.INVERSER_INTAKE);
        moteurConvoyeur = moteur(hardwareMap, Config.CONVOYEUR, Config.INVERSER_CONVOYEUR);

        shooter = new Shooter(hardwareMap, this);

        // Le servo de la tourelle est un servo à POSITION, déclaré "Continuous Rotation Servo"
        // dans la config de la Driver Station. Il va au milieu dès l'INIT.
        servoTourelle = hardwareMap.get(CRServo.class, Config.SERVO_TOURELLE);
        servoTourelle.setDirection(Config.INVERSER_TOURELLE ? DcMotorSimple.Direction.REVERSE : DcMotorSimple.Direction.FORWARD);
        deplacerTourelle(0);

        // Fleur : servo à position, va en position haute dès l'INIT (robot replié au départ)
        try {
            servoFleur = hardwareMap.get(Servo.class, Config.FLEUR);
            servoFleur.setPosition(positionFleur);
        } catch (Exception e) {
            servoFleur = null;
        }

        // Odométrie : le Pinpoint calcule lui-même la position (1500 fois par seconde).
        // Position remise à 0 et gyroscope calibré : le robot doit être IMMOBILE pendant l'INIT.
        try {
            pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, Config.PINPOINT);
            pinpoint.setOffsets(Config.PINPOINT_OFFSET_X_MM, Config.PINPOINT_OFFSET_Y_MM, DistanceUnit.MM);
            pinpoint.setEncoderResolution(Config.PINPOINT_TICKS_PAR_MM * Config.ODOMETRIE_CORRECTION, DistanceUnit.MM);
            pinpoint.setEncoderDirections(
                    Config.PINPOINT_INVERSER_X ? GoBildaPinpointDriver.EncoderDirection.REVERSED : GoBildaPinpointDriver.EncoderDirection.FORWARD,
                    Config.PINPOINT_INVERSER_Y ? GoBildaPinpointDriver.EncoderDirection.REVERSED : GoBildaPinpointDriver.EncoderDirection.FORWARD);
            pinpoint.resetPosAndIMU();
        } catch (Exception e) {
            pinpoint = null;
        }
    }

    // Prépare un moteur toujours pareil : arrêté, dans le bon sens, avec frein.
    static DcMotorEx moteur(HardwareMap hardwareMap, String nom, boolean inverser) {
        DcMotorEx m = hardwareMap.get(DcMotorEx.class, nom);
        m.setPower(0);
        m.setDirection(inverser ? DcMotor.Direction.REVERSE : DcMotor.Direction.FORWARD);
        m.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        return m;
    }

    // ===================== BASE MECANUM =====================
    // avant > 0 = avance, droite > 0 = crabe à droite, rotation > 0 = tourne à droite.
    // vitesseMax : 1 = normal, 0.4 = mode précision.
    public void rouler(double avant, double droite, double rotation, double vitesseMax) {
        double ag = avant + droite + rotation;   // avant gauche
        double ad = avant - droite - rotation;   // avant droit
        double rg = avant - droite + rotation;   // arrière gauche
        double rd = avant + droite - rotation;   // arrière droit

        // Aucune roue ne dépasse 100 % : si une roue demande plus, on baisse les 4 pareil
        double plusGrand = Math.max(1, Math.max(Math.max(Math.abs(ag), Math.abs(ad)), Math.max(Math.abs(rg), Math.abs(rd))));
        double k = vitesseMax * Config.VITESSE_MAX_BASE / plusGrand;

        avantGauche.setPower(compenser(ag * k));
        avantDroit.setPower(compenser(ad * k));
        arriereGauche.setPower(compenser(rg * k));
        arriereDroit.setPower(compenser(rd * k));
    }

    // ===================== INTAKE ET CONVOYEUR =====================
    // puissance -1..1 : > 0 avale, < 0 rejette
    public void intake(double puissance) {
        moteurIntake.setPower(compenser(Range.clip(puissance, -1, 1) * Config.INTAKE_PUISSANCE));
    }

    // puissance -1..1 : > 0 vers le shooter, < 0 en arrière (bourrage)
    public void convoyeur(double puissance) {
        moteurConvoyeur.setPower(compenser(Range.clip(puissance, -1, 1) * Config.CONVOYEUR_PUISSANCE));
    }

    // ===================== TOURELLE =====================
    // Décale la tourelle (en part de la course : 0.01 = 1 %), puis envoie la position au servo.
    // Si on ne la décale pas, elle RESTE où elle est.
    public void deplacerTourelle(double decalage) {
        positionTourelle = Range.clip(positionTourelle + decalage, Config.TOURELLE_MIN, Config.TOURELLE_MAX);
        // Pour ce servo, "puissance" -1..1 = position 0..1
        servoTourelle.setPower(2 * positionTourelle - 1);
    }

    public double positionTourelle() {
        return positionTourelle;
    }

    // ===================== FLEUR =====================
    // Envoie la fleur à une position (entre 0 et 1)
    public void fleurEn(double position) {
        positionFleur = Range.clip(position, 0, 1);
        if (servoFleur != null) servoFleur.setPosition(positionFleur);
    }

    public double positionFleur() { return positionFleur; }
    public boolean fleurBranchee() { return servoFleur != null; }

    // ===================== ODOMÉTRIE =====================
    // À appeler au début de chaque boucle
    public void mettreAJourOdometrie() {
        if (pinpoint != null) pinpoint.update();
    }

    public boolean odometrieBranchee() { return pinpoint != null; }

    // X et Y remis à 0 là où est le robot (le cap ne change pas : on peut le faire en roulant)
    public void remettreXYaZero() {
        if (pinpoint != null) pinpoint.setPosition(new Pose2D(DistanceUnit.MM, 0, 0, AngleUnit.RADIANS, cap()));
    }
    public double x()   { return pinpoint == null ? 0 : pinpoint.getPosX(DistanceUnit.MM); }   // mm, vers l'avant
    public double y()   { return pinpoint == null ? 0 : pinpoint.getPosY(DistanceUnit.MM); }   // mm, vers la gauche
    public double cap() { return pinpoint == null ? 0 : pinpoint.getHeading(AngleUnit.RADIANS); } // > 0 = tourné à gauche
    public double vitesseX() { return pinpoint == null ? 0 : pinpoint.getVelX(DistanceUnit.MM); }  // mm/s
    public double vitesseY() { return pinpoint == null ? 0 : pinpoint.getVelY(DistanceUnit.MM); }  // mm/s

    // "X 1203 mm  Y -15 mm  cap 2.1 deg" pour la Driver Station
    public String texteOdometrie() {
        if (pinpoint == null) return "PINPOINT ABSENT (verifie le cable et le nom '" + Config.PINPOINT + "')";
        return String.format("X %.0f mm  Y %.0f mm  cap %.1f deg  (%s)",
                x(), y(), Math.toDegrees(cap()), pinpoint.getDeviceStatus());
    }

    // ===================== BATTERIE =====================
    // Relue toutes les 0,2 s seulement : la lecture prend du temps.
    public double tension() {
        if (chronoBatterie.seconds() > 0.2) {
            double v = capteurBatterie.getVoltage();
            if (v > 5) tension = v;   // ignore une lecture ratée
            chronoBatterie.reset();
        }
        return tension;
    }

    // Compensation batterie : avec 11 V on envoie un peu plus qu'avec 13 V. Résultat entre -1 et 1.
    public double compenser(double puissance) {
        return Range.clip(puissance * Config.TENSION_REFERENCE / tension(), -1, 1);
    }

    // ===================== TOUT ARRÊTER =====================
    public void toutArreter() {
        rouler(0, 0, 0, 1);
        intake(0);
        convoyeur(0);
        shooter.arreter();
    }
}
