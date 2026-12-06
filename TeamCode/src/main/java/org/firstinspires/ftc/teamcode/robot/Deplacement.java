package org.firstinspires.ftc.teamcode.robot;

/*
 * Déplacement autonome vers une cible (x mm, y mm, cap rad) par correcteur P.
 * - allerA(...)    : va au point et S'ARRÊTE dessus (renvoie true une fois arrivé)
 * - passerPar(...) : va vers le point SANS s'arrêter ; renvoie true dès qu'on est à
 *                    "rayon" mm du point (pour enchaîner le point suivant en gardant la vitesse)
 * Réglages dans Config (AUTO_...).
 */
public class Deplacement {

    private final Odometrie odo;
    private final Mecanum base;

    private double normePrec = 0;   // pour limiter l'accélération
    private long tempsPrec = 0;

    public Deplacement(Odometrie odo, Mecanum base) {
        this.odo = odo;
        this.base = base;
    }

    public boolean allerA(double cibleX, double cibleY, double cibleCap, double vitesseMax) {
        return piloter(cibleX, cibleY, cibleCap, vitesseMax, true, Config.AUTO_TOLERANCE_MM);
    }

    public boolean passerPar(double cibleX, double cibleY, double cibleCap, double vitesseMax, double rayon) {
        return piloter(cibleX, cibleY, cibleCap, vitesseMax, false, rayon);
    }

    private boolean piloter(double cibleX, double cibleY, double cibleCap, double vitesseMax,
                            boolean sArreter, double tolerance) {
        double cap = odo.getCap();

        // 1. Erreurs dans le repère terrain
        double ex = cibleX - odo.getX();
        double ey = cibleY - odo.getY();
        double ecap = normaliser(cibleCap - cap);
        double distance = Math.hypot(ex, ey);

        // 2. Arrivé ?
        if (distance < tolerance && (!sArreter || Math.abs(ecap) < Config.AUTO_TOLERANCE_CAP)) {
            if (sArreter) {
                base.stop();
                normePrec = 0;
            }
            return true;
        }

        // 3. Vitesse voulue : pleine vitesse loin, ralentit en approche si on doit s'arrêter
        double norme = sArreter ? Config.AUTO_KP * distance : vitesseMax;
        norme = Math.min(norme, vitesseMax);
        if (sArreter && distance >= tolerance) norme = Math.max(norme, Config.AUTO_PUISSANCE_MIN);

        // 4. Accélération limitée (évite que les roues patinent et que le robot dévie)
        long maintenant = System.nanoTime();
        double dt = tempsPrec == 0 ? 0.02 : Math.min(0.1, (maintenant - tempsPrec) / 1e9);
        tempsPrec = maintenant;
        norme = Math.min(norme, normePrec + Config.AUTO_ACCELERATION * dt);
        normePrec = norme;

        double forward = 0, strafe = 0;
        if (distance > 1e-6) {
            forward = norme * ex / distance;
            strafe = -norme * ey / distance; // strafe > 0 = droite = -Y
        }

        // 5. Cap
        double rot = -Config.AUTO_K_CAP * ecap; // rot > 0 = horaire, ecap > 0 = besoin d'anti-horaire
        rot = Math.max(-Config.AUTO_ROTATION_MAX, Math.min(Config.AUTO_ROTATION_MAX, rot));
        if (Math.abs(ecap) >= Config.AUTO_TOLERANCE_CAP && Math.abs(rot) < Config.AUTO_ROTATION_MIN) {
            rot = Math.copySign(Config.AUTO_ROTATION_MIN, rot);
        }

        base.driveField(forward, strafe, rot, cap);
        return false;
    }

    private static double normaliser(double a) {
        while (a > Math.PI) a -= 2 * Math.PI;
        while (a < -Math.PI) a += 2 * Math.PI;
        return a;
    }
}
