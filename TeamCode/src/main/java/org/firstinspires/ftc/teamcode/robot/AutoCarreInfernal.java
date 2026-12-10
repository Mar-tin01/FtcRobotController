package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

/*
 * CHALLENGE : LE CARRÉ INFERNAL
 * 3 tours d'un couloir de 517 mm, sens horaire, en moins d'1 minute.
 *
 * POSE DU ROBOT
 *  - côté SUD, bord AVANT exactement sur la ligne de départ, avant du robot vers l'OUEST
 *    (le mur sud est à GAUCHE du robot)
 *  - centré dans le couloir
 *  - NE PAS TOUCHER LE ROBOT pendant l'INIT (le Pinpoint calibre son gyroscope)
 *
 * TRAJET : le robot ne tourne JAMAIS sur lui-même (dans un couloir de 517 mm un robot de
 * 457 mm ne peut pas pivoter). Il garde le même cap et se déplace en crabe :
 * avant (ouest) -> droite (nord) -> arrière (est) -> gauche (sud) -> avant...
 * Il vise le coin suivant un peu avant d'arriver au coin (il coupe un peu, sans s'arrêter).
 *
 * Repère du Pinpoint : départ = (0, 0), X = vers l'avant du robot au départ (ouest),
 * Y = vers la gauche (sud), cap en radians, positif quand le robot tourne vers la gauche.
 */
@Autonomous(name = "Auto Carre Infernal", group = "Match")
public class AutoCarreInfernal extends OpMode {

    private Robot robot;
    private GoBildaPinpointDriver pinpoint;

    private double[][] points;       // les points à suivre, {x, y} en mm
    private int index = 0;           // le point visé
    private boolean fini = false;
    private double tempsFinal = 0;
    private double vitesse = 0;      // vitesse actuelle (accélération douce)
    private final ElapsedTime chronoCourse = new ElapsedTime();
    private final ElapsedTime chronoBoucle = new ElapsedTime();

    @Override
    public void init() {
        robot = new Robot(hardwareMap);

        // Pinpoint : position du robot. Remis à 0 ici (robot immobile !)
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, Config.PINPOINT);
        pinpoint.setOffsets(Config.PINPOINT_OFFSET_X_MM, Config.PINPOINT_OFFSET_Y_MM, DistanceUnit.MM);
        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.FORWARD);
        pinpoint.resetPosAndIMU();

        // Les 4 coins de la ligne centrale du couloir.
        // Au départ, le centre du robot est à une demi-longueur de robot derrière la ligne.
        double c = Config.CARRE_COTE_MM;
        double ligne = Config.CARRE_ROBOT_LONGUEUR_MM / 2;
        double[] coinSudOuest  = {ligne + c / 2, 0};
        double[] coinNordOuest = {ligne + c / 2, -c};
        double[] coinNordEst   = {ligne - c / 2, -c};
        double[] coinSudEst    = {ligne - c / 2, 0};

        // 4 coins par tour, puis le point d'arrivée (un peu après la ligne de départ)
        int n = Config.CARRE_NB_TOURS;
        points = new double[n * 4 + 1][];
        for (int tour = 0; tour < n; tour++) {
            points[tour * 4]     = coinSudOuest;
            points[tour * 4 + 1] = coinNordOuest;
            points[tour * 4 + 2] = coinNordEst;
            points[tour * 4 + 3] = coinSudEst;
        }
        points[n * 4] = new double[]{Config.CARRE_DEPASSEMENT_ARRIVEE_MM, 0};
    }

    @Override
    public void init_loop() {
        pinpoint.update();
        telemetry.addData("Version", Config.VERSION);
        double v = robot.tension();
        telemetry.addData("Batterie", "%.2f V  %s", v, v < Config.ALERTE_BATTERIE ? "<< CHANGE LA BATTERIE" : "OK");
        telemetry.addData("Pinpoint", pinpoint.getDeviceStatus());
        afficherPosition();
        telemetry.addLine("NE TOUCHE PAS LE ROBOT -> START");
        telemetry.update();
    }

    @Override
    public void start() {
        chronoCourse.reset();
        chronoBoucle.reset();
    }

    @Override
    public void loop() {
        pinpoint.update();

        if (!fini) {
            boolean dernierPoint = (index == points.length - 1);
            double rayon = dernierPoint ? 20 : Config.CARRE_RAYON_PASSAGE_MM;
            boolean arrive = allerVers(points[index][0], points[index][1], rayon);
            if (arrive && dernierPoint) {
                fini = true;
                tempsFinal = chronoCourse.seconds();
            } else if (arrive) {
                index++;
            }
        }
        if (fini) robot.rouler(0, 0, 0, 1);

        telemetry.addData("Tour", "%d / %d", Math.min(index / 4 + 1, Config.CARRE_NB_TOURS), Config.CARRE_NB_TOURS);
        telemetry.addData("Point", "%d / %d", index + 1, points.length);
        telemetry.addData("Chrono", "%.1f s %s", fini ? tempsFinal : chronoCourse.seconds(), fini ? "(FINI)" : "");
        afficherPosition();
        telemetry.update();
    }

    @Override
    public void stop() {
        robot.toutArreter();
    }

    /*
     * Fait rouler le robot vers le point (cibleX, cibleY) SANS s'arrêter, en gardant le cap 0.
     * Renvoie true quand le robot est à moins de "rayon" mm du point.
     */
    private boolean allerVers(double cibleX, double cibleY, double rayon) {
        double x = pinpoint.getPosX(DistanceUnit.MM);
        double y = pinpoint.getPosY(DistanceUnit.MM);
        double cap = pinpoint.getHeading(AngleUnit.RADIANS);

        double ecartX = cibleX - x;
        double ecartY = cibleY - y;
        double distance = Math.hypot(ecartX, ecartY);
        if (distance < rayon) return true;

        // Vitesse : monte doucement jusqu'à CARRE_VITESSE (les roues ne patinent pas)
        double dt = Math.min(chronoBoucle.seconds(), 0.1);
        chronoBoucle.reset();
        vitesse = Math.min(Config.CARRE_VITESSE, vitesse + Config.CARRE_ACCELERATION * dt);

        // Direction du point, sur le TERRAIN
        double avantTerrain  = vitesse * ecartX / distance;    // vers +X
        double droiteTerrain = -vitesse * ecartY / distance;   // vers -Y (= la droite)

        // La même direction, vue par le ROBOT (s'il a un peu tourné)
        double avant  = droiteTerrain * Math.sin(-cap) + avantTerrain * Math.cos(-cap);
        double droite = droiteTerrain * Math.cos(-cap) - avantTerrain * Math.sin(-cap);

        // Cap : le robot doit rester droit (cap 0). rotation > 0 = tourne à droite.
        double rotation = Range.clip(Config.CARRE_K_CAP * cap, -Config.CARRE_ROTATION_MAX, Config.CARRE_ROTATION_MAX);
        if (Math.abs(cap) >= Config.CARRE_TOLERANCE_CAP && Math.abs(rotation) < Config.CARRE_ROTATION_MIN) {
            rotation = Math.copySign(Config.CARRE_ROTATION_MIN, rotation);
        }

        robot.rouler(avant, droite, rotation, 1.0);
        return false;
    }

    private void afficherPosition() {
        telemetry.addData("X / Y / cap", "%.0f mm / %.0f mm / %.1f deg",
                pinpoint.getPosX(DistanceUnit.MM), pinpoint.getPosY(DistanceUnit.MM),
                pinpoint.getHeading(AngleUnit.DEGREES));
    }
}
