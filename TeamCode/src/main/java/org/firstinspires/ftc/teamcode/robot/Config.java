package org.firstinspires.ftc.teamcode.robot;

/*
 * ============================================================================
 *  CONFIG DU ROBOT : TOUS LES PARAMÈTRES SONT ICI
 * ============================================================================
 *
 *  Deux sortes de valeurs :
 *
 *  1. Les valeurs marquées [MENU] sont des valeurs PAR DÉFAUT.
 *     Le copilote peut les changer pendant l'init ou le match (menu réglages)
 *     et elles sont SAUVEGARDÉES sur le robot : elles gardent leur valeur
 *     quand on relance le programme.
 *     -> Si tu changes une valeur [MENU] ici, elle ne s'appliquera qu'après
 *        "Tout remettre par défaut" dans le menu (sinon la valeur sauvegardée gagne).
 *
 *  2. Les autres valeurs ne changent qu'ici, dans le code.
 */
public final class Config {

    private Config() {}

    // ========================================================================
    //  VERSION : affichée en haut de la Driver Station.
    //  -> CHANGER À CHAQUE MODIF pour être sûr que le robot a le nouveau code.
    // ========================================================================
    public static final String VERSION = "v11 - 09/12 - PID shooter reglable";

    // ========================================================================
    //  NOMS DANS LA CONFIG DE LA DRIVER STATION (doivent être identiques)
    // ========================================================================
    public static final String MOTEUR_AVANT_GAUCHE   = "frontLeftMotor";
    public static final String MOTEUR_AVANT_DROIT    = "frontRightMotor";
    public static final String MOTEUR_ARRIERE_GAUCHE = "backLeftMotor";
    public static final String MOTEUR_ARRIERE_DROIT  = "backRightMotor";

    public static final String MOTEUR_INTAKE    = "intake";
    public static final String MOTEUR_CONVOYEUR = "convoyeur";
    public static final String MOTEUR_SHOOTER_1 = "shooterPollen";
    public static final String MOTEUR_SHOOTER_2 = "tourelle";   // 2e moteur du shooter (nom historique)

    public static final String SERVO_TOURELLE     = "servoTourelle"; // servo à rotation continue
    public static final String ENCODEUR_TOURELLE  = "intake";        // encodeur REV branché sur le port du moteur intake

    public static final String PINPOINT  = "pinpoint";
    public static final String LIMELIGHT = "limelight";

    // ========================================================================
    //  SENS DES MOTEURS (mettre l'inverse si un moteur tourne à l'envers)
    // ========================================================================
    public static final boolean INVERSER_AVANT_GAUCHE   = true;
    public static final boolean INVERSER_ARRIERE_GAUCHE = true;
    public static final boolean INVERSER_AVANT_DROIT    = false;
    public static final boolean INVERSER_ARRIERE_DROIT  = false;

    public static final boolean INVERSER_INTAKE    = false;
    public static final boolean INVERSER_CONVOYEUR = false;
    public static final boolean INVERSER_SHOOTER_1 = false;
    public static final boolean INVERSER_SHOOTER_2 = true;   // [MENU] les 2 roues doivent tourner en sens OPPOSÉ
                                                            // (le copilote peut l'inverser dans le menu sans recompiler)
    public static final boolean INVERSER_SERVO_TOURELLE = false;

    // ========================================================================
    //  BATTERIE : compensation sur TOUS les moteurs
    // ========================================================================
    // La puissance est multipliée par TENSION_REFERENCE / tension réelle :
    // le robot se comporte pareil avec une batterie pleine ou fatiguée.
    public static final boolean COMPENSATION_BATTERIE = true;
    public static final double  TENSION_REFERENCE = 12.0;   // plus bas = robot plus bridé
    public static final double  ALERTE_BATTERIE   = 11.5;   // en dessous à l'init : "change la batterie"

    // ========================================================================
    //  BRIDAGES (0 à 1)  [MENU]
    // ========================================================================
    public static final double BASE_VITESSE_MAX      = 1.0;
    public static final double INTAKE_VITESSE_MAX    = 1.0;
    public static final double CONVOYEUR_VITESSE_MAX = 1.0;

    // ========================================================================
    //  BASE / PILOTAGE
    // ========================================================================
    public static final double VITESSE_PRECISION = 0.4;  // mode précision (A maintenu)
    public static final double JOYSTICK_ZONE_MORTE = 0.05;
    public static final double JOYSTICK_COURBE = 4.0;    // 1 = linéaire, plus grand = plus doux au centre
    public static final double JOYSTICK_LISSAGE = 0.85;  // 1 = pas de lissage, plus petit = plus mou

    // ========================================================================
    //  SHOOTER
    // ========================================================================
    // true  = vitesse RÉGULÉE en tr/min (recommandé : tir identique quelle que soit la batterie)
    // false = puissance simple (si les encodeurs du shooter ne sont pas branchés)
    public static final boolean SHOOTER_MODE_RPM = true;

    // Moteurs : REV HD Hex (UltraPlanetary REV-41-1600) : 6000 tr/min à vide, 28 ticks/tour.
    // Les tr/min sont ceux du MOTEUR (la réduction ne change rien à la régulation).
    // Si la consigne est plus haute que ce que le moteur peut faire, il tourne à fond
    // et n'est jamais "prêt" : d'où un max sous les 6000.
    public static final double SHOOTER_TICKS_PAR_TOUR = 28;
    public static final double SHOOTER_RPM       = 1800;  // [MENU] vitesse de tir
    public static final double SHOOTER_PAS_RPM   = 100;   // un appui Y/X copilote
    public static final double SHOOTER_RPM_MAX   = 5000;  // marge pour la régulation (batterie vers 11,5 V)
    public static final double SHOOTER_PUISSANCE = 1.0;   // [MENU] utilisé si SHOOTER_MODE_RPM = false
    public static final double SHOOTER_PAS_PUISSANCE = 0.05;
    public static final double SHOOTER_TOLERANCE = 0.05;  // 5 % autour de la cible = "prêt" (vibration manettes)
    public static final double SHOOTER_PUISSANCE_ARRIERE = 0.5; // pour dégager un bourrage

    // ---- PID du shooter [MENU] (gains en "puissance pour 1000 tr/min") ----
    // COMMENT RÉGLER (shooter en marche, regarder "Shooter tr/min 1 / 2" et "puissance") :
    //  1. F d'abord (P = I = D = 0) : monte F jusqu'à ce que la vitesse arrive JUSTE sous la consigne.
    //     HD Hex 6000 tr/min à 12 V -> F ≈ 0.17.
    //  2. P : monte jusqu'à ce que la vitesse revienne vite après un tir. Si ça oscille -> baisse.
    //  3. I : petit, pour effacer l'écart qui reste. Si ça dépasse / pompe -> baisse.
    //  4. D : laisse 0, sauf si la vitesse "pompe" encore (essaie 0.01 à 0.05).
    public static final double SHOOTER_F = 0.17;   // puissance pour 1000 tr/min (à 12 V)
    public static final double SHOOTER_P = 0.5;    // puissance pour 1000 tr/min d'erreur
    public static final double SHOOTER_I = 0.3;    // puissance pour 1000 tr/min x s d'erreur
    public static final double SHOOTER_D = 0.0;    // puissance pour 1000 tr/min/s d'accélération
    public static final double SHOOTER_ZONE_INTEGRALE = 300; // tr/min : I ne travaille que si l'écart est plus petit
    public static final double SHOOTER_I_MAX = 0.2;          // I ne peut pas ajouter plus que ça de puissance
    public static final double SHOOTER_FREIN_MAX = 0.3;      // puissance de freinage max quand la roue va trop vite (0 = roue libre)

    // ========================================================================
    //  INTAKE / CONVOYEUR
    // ========================================================================
    public static final double CONVOYEUR_PUISSANCE_ARRIERE = 1.0;

    // ========================================================================
    //  TOURELLE
    // ========================================================================
    public static final double TOURELLE_ANGLE_MAX = 300;          // [MENU] degrés, côté +
    public static final double TOURELLE_ANGLE_MIN = -300;         // [MENU] degrés, côté -
    public static final double TOURELLE_VITESSE_MANUELLE = 0.4;   // [MENU] 0..1

    // Le servo de la tourelle est un servo à POSITION : 0 = un bout, 1 = l'autre bout, 0.5 = centre.
    // Réduire ces bornes si la tourelle force en butée (ex. 0.1 et 0.9).
    public static final double TOURELLE_POSITION_MIN = 0.0;
    public static final double TOURELLE_POSITION_MAX = 1.0;

    public static final double TOURELLE_TICKS_PAR_TOUR = 8192;   // REV Through Bore
    public static final double TOURELLE_RAPPORT = 1.0;            // tours d'encodeur par tour de tourelle
    public static final double TOURELLE_SENS_ENCODEUR = 1.0;      // -1 si l'angle baisse quand on tourne en +
    public static final double TOURELLE_SENS_AUTO = 1.0;          // -1 si la tourelle s'éloigne du tag
    public static final double TOURELLE_PUISSANCE_MIN = 0.05;     // en dessous le servo ne démarre pas
    public static final double TOURELLE_ZONE_RALENTI = 30;        // degrés avant la limite où on ralentit

    // Suivi automatique du tag (Limelight)
    public static final double VISION_KP = 0.008;
    public static final double VISION_KD = 0.0005;
    public static final double VISION_ROTATION_MAX = 0.15;
    public static final double VISION_ZONE_MORTE_DEG = 1.0;
    // AprilTags de chaque alliance
    public static final int TAG_ROUGE_MIN = 30, TAG_ROUGE_MAX = 37;
    public static final int TAG_BLEU_MIN  = 38, TAG_BLEU_MAX  = 45;

    // ========================================================================
    //  ODOMÉTRIE (Pinpoint)
    // ========================================================================
    public static final double PINPOINT_OFFSET_X_MM = 9.1;
    public static final double PINPOINT_OFFSET_Y_MM = -1.1;
    // true  = position calculée par le Pinpoint lui-même (1500 fois/s, plus précis)
    // false = position calculée par notre code (Odometrie.update, méthode de Martin)
    public static final boolean ODOMETRIE_PAR_PINPOINT = true;

    // ========================================================================
    //  DÉPLACEMENT AUTONOME
    // ========================================================================
    public static final double AUTO_KP = 0.006;           // puissance par mm d'erreur
    public static final double AUTO_K_CAP = 2.0;          // puissance par radian d'erreur de cap
    public static final double AUTO_ROTATION_MAX = 0.4;
    public static final double AUTO_ROTATION_MIN = 0.06;
    public static final double AUTO_PUISSANCE_MIN = 0.08; // vaincre les frottements près de la cible
    public static final double AUTO_ACCELERATION = 3.0;   // puissance gagnée par seconde (0 -> pleine vitesse en 0,33 s)
    public static final double AUTO_TOLERANCE_MM = 15;
    public static final double AUTO_TOLERANCE_CAP = Math.toRadians(2);

    // ========================================================================
    //  CHALLENGE 5 : CARRÉ INFERNAL (3 tours, sens horaire, 1 minute max)
    // ========================================================================
    public static final double CARRE_COTE_MM = 3141;          // côté de la ligne centrale
    public static final int    CARRE_NB_TOURS = 3;
    public static final double CARRE_ROBOT_LONGUEUR_MM = 457; // avant -> arrière du robot : À MESURER
    public static final double CARRE_VITESSE = 0.6;           // puissance max en ligne droite
    public static final double CARRE_RAYON_PASSAGE_MM = 100;  // on vise le coin suivant à cette distance du coin
    public static final double CARRE_DEPASSEMENT_ARRIVEE_MM = 120; // on franchit la ligne de ça puis stop
    public static final double CARRE_MARGE_MM = 30;           // (517 - 457) / 2 : écart max avant de sortir du couloir
}
