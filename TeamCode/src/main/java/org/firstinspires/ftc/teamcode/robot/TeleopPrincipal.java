package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;

/*
 * TELEOP COMPLET. Lancer "Complet Rouge" ou "Complet Bleu" (choix des AprilTags suivis).
 *
 * PILOTE (manette 1)
 *   stick droit             : avancer / reculer / strafer
 *   stick gauche ← →        : tourner
 *   A (maintenu)            : mode précision (vitesse réduite)
 *   gâchette droite         : intake avale   (proportionnel)
 *   gâchette gauche         : intake rejette (proportionnel)
 *   bumper droit            : convoyeur -> shooter
 *   bumper gauche           : convoyeur en arrière (bourrage)
 *   B                       : pilotage terrain ON/OFF (le stick pousse toujours dans la même
 *                             direction du terrain, quelle que soit l'orientation du robot)
 *   Y                       : "devant = ici" pour le pilotage terrain + odométrie X/Y à 0
 *
 * COPILOTE (manette 2)
 *   bumper droit (maintenu) : shooter en marche (les 2 manettes vibrent quand il est prêt)
 *   bumper gauche           : shooter en arrière (bourrage)
 *   Y / X                   : vitesse du shooter + / - (sauvegardée)
 *   stick gauche ← →        : déplace la tourelle ; stick lâché = elle reste où elle est
 *   BACK / SHARE (maintenu) : MENU RÉGLAGES avec la croix (sauvegardé)
 *
 * INIT : le robot se prépare tout seul (moteurs, sens, freins, zéro tourelle, odométrie)
 * et affiche le matériel manquant + l'état de la batterie. Robot immobile pendant l'INIT.
 */
public abstract class TeleopPrincipal extends OpMode {

    // Défini par TeleopRouge / TeleopBleu
    protected boolean allianceRouge;

    private Batterie batterie;
    private Mecanum base;
    private Odometrie odo; // null si pas de Pinpoint
    private Intake intake;
    private Convoyeur convoyeur;
    private Shooter shooter;
    private Tourelle tourelle;
    private Vision vision;
    private MenuReglages menu;

    private final FiltreJoystick fwFiltre = new FiltreJoystick();
    private final FiltreJoystick stfFiltre = new FiltreJoystick();
    private final FiltreJoystick rotFiltre = new FiltreJoystick();

    private final Bouton boutonPlus = new Bouton();
    private final Bouton boutonMoins = new Bouton();
    private final Bouton boutonTerrain = new Bouton();
    private final Bouton boutonZero = new Bouton();

    private boolean pilotageTerrain = false;
    private double capZero = 0;
    private boolean etaitPret = false;

    @Override
    public void init() {
        Materiel.reset();
        Reglages.charger();
        Hubs.activerBulkCaching(hardwareMap);

        batterie = new Batterie(hardwareMap);
        base = new Mecanum(hardwareMap, batterie);
        intake = new Intake(hardwareMap, batterie);
        convoyeur = new Convoyeur(hardwareMap, batterie);
        shooter = new Shooter(hardwareMap, batterie);
        tourelle = new Tourelle(hardwareMap, false); // garde le zéro de l'autonome s'il existe
        vision = new Vision(hardwareMap, allianceRouge);
        odo = Odometrie.creer(hardwareMap, false);   // garde la position de l'autonome
        menu = new MenuReglages(tourelle);
        if (odo != null) capZero = odo.getCap();
    }

    @Override
    public void init_loop() {
        telemetry.addData("VERSION", Config.VERSION);
        telemetry.addData("Alliance", allianceRouge ? "ROUGE" : "BLEUE");
        double v = batterie.getVoltage();
        telemetry.addData("Batterie", "%.2f V %s", v, v < Config.ALERTE_BATTERIE ? "<< CHANGE LA BATTERIE" : "OK");
        telemetry.addData("Materiel", Materiel.toutEstLa() ? "tout est la" : "MANQUANT : " + Materiel.manquants);
        telemetry.addData("Tourelle angle", "%.1f deg  (tourne-la a la main : doit bouger)", tourelle.getAngle());
        menu.update(gamepad2, telemetry);
        telemetry.update();
    }

    @Override
    public void loop() {
        if (odo != null) odo.update();
        vision.update();

        // ===== PILOTE =====
        double fw = -fwFiltre.traiter(gamepad1.right_stick_y);
        double stf = stfFiltre.traiter(gamepad1.right_stick_x);
        double rot = rotFiltre.traiter(gamepad1.left_stick_x);

        if (boutonTerrain.appui(gamepad1.b) && odo != null) pilotageTerrain = !pilotageTerrain;
        if (boutonZero.appui(gamepad1.y) && odo != null) {
            capZero = odo.getCap();
            odo.resetPosition();
        }

        base.setVitesseMax(gamepad1.a ? Config.VITESSE_PRECISION : 1.0);
        if (pilotageTerrain && odo != null) {
            base.driveField(fw, stf, rot, odo.getCap() - capZero);
        } else {
            base.drive(fw, stf, rot);
        }

        intake.drive(gamepad1.right_trigger - gamepad1.left_trigger);
        convoyeur.drive(gamepad1.right_bumper, gamepad1.left_bumper);

        // ===== COPILOTE =====
        boolean menuOuvert = gamepad2.back;
        if (!menuOuvert) {
            if (boutonPlus.appui(gamepad2.y)) shooter.augmenter();
            if (boutonMoins.appui(gamepad2.x)) shooter.diminuer();
        }

        shooter.drive(gamepad2.right_bumper, gamepad2.left_bumper);

        // Vibration des 2 manettes quand le shooter devient prêt
        boolean pret = shooter.pret();
        if (pret && !etaitPret) {
            gamepad1.rumble(300);
            gamepad2.rumble(300);
        }
        etaitPret = pret;

        // TOURELLE : stick gauche du copilote déplace la tourelle ; stick lâché = elle RESTE là.
        // (servo à position : voir Tourelle.deplacer). Vitesse = "Tourelle vitesse" du menu.
        double cmdTourelle = Math.abs(gamepad2.left_stick_x) > Config.JOYSTICK_ZONE_MORTE ? gamepad2.left_stick_x : 0.0;
        tourelle.deplacer(cmdTourelle);
        boolean tourelleManuelle = true;

        // ===== TÉLÉMÉTRIE =====
        if (menuOuvert) {
            menu.update(gamepad2, telemetry);
        } else {
            menu.ignorer(gamepad2);
            telemetry.addData("VERSION", Config.VERSION);
            telemetry.addData("SHOOTER", "%s  %s", shooter.consigne(), pret ? "PRET" : "");
            telemetry.addData("Shooter tr/min 1 / 2", "%.0f / %.0f", shooter.getRpm1(), shooter.getRpm2());
            telemetry.addData("Shooter puissance 1 / 2", "%.2f / %.2f   (PID F %.3f P %.2f I %.2f D %.3f)",
                    shooter.getPuissance1(), shooter.getPuissance2(),
                    Reglages.shooterF, Reglages.shooterP, Reglages.shooterI, Reglages.shooterD);
            telemetry.addData("Tourelle", "%s  %.1f deg  [%.0f ; %.0f]",
                    tourelleManuelle ? "MANUELLE" : "AUTO", tourelle.getAngle(), Reglages.tourelleMin, Reglages.tourelleMax);
            telemetry.addData("Tourelle position", "%.2f  (0 = un bout, 0.5 = centre, 1 = l'autre bout)  stick %.2f", tourelle.getPosition(), cmdTourelle);
            telemetry.addData("Tag", vision.tagVu() ? ("id " + vision.idTag() + (vision.aligne() ? " ALIGNE" : "")) : "aucun");
            telemetry.addData("Pilotage", "%s%s", pilotageTerrain ? "TERRAIN" : "ROBOT", gamepad1.a ? " + PRECISION" : "");
            telemetry.addData("Batterie", "%.2f V", batterie.getVoltage());
            if (odo != null) {
                telemetry.addData("X / Y / cap", "%.0f mm / %.0f mm / %.1f deg",
                        odo.getX(), odo.getY(), Math.toDegrees(odo.getCap()));
            }
            if (!Materiel.toutEstLa()) telemetry.addData("MANQUANT", Materiel.manquants);
        }
        telemetry.update();
    }

    @Override
    public void stop() {
        base.stop();
        intake.stop();
        convoyeur.stop();
        shooter.stop();
        tourelle.stop();
        vision.stop();
    }
}
