package org.firstinspires.ftc.teamcode.Martin;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.learn.java.nicolas.TargetSelector;
import org.firstinspires.ftc.teamcode.learn.java.nicolas.TestLimeLight;
import org.firstinspires.ftc.teamcode.learn.java.nicolas.convoyeur;
import org.firstinspires.ftc.teamcode.learn.java.nicolas.intake;
import org.firstinspires.ftc.teamcode.learn.java.nicolas.shooter;
import org.firstinspires.ftc.teamcode.learn.java.nicolas.turret;

/*
 * TELEOP COMPLET = base de Martin + mécanismes de Nicolas (config de Nicolas).
 * Lancer "Complet Rouge" ou "Complet Bleu" selon l'alliance (choix des AprilTags suivis).
 *
 * COMMANDES
 *
 * Gamepad 1 (pilote)
 *   stick droit            : avancer / strafer
 *   stick gauche X         : tourner
 *   A (maintenu)           : mode précision (vitesse réduite)
 *   bumper droit           : convoyeur vers le shooter
 *   bumper gauche          : convoyeur en arrière (bourrage)
 *   croix droite (maintenu): servos d'intake
 *   Y                      : remet l'odométrie à zéro (X, Y)
 *
 * Gamepad 2 (copilote)
 *   gâchette droite        : intake avale (proportionnel)
 *   gâchette gauche        : intake rejette (proportionnel)
 *   bumper droit           : tir (shooter à la puissance réglée)
 *   bumper gauche          : shooter en arrière (bourrage)
 *   Y / X                  : puissance shooter +0.05 / -0.05
 *   stick gauche X         : tourelle à la main
 *   A (maintenu)           : force la tourelle en manuel (sinon elle suit le tag tout seule)
 *
 * CONFIG DU ROBOT (noms à avoir dans la Driver Station)
 *   moteurs : frontLeftMotor, frontRightMotor, backLeftMotor, backRightMotor,
 *             intake (+ encodeur de la tourelle branché sur son port),
 *             shooterPollen, tourelle (= 2e moteur du shooter), convoyeur
 *   servos  : servoLeftIntake, servoRightIntake, servoTourelle (rotation continue)
 *   capteurs: pinpoint (odométrie), limelight
 *
 * Si pinpoint ou limelight manquent, le TeleOp marche quand même (sans cette fonction).
 */
public abstract class TeleopPrincipal extends OpMode {

    private static final double VITESSE_PRECISION = 0.4;
    private static final double ZONE_MORTE_TOURELLE = 0.05;
    private static final double PUISSANCE_TOURELLE_MANUELLE = 0.4;

    // Défini par TeleopRouge / TeleopBleu
    protected boolean allianceRouge;

    // Base (Martin)
    private Batterie batterie;
    private Mecanum base;
    private Odometrie odo;          // null si pas de pinpoint
    private final FiltreJoystick fwFiltre = new FiltreJoystick();
    private final FiltreJoystick stfFiltre = new FiltreJoystick();
    private final FiltreJoystick rotFiltre = new FiltreJoystick();

    // Mécanismes (Nicolas)
    private final intake intake = new intake();
    private final shooter shooter = new shooter();
    private final turret turret = new turret();
    private final convoyeur convoyeur = new convoyeur();
    private TestLimeLight limelight; // null si pas de limelight

    private boolean boutonPlusPrecedent = false;
    private boolean boutonMoinsPrecedent = false;

    @Override
    public void init() {
        Hubs.activerBulkCaching(hardwareMap);

        batterie = new Batterie(hardwareMap);
        base = new Mecanum(hardwareMap, batterie);

        intake.init(hardwareMap);
        shooter.init(hardwareMap);
        turret.init(hardwareMap);   // la tourelle doit être CENTRÉE à l'init (angle 0)
        convoyeur.init(hardwareMap);

        try {
            odo = new Odometrie(hardwareMap); // robot immobile pendant l'init
        } catch (IllegalArgumentException e) {
            odo = null;
        }

        try {
            TestLimeLight ll = new TestLimeLight();
            ll.init(hardwareMap, new TargetSelector(allianceRouge));
            limelight = ll;
        } catch (IllegalArgumentException e) {
            limelight = null;
        }

        telemetry.addData("Alliance", allianceRouge ? "Rouge" : "Bleue");
        telemetry.addData("Odometrie", odo != null ? "OK" : "ABSENTE (pas de 'pinpoint')");
        telemetry.addData("Limelight", limelight != null ? "OK" : "ABSENTE (tourelle manuelle)");
        telemetry.addLine("Tourelle centree ? Robot immobile ? -> START");
        telemetry.update();
    }

    @Override
    public void loop() {
        // --- Base (pilote) ---
        double fw = fwFiltre.traiter(gamepad1.right_stick_y);
        double stf = stfFiltre.traiter(gamepad1.right_stick_x);
        double rot = rotFiltre.traiter(gamepad1.left_stick_x);

        base.setVitesseMax(gamepad1.a ? VITESSE_PRECISION : 1.0);
        base.drive(-fw, stf, rot);

        convoyeur.drive(gamepad1.right_bumper, gamepad1.left_bumper);

        // --- Intake (copilote pour le moteur, pilote pour les servos) ---
        intake.drive(gamepad2.right_trigger - gamepad2.left_trigger, gamepad1.dpad_right);

        // --- Shooter (copilote) : un appui = un palier ---
        if (gamepad2.y && !boutonPlusPrecedent) shooter.augmenter();
        if (gamepad2.x && !boutonMoinsPrecedent) shooter.diminuer();
        boutonPlusPrecedent = gamepad2.y;
        boutonMoinsPrecedent = gamepad2.x;

        shooter.drive(gamepad2.right_bumper, gamepad2.left_bumper);

        // --- Tourelle : auto si un tag de notre alliance est vu, sinon copilote ---
        if (limelight != null) limelight.update(telemetry);

        double stickTourelle = Math.abs(gamepad2.left_stick_x) > ZONE_MORTE_TOURELLE ? gamepad2.left_stick_x : 0.0;
        boolean tagVu = limelight != null && limelight.isTagDetecte();
        boolean manuel = gamepad2.a || !tagVu;

        if (manuel) {
            turret.drive(PUISSANCE_TOURELLE_MANUELLE * stickTourelle);
        } else {
            turret.driveAuto(limelight.getRotationAuto());
        }

        // --- Odométrie ---
        if (odo != null) {
            if (gamepad1.y) odo.resetPosition();
            odo.update();
        }

        // --- Télémétrie ---
        telemetry.addData("Alliance", allianceRouge ? "Rouge" : "Bleue");
        telemetry.addData("Mode precision", gamepad1.a);
        telemetry.addData("Batterie V", "%.2f", batterie.getVoltage());
        telemetry.addData("Shooter puissance", shooter.getPuissance());
        telemetry.addData("Shooter RPM 1 / 2", "%.0f / %.0f", shooter.getRpm1(), shooter.getRpm2());
        telemetry.addData("Tourelle", manuel ? "MANUELLE" : "AUTO (tag suivi)");
        telemetry.addData("Tourelle angle", "%.1f", turret.getAngle());
        telemetry.addData("Aligne sur le tag", limelight != null && limelight.isAligne());
        if (odo != null) {
            telemetry.addData("X / Y mm", "%.0f / %.0f", odo.getX(), odo.getY());
            telemetry.addData("Cap deg", "%.1f", Math.toDegrees(odo.getCap()));
        }
        telemetry.addData("Roues RPM FL FR BL BR", "%.0f %.0f %.0f %.0f",
                base.getRpmFL(), base.getRpmFR(), base.getRpmBL(), base.getRpmBR());
        telemetry.update();
    }

    @Override
    public void stop() {
        base.drive(0, 0, 0);
        shooter.drive(false, false);
        convoyeur.drive(false, false);
        intake.drive(0, false);
        turret.stop();
        if (limelight != null) limelight.stop();
    }
}
