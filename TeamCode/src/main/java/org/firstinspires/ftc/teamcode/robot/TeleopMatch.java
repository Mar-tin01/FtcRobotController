package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

/*
 * TELEOP DU MATCH
 *
 * PILOTE (manette 1)
 *   stick droit              avancer / reculer / crabe
 *   stick gauche ← →         tourner
 *   A (maintenu)             mode précision (lent)
 *   gâchette droite          intake avale
 *   gâchette gauche          intake rejette
 *   bumper droit             convoyeur vers le shooter
 *   bumper gauche            convoyeur en arrière (bourrage)
 *
 * COPILOTE (manette 2)
 *   bumper droit (maintenu)  shooter en marche (les 2 manettes vibrent quand il est prêt)
 *   bumper gauche (maintenu) shooter en arrière (bourrage)
 *   Y                        shooter + 100 tr/min
 *   X                        shooter - 100 tr/min
 *   B                        shooter remis à 1800 tr/min
 *   stick gauche ← →         tourelle : poussé un peu = lent et précis, à fond = rapide
 *   croix ← →                tourelle d'un tout petit pas (réglage fin)
 *   (Y, X et B marchent aussi pendant l'INIT : on peut régler la vitesse avant le match)
 */
@TeleOp(name = "TeleOp Match", group = "Match")
public class TeleopMatch extends OpMode {

    private Robot robot;
    private final ElapsedTime chrono = new ElapsedTime();   // temps d'une boucle (pour la tourelle)
    private double avant = 0, droite = 0, rotation = 0;     // sticks du pilote, lissés
    private boolean etaitPret = false;

    @Override
    public void init() {
        robot = new Robot(hardwareMap);
    }

    @Override
    public void init_loop() {
        boutonsVitesseShooter();
        telemetry.addData("Version", Config.VERSION);
        afficherBatterie();
        telemetry.addData("Shooter", "%.0f tr/min (Y / X / B pour changer)", robot.shooter.consigne());
        telemetry.addLine("Pret : appuie sur START");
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

        // ===================== PILOTE =====================
        avant    = lisser(avant,    -courbe(gamepad1.right_stick_y, Config.COURBE));
        droite   = lisser(droite,    courbe(gamepad1.right_stick_x, Config.COURBE));
        rotation = lisser(rotation,  courbe(gamepad1.left_stick_x,  Config.COURBE));
        double vitesseMax = gamepad1.a ? Config.VITESSE_PRECISION : 1.0;
        robot.rouler(avant, droite, rotation, vitesseMax);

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

        // ===================== COPILOTE : TOURELLE =====================
        double decalage = courbe(gamepad2.left_stick_x, Config.TOURELLE_COURBE) * Config.TOURELLE_VITESSE * dt;
        if (gamepad2.dpadRightWasPressed()) decalage += Config.TOURELLE_PETIT_PAS;
        if (gamepad2.dpadLeftWasPressed())  decalage -= Config.TOURELLE_PETIT_PAS;
        robot.deplacerTourelle(decalage);

        // ===================== DRIVER STATION =====================
        String etatShooter = !gamepad2.right_bumper ? "arret" : (pret ? "PRET" : "monte en vitesse");
        telemetry.addData("Version", Config.VERSION);
        afficherBatterie();
        telemetry.addData("Shooter", "%.0f tr/min voulu  %s", robot.shooter.consigne(), etatShooter);
        telemetry.addData("Roues shooter", "%.0f / %.0f tr/min   puissance %.2f / %.2f",
                robot.shooter.rpm1(), robot.shooter.rpm2(), robot.shooter.puissance1(), robot.shooter.puissance2());
        telemetry.addData("Tourelle", "%.3f  (0.5 = milieu)", robot.positionTourelle());
        telemetry.addData("Pilotage", gamepad1.a ? "PRECISION" : "normal");
        telemetry.update();
    }

    @Override
    public void stop() {
        robot.toutArreter();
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
