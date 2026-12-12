package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

/*
 * AUTONOME "Auto Points" : le robot va à des positions, l'une après l'autre.
 * Les positions et les réglages sont dans Config.java (AUTO_POSITIONS, AUTO_VITESSE...).
 *
 * POSE DU ROBOT : à l'endroit qui sera (0, 0), l'avant du robot vers les X positifs.
 * NE PAS TOUCHER LE ROBOT pendant l'INIT : l'odométrie se met à 0 et le gyroscope se calibre.
 *
 * Entre deux points, le robot va tout droit vers le point suivant et ralentit pour s'arrêter dessus.
 * Il garde la rotation demandée : avec une rotation de 0 partout, il ne tourne jamais.
 */
@Autonomous(name = "Auto Points", group = "Match")
public class AutoPoints extends OpMode {

    private Robot robot;
    private int index = 0;           // le point visé dans AUTO_POSITIONS
    private int tour = 1;
    private boolean fini = false;
    private double tempsFinal = 0;
    private double vitesse = 0;      // monte doucement (les roues ne patinent pas)
    private final ElapsedTime chrono = new ElapsedTime();
    private final ElapsedTime chronoBoucle = new ElapsedTime();

    @Override
    public void init() {
        robot = new Robot(hardwareMap);   // remet aussi l'odométrie à 0 : robot immobile !
    }

    @Override
    public void init_loop() {
        robot.mettreAJourOdometrie();
        telemetry.addData("Version", Config.VERSION);
        telemetry.addData("Trajet", "%d points, %d tour(s)", Config.AUTO_POSITIONS.length, Config.AUTO_NB_TOURS);
        telemetry.addData("Odometrie", robot.texteOdometrie());
        telemetry.addLine(robot.odometrieBranchee() ? "NE TOUCHE PAS LE ROBOT -> START"
                                                     : "!! SANS PINPOINT LE ROBOT NE BOUGERA PAS !!");
        telemetry.update();
    }

    @Override
    public void start() {
        chrono.reset();
        chronoBoucle.reset();
    }

    @Override
    public void loop() {
        robot.mettreAJourOdometrie();
        double dt = Math.min(chronoBoucle.seconds(), 0.1);
        chronoBoucle.reset();

        if (!robot.odometrieBranchee() || fini) {
            // Sans odométrie, le robot ne sait pas où il est : il ne bouge pas
            robot.rouler(0, 0, 0, 1);
        } else {
            double[] point = Config.AUTO_POSITIONS[index];
            if (allerVers(point[0], point[1], Math.toRadians(point[2]), dt)) {
                index++;                                     // point atteint : au suivant
                if (index == Config.AUTO_POSITIONS.length) {
                    index = 0;
                    tour++;
                    if (tour > Config.AUTO_NB_TOURS) {
                        fini = true;
                        tempsFinal = chrono.seconds();
                        robot.rouler(0, 0, 0, 1);
                    }
                }
            }
        }

        if (fini) {
            telemetry.addData("FINI", "en %.1f s", tempsFinal);
        } else {
            double[] point = Config.AUTO_POSITIONS[index];
            telemetry.addData("Vers le point", "%d / %d (tour %d) : X %.0f  Y %.0f  rotation %.0f",
                    index + 1, Config.AUTO_POSITIONS.length, tour, point[0], point[1], point[2]);
            telemetry.addData("Chrono", "%.1f s", chrono.seconds());
        }
        telemetry.addData("Odometrie", robot.texteOdometrie());
        telemetry.update();
    }

    @Override
    public void stop() {
        robot.toutArreter();
    }

    /*
     * Fait rouler le robot vers (cibleX, cibleY) en mm, et le tourne vers cibleCap (radians).
     * Renvoie true quand le point est atteint (position ET rotation).
     */
    private boolean allerVers(double cibleX, double cibleY, double cibleCap, double dt) {
        double ecartX = cibleX - robot.x();
        double ecartY = cibleY - robot.y();
        double distance = Math.hypot(ecartX, ecartY);
        double cap = robot.cap();
        double ecartCap = Math.atan2(Math.sin(cap - cibleCap), Math.cos(cap - cibleCap));   // entre -180 et 180 deg

        boolean surLePoint = distance < Config.AUTO_TOLERANCE_MM;
        if (surLePoint && Math.abs(ecartCap) < Config.CARRE_TOLERANCE_CAP) return true;

        // Vitesse : monte doucement, ralentit en approchant du point, 0 si on est déjà dessus
        double vitesseVoulue = Math.max(Config.AUTO_VITESSE * Math.min(distance / Config.AUTO_RALENTIR_MM, 1),
                                        Config.AUTO_VITESSE_MIN);
        vitesse = surLePoint ? 0 : Math.min(vitesse + Config.CARRE_ACCELERATION * dt, vitesseVoulue);

        // Direction du point, sur le TERRAIN
        double avantTerrain  = surLePoint ? 0 : vitesse * ecartX / distance;    // vers +X
        double droiteTerrain = surLePoint ? 0 : -vitesse * ecartY / distance;   // vers -Y (= la droite)

        // La même direction, vue par le ROBOT (s'il est tourné)
        double avant  = avantTerrain * Math.cos(cap) - droiteTerrain * Math.sin(cap);
        double droite = droiteTerrain * Math.cos(cap) + avantTerrain * Math.sin(cap);

        // Rotation : rejoindre la rotation demandée. rotation > 0 = tourne à droite.
        double rotation = Range.clip(Config.CARRE_K_CAP * ecartCap, -Config.CARRE_ROTATION_MAX, Config.CARRE_ROTATION_MAX);
        if (Math.abs(ecartCap) >= Config.CARRE_TOLERANCE_CAP && Math.abs(rotation) < Config.CARRE_ROTATION_MIN) {
            rotation = Math.copySign(Config.CARRE_ROTATION_MIN, rotation);
        }

        robot.rouler(avant, droite, rotation, 1.0);
        return false;
    }
}
