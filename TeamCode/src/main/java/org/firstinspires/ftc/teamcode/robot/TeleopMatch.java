package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

/*
 * TELEOP DU MATCH. Sur la Driver Station : "TeleOp ROUGE" ou "TeleOp BLEU"
 * (l'alliance choisit les AprilTags que la tourelle suit).
 *
 * PILOTE (manette 1)
 *   stick droit              avancer / reculer / crabe
 *   stick gauche ← →         tourner
 *   A                        mode LENT ON / OFF (1 appui = lent, 1 appui = normal, la manette vibre)
 *                            En lent : pas de rotation, et AVANCER ou CRABE, jamais en biais.
 *   gâchette droite          intake avale
 *   gâchette gauche          intake rejette
 *   bumper droit             convoyeur vers le shooter
 *   bumper gauche            convoyeur en arrière (bourrage)
 *   B                        pilotage TERRAIN ON / OFF : le stick pousse toujours vers le même
 *                            côté du terrain, quelle que soit l'orientation du robot (Pinpoint)
 *   Y                        "devant = ici" pour le pilotage terrain + odométrie X / Y à 0
 *
 * COPILOTE (manette 2)
 *   bumper droit (maintenu)  shooter en marche (les 2 manettes vibrent quand il est prêt)
 *   bumper gauche (maintenu) shooter en arrière (bourrage)
 *   Y                        shooter + 100 tr/min
 *   X                        shooter - 100 tr/min
 *   B                        shooter remis à 1800 tr/min
 *   (Y, X et B marchent aussi pendant l'INIT : on peut régler la vitesse avant le match)
 *
 * TOURELLE
 *   Visée auto (ON au départ) : la tourelle suit toute seule le tag de notre alliance.
 *   stick gauche ← →         le copilote reprend la main (poussé un peu = lent et précis)
 *   croix ← →                tourelle d'un tout petit pas (réglage fin)
 *   A                        visée auto ON / OFF
 *
 * FLEUR (copilote)
 *   croix ↑ / croix ↓        position haute / basse
 *   stick droit ↑ ↓          à la main (pour trouver les positions : voir Config)
 */
public abstract class TeleopMatch extends OpMode {

    protected boolean allianceRouge;   // choisi par TeleopRouge / TeleopBleu

    private Robot robot;
    private Vision vision;
    private final ElapsedTime chrono = new ElapsedTime();   // temps d'une boucle (pour la tourelle)
    private double avant = 0, droite = 0, rotation = 0;     // sticks du pilote, lissés
    private boolean etaitPret = false;
    private boolean viseeAuto = true;
    private boolean pilotageTerrain = false;   // B pilote
    private boolean modeLent = false;          // A pilote
    private double capDevant = 0;              // Y pilote : le cap qui compte comme "devant"

    @Override
    public void init() {
        robot = new Robot(hardwareMap);
        vision = new Vision(hardwareMap, allianceRouge);
    }

    @Override
    public void init_loop() {
        robot.mettreAJourOdometrie();
        boutonsVitesseShooter();
        if (gamepad2.aWasPressed()) viseeAuto = !viseeAuto;
        telemetry.addData("Version", Config.VERSION);
        telemetry.addData("Alliance", allianceRouge ? "ROUGE" : "BLEUE");
        afficherBatterie();
        telemetry.addData("Shooter", "%.0f tr/min (Y / X / B pour changer)", robot.shooter.consigne());
        telemetry.addData("Limelight", vision.branchee() ? "OK" : "ABSENTE : la tourelle sera manuelle");
        telemetry.addData("Visee auto", viseeAuto ? "ON (A pour couper)" : "OFF (A pour la remettre)");
        telemetry.addData("Odometrie", robot.texteOdometrie());
        telemetry.addData("Fleur", robot.fleurBranchee() ? "OK (haute)" : "ABSENTE : verifie le nom 'fleur' dans la config");
        telemetry.addLine("Ne touche pas le robot pendant l'INIT. Pret : START");
        telemetry.update();
    }

    @Override
    public void start() {
        chrono.reset();
    }

    @Override
    public void loop() {
        double dt = Math.min(chrono.seconds(), 0.1);
        chrono.reset();
        robot.mettreAJourOdometrie();
        vision.mettreAJour();

        // ===================== PILOTE =====================
        avant    = lisser(avant,    -courbe(gamepad1.right_stick_y, Config.COURBE));
        droite   = lisser(droite,    courbe(gamepad1.right_stick_x, Config.COURBE));
        rotation = lisser(rotation,  courbe(gamepad1.left_stick_x,  Config.COURBE));
        // A : mode lent ON / OFF. Pas besoin de tenir A (le pouce droit est sur le stick droit).
        if (gamepad1.aWasPressed()) {
            modeLent = !modeLent;
            gamepad1.rumble(200);   // le pilote sent qu'il a changé de mode
        }
        double vitesseMax = modeLent ? Config.VITESSE_PRECISION : 1.0;

        // Mode lent : pas de rotation, et une seule direction à la fois : AVANCER ou CRABE,
        // celle où le stick droit est le plus poussé. Le robot ne part jamais en biais.
        double a = avant, d = droite, r = rotation;
        String direction = "";
        if (modeLent) {
            r = 0;
            if (Math.abs(a) >= Math.abs(d)) { d = 0; direction = (a != 0) ? " : AVANCE" : ""; }
            else                            { a = 0; direction = " : CRABE"; }
        }

        // B : pilotage terrain ON / OFF (il faut le Pinpoint). Y : "devant = ici" + X / Y à 0.
        if (gamepad1.bWasPressed() && robot.odometrieBranchee()) pilotageTerrain = !pilotageTerrain;
        if (gamepad1.yWasPressed()) {
            capDevant = robot.cap();
            robot.remettreXYaZero();
        }

        if (pilotageTerrain) {
            // Le stick est "vu du terrain" : on le tourne de l'angle du robot
            double angle = robot.cap() - capDevant;
            double avantRobot  = a * Math.cos(angle) - d * Math.sin(angle);
            double droiteRobot = d * Math.cos(angle) + a * Math.sin(angle);
            robot.rouler(avantRobot, droiteRobot, r, vitesseMax);
        } else {
            robot.rouler(a, d, r, vitesseMax);
        }

        robot.intake(gamepad1.right_trigger - gamepad1.left_trigger);

        if (gamepad1.right_bumper)     robot.convoyeur(1);
        else if (gamepad1.left_bumper) robot.convoyeur(-1);
        else                           robot.convoyeur(0);

        // ===================== COPILOTE : SHOOTER =====================
        boutonsVitesseShooter();

        if (gamepad2.right_bumper)     robot.shooter.tourner();
        else if (gamepad2.left_bumper) robot.shooter.reculer();
        else                           robot.shooter.arreter();

        // Les 2 manettes vibrent quand le shooter devient prêt
        boolean pret = robot.shooter.pret();
        if (pret && !etaitPret) {
            gamepad1.rumble(300);
            gamepad2.rumble(300);
        }
        etaitPret = pret;

        // ===================== TOURELLE =====================
        if (gamepad2.aWasPressed()) viseeAuto = !viseeAuto;

        // Le copilote : stick (doux au centre = précis) et petits pas à la croix
        double decalage = courbe(gamepad2.left_stick_x, Config.TOURELLE_COURBE) * Config.TOURELLE_VITESSE * dt;
        if (gamepad2.dpadRightWasPressed()) decalage += Config.TOURELLE_PETIT_PAS;
        if (gamepad2.dpadLeftWasPressed())  decalage -= Config.TOURELLE_PETIT_PAS;

        // Visée auto, seulement si le copilote ne touche à rien : la tourelle tourne vers le tag,
        // d'autant plus vite que le tag est loin du centre de l'image.
        String modeTourelle;
        if (decalage != 0)           modeTourelle = "MANUELLE (copilote)";
        else if (!viseeAuto)         modeTourelle = "MANUELLE (visee auto OFF : A pour la remettre)";
        else if (!vision.branchee()) modeTourelle = "MANUELLE (pas de Limelight)";
        else if (!vision.tagVu())    modeTourelle = "AUTO : pas de tag";
        else if (Math.abs(vision.tx()) <= Config.VISEE_ZONE_MORTE) {
            modeTourelle = String.format("AUTO : tag %d ALIGNE", vision.idTag());
        } else {
            double vitesse = Range.clip(Config.VISEE_SENS * Config.VISEE_GAIN * vision.tx(),
                    -Config.VISEE_VITESSE_MAX, Config.VISEE_VITESSE_MAX);
            decalage = vitesse * dt;
            modeTourelle = String.format("AUTO : tag %d a %.1f deg", vision.idTag(), vision.tx());
        }
        robot.deplacerTourelle(decalage);

        // ===================== COPILOTE : FLEUR =====================
        if (gamepad2.dpadUpWasPressed())   robot.fleurEn(Config.FLEUR_HAUT);
        if (gamepad2.dpadDownWasPressed()) robot.fleurEn(Config.FLEUR_BAS);
        // Stick droit ↑ ↓ : à la main (doux au centre, comme la tourelle)
        double stickFleur = courbe(-gamepad2.right_stick_y, Config.TOURELLE_COURBE);
        if (stickFleur != 0) robot.fleurEn(robot.positionFleur() + stickFleur * Config.FLEUR_VITESSE * dt);

        // ===================== DRIVER STATION =====================
        String etatShooter = !gamepad2.right_bumper ? "arret" : (pret ? "PRET" : "monte en vitesse");
        telemetry.addData("Version", Config.VERSION);
        afficherBatterie();
        telemetry.addData("Shooter", "%.0f tr/min voulu  %s", robot.shooter.consigne(), etatShooter);
        telemetry.addData("Roues shooter", "%.0f / %.0f tr/min   puissance %.2f / %.2f",
                robot.shooter.rpm1(), robot.shooter.rpm2(), robot.shooter.puissance1(), robot.shooter.puissance2());
        telemetry.addData("Tourelle", "%.3f  %s", robot.positionTourelle(), modeTourelle);
        telemetry.addData("Fleur", robot.fleurBranchee() ? String.format("%.2f  (croix haut / bas, stick droit = a la main)", robot.positionFleur())
                                                         : "ABSENTE : verifie le nom 'fleur' dans la config");
        telemetry.addData("Odometrie", robot.texteOdometrie());
        telemetry.addData("Pilotage", "%s%s", pilotageTerrain ? "TERRAIN (B pour revenir)" : "ROBOT",
                modeLent ? " + LENT" + direction + " (A pour revenir)" : "");
        telemetry.update();
    }

    @Override
    public void stop() {
        robot.toutArreter();
        vision.arreter();
    }

    // Y / X / B du copilote : vitesse du shooter
    private void boutonsVitesseShooter() {
        if (gamepad2.yWasPressed()) robot.shooter.plusVite();
        if (gamepad2.xWasPressed()) robot.shooter.moinsVite();
        if (gamepad2.bWasPressed()) robot.shooter.vitesseDeDepart();
    }

    private void afficherBatterie() {
        double v = robot.tension();
        telemetry.addData("Batterie", "%.2f V  %s", v, v < Config.ALERTE_BATTERIE ? "<< CHANGE LA BATTERIE" : "OK");
    }

    // Joystick : zone morte, puis courbe (doux au centre = précis, à fond = 1)
    private static double courbe(double x, double exposant) {
        if (Math.abs(x) < Config.ZONE_MORTE) return 0;
        double v = (Math.abs(x) - Config.ZONE_MORTE) / (1 - Config.ZONE_MORTE);
        return Math.copySign(Math.pow(v, exposant), x);
    }

    // Lissage : à chaque boucle on se rapproche de la valeur voulue (LISSAGE = 1 : pas de lissage)
    private static double lisser(double actuelle, double voulue) {
        return actuelle + (voulue - actuelle) * Config.LISSAGE;
    }
}
