package org.firstinspires.ftc.teamcode.learn.java.nicolas;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;

public abstract class main extends OpMode {

    protected boolean allianceRouge; // défini par mainRouge ou mainBleu

    BaseMecanum drive = new BaseMecanum();
    intake intake = new intake();
    shooter shooter = new shooter();
    TestLimeLight testLimeLight = new TestLimeLight();
    TargetSelector targetSelector;
    turret turret = new turret();
    convoyeur convoyeur = new convoyeur();

    double forward, strafe, rotation;
    double powerIntake;

    boolean boutonPlusPrecedent = false;   // pour un seul palier par appui
    boolean boutonMoinsPrecedent = false;

    @Override
    public void init() {
        drive.init(hardwareMap);
        intake.init(hardwareMap);
        shooter.init(hardwareMap);
        targetSelector = new TargetSelector(allianceRouge);
        testLimeLight.init(hardwareMap, targetSelector);
        turret.init(hardwareMap);
        convoyeur.init(hardwareMap);
    }

    @Override
    public void loop() {
        // Détection des AprilTags et calcul de la correction
        testLimeLight.update(telemetry);

        // --- Pilote (gamepad1) : base ---
        forward = -gamepad1.right_stick_y;
        strafe = gamepad1.right_stick_x;
        rotation = gamepad1.left_stick_x;
        drive.drive(forward, strafe, rotation);
        // Convoyeur (pilote) : bumper droit = à fond, bumper gauche = sens inverse
        convoyeur.drive(gamepad1.right_bumper, gamepad1.left_bumper);

        // --- Copilote (gamepad2) : intake, shooter, tourelle ---
        powerIntake = gamepad2.right_trigger - gamepad2.left_trigger;
        intake.drive(powerIntake, gamepad1.dpad_right);

        // Puissance du shooter : triangle = +0.05, carré = -0.05 (un appui = un palier)
        if (gamepad2.y && !boutonPlusPrecedent) {
            shooter.augmenter();
        }
        if (gamepad2.x && !boutonMoinsPrecedent) {
            shooter.diminuer();
        }
        boutonPlusPrecedent = gamepad2.y;
        boutonMoinsPrecedent = gamepad2.x;

        // Tir : bumper droit = tir, bumper gauche = marche arrière
        shooter.drive(gamepad2.right_bumper, gamepad2.left_bumper);

        // Joystick du copilote, avec une petite zone morte pour éviter les dérives
        double stickTourelle = Math.abs(gamepad2.left_stick_x) > 0.05 ? gamepad2.left_stick_x : 0.0;

        // Le copilote a la main s'il maintient la croix, ou si aucun tag n'est visible
        boolean controleCopilote = gamepad2.a || !testLimeLight.isTagDetecte();

        if (controleCopilote) {
            turret.drive(0.4 * stickTourelle);
        } else {
            turret.driveAuto(testLimeLight.getRotationAuto());
        }

        // --- Télémétrie ---
        telemetry.addData("Alliance", allianceRouge ? "Rouge" : "Bleue");
        telemetry.addData("Tourelle", controleCopilote ? "COPILOTE" : "AUTO (tag suivi)");
        telemetry.addData("Angle tourelle", turret.getAngle());
        telemetry.addData("Aligne", testLimeLight.isAligne());
        telemetry.addData("Puissance shooter", shooter.getPuissance());
        telemetry.addData("RPM moteur 1", shooter.getRpm1());
        telemetry.addData("RPM moteur 2", shooter.getRpm2());
        telemetry.update();
    }

    @Override
    public void stop() {
        turret.stop();
        testLimeLight.stop();
    }
}