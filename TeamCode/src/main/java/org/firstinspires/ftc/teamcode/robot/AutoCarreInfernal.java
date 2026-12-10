package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

/*
 * CHALLENGE 5 : LE CARRÉ INFERNAL
 * 3 tours d'un couloir de 517 mm, sens horaire, en moins d'1 minute.
 * Le classement se fait d'abord sur le temps passé HORS du couloir : la précision avant la vitesse.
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
 * Sur chaque côté il suit la ligne du milieu du couloir, et il freine avant chaque coin.
 *
 * Repère de l'odométrie : départ = (0, 0), X = vers l'avant du robot au départ (ouest),
 * Y = vers la gauche (sud).
 */
@Autonomous(name = "Auto Carre Infernal", group = "Match")
public class AutoCarreInfernal extends OpMode {

    // Le parcours (TestCarre60cm change ces 3 valeurs)
    protected double cote = Config.CARRE_COTE_MM;
    protected int nbTours = Config.CARRE_NB_TOURS;
    protected double vitesseMax = Config.CARRE_VITESSE;

    private Robot robot;
    private double[][] points;       // les points à suivre, {x, y} en mm
    private int index = 1;           // le point visé (le point 0 est le départ)
    private boolean fini = false;
    private double tempsFinal = 0;
    private double vitesse = 0;      // vitesse actuelle (accélération douce)
    private final ElapsedTime chronoCourse = new ElapsedTime();
    private final ElapsedTime chronoBoucle = new ElapsedTime();

    // Mesure de précision : plus grand écart entre le robot et la ligne du milieu du couloir
    private double xMin, xMax, yMin, yMax;
    private double ecartMax = 0;

    @Override
    public void init() {
        robot = new Robot(hardwareMap);   // remet aussi l'odométrie à 0 (robot immobile !)

        // Les 4 coins de la ligne du milieu du couloir.
        // Au départ, le centre du robot est à une demi-longueur de robot derrière la ligne.
        double ligne = Config.CARRE_ROBOT_LONGUEUR_MM / 2;
        xMin = ligne - cote / 2;
        xMax = ligne + cote / 2;
        yMin = -cote;
        yMax = 0;
        double[] coinSudOuest  = {xMax, 0};
        double[] coinNordOuest = {xMax, -cote};
        double[] coinNordEst   = {xMin, -cote};
        double[] coinSudEst    = {xMin, 0};

        // Le départ, 4 coins par tour, puis le point d'arrivée (un peu après la ligne de départ)
        points = new double[nbTours * 4 + 2][];
        points[0] = new double[]{0, 0};
        for (int tour = 0; tour < nbTours; tour++) {
            points[tour * 4 + 1] = coinSudOuest;
            points[tour * 4 + 2] = coinNordOuest;
            points[tour * 4 + 3] = coinNordEst;
            points[tour * 4 + 4] = coinSudEst;
        }
        points[nbTours * 4 + 1] = new double[]{Config.CARRE_DEPASSEMENT_ARRIVEE_MM, 0};
    }

    @Override
    public void init_loop() {
        robot.mettreAJourOdometrie();
        telemetry.addData("Version", Config.VERSION);
        double v = robot.tension();
        telemetry.addData("Batterie", "%.2f V  %s", v, v < Config.ALERTE_BATTERIE ? "<< CHANGE LA BATTERIE" : "OK");
        telemetry.addData("Odometrie", robot.texteOdometrie());
        telemetry.addLine(robot.odometrieBranchee() ? "NE TOUCHE PAS LE ROBOT -> START"
                                                     : "!! SANS PINPOINT LE ROBOT NE BOUGERA PAS !!");
        telemetry.update();
    }

    @Override
    public void start() {
        chronoCourse.reset();
        chronoBoucle.reset();
    }

    @Override
    public void loop() {
        robot.mettreAJourOdometrie();

        // Sans odométrie, le robot ne sait pas où il est : il ne bouge pas
        if (!robot.odometrieBranchee()) {
            robot.rouler(0, 0, 0, 1);
            telemetry.addLine("PINPOINT ABSENT : le robot ne bouge pas (verifie le cable)");
            telemetry.update();
            return;
        }

        if (!fini) {
            mesurerEcart();
            // On suit le côté qui va du point d'avant au point visé
            if (suivreCote(points[index - 1], points[index])) {
                index++;
                if (index == points.length) {
                    fini = true;
                    tempsFinal = chronoCourse.seconds();
                }
            }
        }
        if (fini) robot.rouler(0, 0, 0, 1);

        telemetry.addData("Tour", "%d / %d", Math.min((index - 1) / 4 + 1, nbTours), nbTours);
        telemetry.addData("Chrono", "%.1f s %s", fini ? tempsFinal : chronoCourse.seconds(), fini ? "(FINI)" : "");
        telemetry.addData("Ecart max", "%.0f mm  %s", ecartMax,
                ecartMax > Config.CARRE_MARGE_MM ? "<< TROP : baisse CARRE_VITESSE" : "OK");
        telemetry.addData("Odometrie", robot.texteOdometrie());
        telemetry.update();
    }

    @Override
    public void stop() {
        robot.toutArreter();
    }

    /*
     * Fait suivre au robot le côté du couloir qui va de "depart" à "arrivee", en gardant le cap 0.
     * Renvoie true quand il est arrivé (à moins de CARRE_RAYON_PASSAGE_MM).
     *  1. Il anticipe : il décide d'après l'endroit où son élan l'emmène dans 0.1 s
     *     (sinon il freine trop tard et l'élan l'envoie vers le mur).
     *  2. Vitesse : il accélère doucement, puis freine en approchant du coin.
     *  3. Direction : il vise un point de la ligne un peu devant lui.
     *     S'il s'écarte de la ligne, il y revient tout de suite.
     */
    private boolean suivreCote(double[] depart, double[] arrivee) {
        // 1. Où sera le robot dans CARRE_ANTICIPATION_S secondes
        double x = robot.x() + robot.vitesseX() * Config.CARRE_ANTICIPATION_S;
        double y = robot.y() + robot.vitesseY() * Config.CARRE_ANTICIPATION_S;

        // Le côté : sa longueur, sa direction (ux, uy), et ce que le robot en a déjà parcouru
        double longueur = Math.hypot(arrivee[0] - depart[0], arrivee[1] - depart[1]);
        double ux = (arrivee[0] - depart[0]) / longueur;
        double uy = (arrivee[1] - depart[1]) / longueur;
        double parcouru = (x - depart[0]) * ux + (y - depart[1]) * uy;
        double reste = longueur - parcouru;
        if (reste < Config.CARRE_RAYON_PASSAGE_MM) return true;

        // 2. Vitesse : monte doucement jusqu'à vitesseMax, et redescend à VITESSE_COIN avant le coin
        double dt = Math.min(chronoBoucle.seconds(), 0.1);
        chronoBoucle.reset();
        double avantFreinage = Range.clip((reste - Config.CARRE_RAYON_PASSAGE_MM) / Config.CARRE_FREINAGE_MM, 0, 1);
        double vitesseVoulue = Config.CARRE_VITESSE_COIN + (vitesseMax - Config.CARRE_VITESSE_COIN) * avantFreinage;
        vitesse = Math.min(vitesse + Config.CARRE_ACCELERATION * dt, vitesseVoulue);

        // 3. Le point visé : sur la ligne, CARRE_VISEE_MM devant le robot (sans dépasser l'arrivée)
        double s = Math.min(Math.max(parcouru, 0) + Config.CARRE_VISEE_MM, longueur);
        double ecartX = depart[0] + ux * s - x;
        double ecartY = depart[1] + uy * s - y;
        double distance = Math.max(Math.hypot(ecartX, ecartY), 1);

        // Direction du point visé, sur le TERRAIN
        double avantTerrain  = vitesse * ecartX / distance;    // vers +X
        double droiteTerrain = -vitesse * ecartY / distance;   // vers -Y (= la droite)

        // La même direction, vue par le ROBOT (s'il a un peu tourné)
        double cap = robot.cap();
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

    // Écart entre le centre du robot et la ligne du milieu du couloir (d'après l'odométrie).
    // Au-delà de CARRE_MARGE_MM (30 mm), le bord du robot sort du couloir.
    private void mesurerEcart() {
        double x = robot.x(), y = robot.y();
        double ecart;
        if (x > xMin && x < xMax && y > yMin && y < yMax) {
            // à l'intérieur du carré : distance au côté le plus proche
            ecart = Math.min(Math.min(x - xMin, xMax - x), Math.min(y - yMin, yMax - y));
        } else {
            // à l'extérieur : distance au carré
            double dx = Math.max(Math.max(xMin - x, 0), x - xMax);
            double dy = Math.max(Math.max(yMin - y, 0), y - yMax);
            ecart = Math.hypot(dx, dy);
        }
        ecartMax = Math.max(ecartMax, ecart);
    }
}
