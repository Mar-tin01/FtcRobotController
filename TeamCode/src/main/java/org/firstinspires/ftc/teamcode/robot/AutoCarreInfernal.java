package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.util.ElapsedTime;

/*
 * CHALLENGE 5 : LE CARRÉ INFERNAL D'ADAM
 * 3 tours d'un couloir de 517 mm, sens horaire, en moins d'1 minute.
 * Le classement se fait d'abord sur le temps passé HORS du couloir -> précision avant vitesse.
 *
 * POSE DU ROBOT
 *  - sur le côté SUD, bord AVANT exactement sur la ligne de départ, avant vers l'OUEST
 *    (robot regardant le long du mur sud, le mur sud à sa GAUCHE)
 *  - centré dans le couloir (même écart côté mur et côté scotch)
 *  - Config.CARRE_ROBOT_LONGUEUR_MM = longueur avant-arrière réelle du robot
 *
 * TRAJET : le robot ne tourne JAMAIS sur lui-même (dans un couloir de 517 mm un robot
 * de 457 mm ne peut pas pivoter). Il garde le même cap et se déplace en crabe :
 * avant (ouest) -> droite (nord) -> arrière (est) -> gauche (sud) -> avant...
 * Aux coins il vise le coin suivant un peu avant (il coupe légèrement : le scotch est chanfreiné).
 *
 * Repère odométrie : départ = (0, 0), X = vers l'ouest (avant), Y = vers le sud (gauche).
 */
@Autonomous(name = "Auto Carre Infernal", group = "Match")
public class AutoCarreInfernal extends RobotAuto {

    private double[][] points;  // {x, y}
    private int index = 0;
    private int tour = 1;
    private boolean fini = false;
    private final ElapsedTime chrono = new ElapsedTime();
    private double tempsFinal = 0;

    // Mesure de précision : écart à la ligne centrale du couloir (hors coins)
    private double xMin, xMax, yMin, yMax;
    private double ecartMax = 0;
    private double tempsHorsMarge = 0;
    private double tempsPrec = 0;

    @Override
    public void init() {
        super.init();

        double c = Config.CARRE_COTE_MM;
        double h = c / 2;
        double ligne = Config.CARRE_ROBOT_LONGUEUR_MM / 2; // la ligne est devant le centre du robot

        double[] coinSO = {ligne + h, 0};
        double[] coinNO = {ligne + h, -c};
        double[] coinNE = {ligne - h, -c};
        double[] coinSE = {ligne - h, 0};
        xMin = ligne - h; xMax = ligne + h; yMin = -c; yMax = 0;

        int n = Config.CARRE_NB_TOURS;
        points = new double[n * 4 + 1][];
        for (int t = 0; t < n; t++) {
            points[t * 4] = coinSO;
            points[t * 4 + 1] = coinNO;
            points[t * 4 + 2] = coinNE;
            points[t * 4 + 3] = coinSE;
        }
        // Arrivée : le centre du robot dépasse la position de départ -> le bord avant a franchi la ligne
        points[n * 4] = new double[]{Config.CARRE_DEPASSEMENT_ARRIVEE_MM, 0};
    }

    @Override
    public void start() {
        chrono.reset();
    }

    @Override
    public void loop() {
        if (odo == null) {
            telemetry.addLine("PAS DE PINPOINT : arret");
            telemetry.update();
            return;
        }
        odo.update();

        if (!fini) {
            mesurerEcart();
            double[] p = points[index];
            boolean dernier = index == points.length - 1;
            double rayon = dernier ? 20 : Config.CARRE_RAYON_PASSAGE_MM;

            if (deplacement.passerPar(p[0], p[1], 0, Config.CARRE_VITESSE, rayon)) {
                if (dernier) {
                    base.stop();
                    fini = true;
                    tempsFinal = chrono.seconds();
                } else {
                    index++;
                    if (index % 4 == 0) tour++; // on vient de passer le coin sud-est
                }
            }
        } else {
            base.stop();
        }

        telemetry.addData("Tour", "%d / %d", Math.min(tour, Config.CARRE_NB_TOURS), Config.CARRE_NB_TOURS);
        telemetry.addData("Point", "%d / %d", index + 1, points.length);
        telemetry.addData("Chrono", "%.1f s %s", fini ? tempsFinal : chrono.seconds(), fini ? "(FINI)" : "");
        telemetry.addData("Ecart max couloir", "%.0f mm %s", ecartMax, ecartMax > Config.CARRE_MARGE_MM ? "<< TROP : baisse CARRE_VITESSE" : "OK");
        telemetry.addData("Temps hors marge", "%.2f s", tempsHorsMarge);
        telemetry.addData("X / Y / cap", "%.0f / %.0f / %.1f deg", odo.getX(), odo.getY(), Math.toDegrees(odo.getCap()));
        telemetry.addData("Ecart Pinpoint / calcul", "%.0f mm",
                Math.hypot(odo.getXPinpoint() - odo.getXCalcul(), odo.getYPinpoint() - odo.getYCalcul()));
        telemetry.update();
    }

    // Écart entre le centre du robot et la ligne centrale (le carré), en ignorant les
    // 400 mm autour de chaque coin (là on coupe exprès). Sert à régler CARRE_VITESSE.
    private void mesurerEcart() {
        double t = chrono.seconds();
        double dt = t - tempsPrec;
        tempsPrec = t;
        double x = odo.getX(), y = odo.getY();
        double zoneCoin = 400;
        boolean presCoin = (Math.abs(x - xMin) < zoneCoin || Math.abs(x - xMax) < zoneCoin)
                && (Math.abs(y - yMin) < zoneCoin || Math.abs(y - yMax) < zoneCoin);
        if (presCoin) return;
        double ecart;
        boolean dedans = x > xMin && x < xMax && y > yMin && y < yMax;
        if (dedans) {
            ecart = Math.min(Math.min(x - xMin, xMax - x), Math.min(y - yMin, yMax - y));
        } else {
            double dx = Math.max(Math.max(xMin - x, 0), x - xMax);
            double dy = Math.max(Math.max(yMin - y, 0), y - yMax);
            ecart = Math.hypot(dx, dy);
        }
        ecartMax = Math.max(ecartMax, ecart);
        if (ecart > Config.CARRE_MARGE_MM) tempsHorsMarge += dt;
    }
}
