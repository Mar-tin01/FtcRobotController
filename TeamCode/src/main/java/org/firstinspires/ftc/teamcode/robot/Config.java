package org.firstinspires.ftc.teamcode.robot;

/*
 * TOUS LES RÉGLAGES DU ROBOT SONT ICI.
 * Après une modif : change VERSION, puis ▶ Run dans Android Studio.
 */
public final class Config {

    // Affichée en haut de la Driver Station : prouve que le robot a bien le nouveau code.
    public static final String VERSION = "v12 - 10/12 - code simple";

    // ===================== NOMS DANS LA CONFIG DE LA DRIVER STATION =====================
    public static final String AVANT_GAUCHE   = "frontLeftMotor";
    public static final String AVANT_DROIT    = "frontRightMotor";
    public static final String ARRIERE_GAUCHE = "backLeftMotor";
    public static final String ARRIERE_DROIT  = "backRightMotor";
    public static final String INTAKE         = "intake";
    public static final String CONVOYEUR      = "convoyeur";
    public static final String SHOOTER_1      = "shooterPollen";
    public static final String SHOOTER_2      = "tourelle";       // 2e moteur du SHOOTER (vieux nom)
    public static final String SERVO_TOURELLE = "servoTourelle";
    public static final String PINPOINT       = "pinpoint";

    // ===================== SENS DES MOTEURS (true = inversé) =====================
    public static final boolean INVERSER_AVANT_GAUCHE   = true;
    public static final boolean INVERSER_ARRIERE_GAUCHE = true;
    public static final boolean INVERSER_AVANT_DROIT    = false;
    public static final boolean INVERSER_ARRIERE_DROIT  = false;
    public static final boolean INVERSER_INTAKE         = false;
    public static final boolean INVERSER_CONVOYEUR      = false;
    public static final boolean INVERSER_SHOOTER_1      = false;
    // Les 2 roues du shooter doivent tourner en sens OPPOSÉ.
    // Si elles tournent dans le même sens : mets true ici.
    public static final boolean INVERSER_SHOOTER_2      = false;
    public static final boolean INVERSER_TOURELLE       = false;

    // ===================== BATTERIE =====================
    // Tous les moteurs reçoivent puissance x (12 / tension réelle) :
    // le robot va pareil avec une batterie pleine ou fatiguée.
    public static final double TENSION_REFERENCE = 12.0;
    public static final double ALERTE_BATTERIE   = 11.5;   // en dessous : "CHANGE LA BATTERIE"

    // ===================== PILOTE =====================
    public static final double VITESSE_MAX_BASE  = 1.0;    // 1 = 100 %. Ex : 0.8 pour brider la base
    public static final double VITESSE_PRECISION = 0.4;    // A maintenu
    public static final double ZONE_MORTE = 0.05;          // joystick : en dessous, on considère 0
    public static final double COURBE     = 4.0;           // 1 = linéaire, plus grand = plus doux au centre
    public static final double LISSAGE    = 0.85;          // 1 = pas de lissage, plus petit = plus mou
    public static final double INTAKE_PUISSANCE    = 1.0;
    public static final double CONVOYEUR_PUISSANCE = 1.0;

    // ===================== SHOOTER =====================
    // Moteurs REV HD Hex : 6000 tr/min à vide, 28 ticks par tour.
    public static final double SHOOTER_TICKS_PAR_TOUR = 28;
    public static final double SHOOTER_RPM      = 1800;    // vitesse au démarrage (et bouton B du copilote)
    public static final double SHOOTER_PAS_RPM  = 100;     // un appui sur Y ou X du copilote
    public static final double SHOOTER_RPM_MAX  = 5000;
    public static final double SHOOTER_TOLERANCE = 0.05;   // à 5 % de la cible = "PRET" (les manettes vibrent)
    public static final double SHOOTER_PUISSANCE_ARRIERE = 0.5;  // pour dégager un bourrage

    // PID du shooter : gains en "puissance pour 1000 tr/min".
    // COMMENT RÉGLER (shooter en marche, regarder "Roues shooter" sur la Driver Station) :
    //  1. F : la vitesse doit arriver JUSTE sous la consigne avec P = I = 0. (HD Hex : F ≈ 0.17)
    //  2. P : plus grand = la vitesse revient plus vite après un tir. Si ça oscille : baisse.
    //  3. I : efface le petit écart qui reste. Si la vitesse dépasse puis revient : baisse.
    //  4. D : laisse 0.
    public static final double SHOOTER_F = 0.17;
    public static final double SHOOTER_P = 0.5;
    public static final double SHOOTER_I = 0.3;
    public static final double SHOOTER_D = 0.0;
    public static final double SHOOTER_ZONE_I = 300;       // tr/min : I ne travaille que plus près que ça
    public static final double SHOOTER_I_MAX  = 0.2;       // I n'ajoute jamais plus que ça de puissance
    public static final double SHOOTER_FREIN_MAX = 0.3;    // roue trop rapide : on freine avec au plus ça

    // ===================== TOURELLE =====================
    // Servo à POSITION : 0 = un bout, 0.5 = milieu, 1 = l'autre bout. Il va à la position et y RESTE.
    public static final double TOURELLE_VITESSE   = 0.4;   // stick à fond : part de la course par seconde
    public static final double TOURELLE_COURBE    = 3.0;   // stick poussé un peu = très lent = précis
    public static final double TOURELLE_PETIT_PAS = 0.005; // un appui sur la croix ← → (environ 1 à 2 degrés)
    public static final double TOURELLE_MIN = 0.0;         // butées : mets 0.1 et 0.9 si elle force en bout
    public static final double TOURELLE_MAX = 1.0;

    // ===================== AUTONOME : CARRÉ INFERNAL =====================
    public static final double PINPOINT_OFFSET_X_MM = 9.1;
    public static final double PINPOINT_OFFSET_Y_MM = -1.1;

    public static final double CARRE_COTE_MM = 3141;          // côté de la ligne centrale du couloir
    public static final int    CARRE_NB_TOURS = 3;
    public static final double CARRE_ROBOT_LONGUEUR_MM = 457; // avant -> arrière du robot : À MESURER
    public static final double CARRE_VITESSE = 0.6;           // puissance max en ligne droite
    public static final double CARRE_ACCELERATION = 3.0;      // puissance gagnée par seconde (pas de patinage)
    public static final double CARRE_RAYON_PASSAGE_MM = 100;  // on vise le coin suivant à 100 mm du coin
    public static final double CARRE_DEPASSEMENT_ARRIVEE_MM = 120; // on franchit la ligne de 120 mm puis stop
    public static final double CARRE_K_CAP = 2.0;             // correction du cap (le robot ne doit pas tourner)
    public static final double CARRE_ROTATION_MAX = 0.4;
    public static final double CARRE_ROTATION_MIN = 0.06;
    public static final double CARRE_TOLERANCE_CAP = Math.toRadians(2);

    private Config() {}
}
