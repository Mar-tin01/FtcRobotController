package org.firstinspires.ftc.teamcode.robot;

/*
 * TOUS LES RÉGLAGES DU ROBOT SONT ICI. Pas besoin d'ouvrir les autres fichiers.
 * Après une modif : change VERSION, puis ▶ Run dans Android Studio.
 *
 * ========================= SI ÇA BUGUE : QUOI CHANGER =========================
 *  Erreur rouge avec un nom au lancement   -> ce nom manque dans la config de la Driver Station
 *                                             (ou l'appareil est débranché) : voir les NOMS plus bas
 *  "CHANGE LA BATTERIE"                    -> changer de batterie (moins de 11,5 V)
 *  Une roue de la base tourne à l'envers   -> INVERSER_AVANT_GAUCHE, INVERSER_AVANT_DROIT...
 *  Intake ou convoyeur à l'envers          -> INVERSER_INTAKE / INVERSER_CONVOYEUR
 *  Le tir part avec le bumper GAUCHE       -> INVERSER_SHOOTER_1 et INVERSER_SHOOTER_2 (les deux)
 *  Une roue du shooter affiche 0 tr/min    -> encodeur cassé : SHOOTER_MODE_RPM = false
 *  Le shooter n'est jamais "PRET"          -> baisser SHOOTER_RPM, ou SHOOTER_TOLERANCE = 0.08
 *  Garder une vitesse de tir               -> l'écrire dans SHOOTER_RPM (sinon elle repart de 1800)
 *  Tourelle : stick inversé                -> INVERSER_TOURELLE
 *  Tourelle pas droite à l'INIT            -> TOURELLE_DEPART (lire la ligne "Tourelle" quand elle est droite)
 *  Tourelle ou fleur qui grésille en bout  -> le servo force : reculer de 0.05 TOURELLE_MIN / TOURELLE_MAX
 *                                             ou FLEUR_HAUT / FLEUR_BAS
 *  "Fleur : ABSENTE"                       -> config de la Driver Station : type "Servo", nom "fleur"
 *  Fleur : le nombre change, rien ne bouge -> branchement : bon port, bon hub, fil noir côté "-"
 *  "PINPOINT ABSENT"                       -> câble ou nom "pinpoint" (l'auto ne bouge pas, le TeleOp marche)
 *  X ou Y de l'odométrie à l'envers        -> PINPOINT_INVERSER_X / PINPOINT_INVERSER_Y
 *  Distances fausses (3030 au lieu de 3000)-> ODOMETRIE_CORRECTION = 3030.0 / 3000.0
 *  Carré : "Ecart max TROP", sort du couloir -> baisser CARRE_VITESSE (0.5)
 *  Carré : dépasse les coins vers le mur   -> CARRE_ANTICIPATION_S = 0.15 (s'arrête avant les coins : 0.05)
 *  "Limelight : ABSENTE"                   -> normal, elle est débranchée : la tourelle est à la main
 *  Auto Points : changer le trajet         -> AUTO_POSITIONS (une ligne par point : X, Y, rotation)
 *  Auto Points : trop rapide / imprécis    -> baisser AUTO_VITESSE (ex. 0.3)
 */
public final class Config {

    // Affichée en haut de la Driver Station : prouve que le robot a bien le nouveau code.
    public static final String VERSION = "v20 - 12/12 - Auto Points";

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
    public static final String LIMELIGHT      = "limelight";
    public static final String FLEUR          = "fleur";          // type "Servo" (pas continu)

    // ===================== SENS DES MOTEURS (true = inversé) =====================
    public static final boolean INVERSER_AVANT_GAUCHE   = true;
    public static final boolean INVERSER_ARRIERE_GAUCHE = true;
    public static final boolean INVERSER_AVANT_DROIT    = false;
    public static final boolean INVERSER_ARRIERE_DROIT  = false;
    public static final boolean INVERSER_INTAKE         = false;
    public static final boolean INVERSER_CONVOYEUR      = false;
    // Shooter : bumper DROIT du copilote = tir (avec le PID). Si le tir part avec le bumper
    // GAUCHE, change les 2 lignes. Les 2 roues doivent toujours tourner en sens OPPOSÉ.
    public static final boolean INVERSER_SHOOTER_1      = true;    // vérifié au robot le 11/12
    public static final boolean INVERSER_SHOOTER_2      = true;
    // Tourelle : stick copilote à droite = tourelle vers la droite (vérifié au robot le 11/12)
    public static final boolean INVERSER_TOURELLE       = true;

    // ===================== BATTERIE =====================
    // Tous les moteurs reçoivent puissance x (12 / tension réelle) :
    // le robot va pareil avec une batterie pleine ou fatiguée.
    public static final double TENSION_REFERENCE = 12.0;
    public static final double ALERTE_BATTERIE   = 11.5;   // en dessous : "CHANGE LA BATTERIE"

    // ===================== PILOTE =====================
    public static final double VITESSE_MAX_BASE  = 1.0;    // TOUT le robot : 1 = 100 %, 0.5 = moitié moins vite
    // Mode LENT (A du pilote : 1 appui = lent, 1 appui = normal) : 0.1 = 10 % de la vitesse.
    // En lent : pas de rotation, et AVANCER ou CRABE (jamais en biais).
    // Plus petit = encore plus doux (ex. 0.07). Si le robot ne bouge plus du tout en lent : remonte.
    public static final double VITESSE_PRECISION = 0.1;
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
    // SECOURS : si une roue affiche 0 tr/min alors qu'elle tourne, son encodeur est débranché ou cassé
    // et le PID l'envoie à fond. Mets false : puissance calculée (F seulement), sans mesurer la vitesse.
    public static final boolean SHOOTER_MODE_RPM = true;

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
    public static final double TOURELLE_DEPART = 0.5;      // position à l'INIT : doit regarder droit devant
    public static final double TOURELLE_MIN = 0.0;         // butées : mets 0.1 et 0.9 si elle force en bout
    public static final double TOURELLE_MAX = 1.0;

    // ===================== FLEUR (servo qui récupère les fleurs) =====================
    // Positions entre 0 et 1 (0 = un bout de la course du servo, 1 = l'autre bout).
    // Pour les trouver : copilote stick droit ↑ ↓, lire "Fleur : 0,62" sur la Driver Station,
    // et recopier ici. Si le servo grésille, il force contre une butée : reviens de 0.05.
    public static final double FLEUR_HAUT = 0.55;      // croix ↑ du copilote, et position à l'INIT (mesuré le 11/12)
    public static final double FLEUR_BAS  = 0.14;      // croix ↓ du copilote (mesuré le 11/12)
    public static final double FLEUR_VITESSE = 0.3;    // stick à fond : part de la course par seconde

    // ===================== VISÉE AUTO (Limelight, code de Nicolas) =====================
    // La tourelle suit toute seule l'AprilTag de NOTRE alliance (la Limelight est sur la tourelle).
    // Le copilote reprend la main dès qu'il touche le stick ou la croix. A = visée auto ON / OFF.
    public static final int TAG_ROUGE_MIN = 30, TAG_ROUGE_MAX = 37;   // numéros des tags : à vérifier
    public static final int TAG_BLEU_MIN  = 38, TAG_BLEU_MAX  = 45;   // avec ceux du terrain samedi
    public static final double VISEE_GAIN = 0.01;          // vitesse de la tourelle par degré d'écart au tag
    public static final double VISEE_VITESSE_MAX = 0.3;    // part de la course par seconde, au plus
    public static final double VISEE_ZONE_MORTE = 1.0;     // degrés : plus près que ça = "ALIGNE"
    public static final int    VISEE_SENS = 1;             // mets -1 si la tourelle s'éloigne du tag

    // ===================== ODOMÉTRIE (Pinpoint + 2 roues mortes) =====================
    // Repère : X = vers l'avant du robot au départ, Y = vers sa gauche, cap positif = tourné à gauche.
    // Tout est remis à 0 à l'INIT : NE PAS TOUCHER LE ROBOT pendant l'INIT.
    public static final double PINPOINT_OFFSET_X_MM = 9.1;
    public static final double PINPOINT_OFFSET_Y_MM = -1.1;
    // Pousse le robot à la main vers l'AVANT : X doit augmenter. Vers la GAUCHE : Y doit augmenter.
    // Sinon mets true pour la roue morte fautive.
    public static final boolean PINPOINT_INVERSER_X = false;
    public static final boolean PINPOINT_INVERSER_Y = false;
    public static final double PINPOINT_TICKS_PAR_MM = 19.89436789;   // roues goBILDA 4-bar (32 mm, 2000 ticks)
    // Réglage fin des distances : fais rouler le robot de 3 m (mètre ruban) et lis X.
    // Si X affiche 3030 au lieu de 3000 : mets 3030.0 / 3000.0 ici.
    public static final double ODOMETRIE_CORRECTION = 1.0;

    // ===================== AUTONOME "Auto Points" =====================
    // Le robot va à ces positions, l'une après l'autre : {X en mm, Y en mm, rotation en degrés}.
    // Départ = (0, 0, 0) : là où est le robot à l'INIT (ne pas le toucher pendant l'INIT).
    // X = vers l'avant du robot au départ. Y = vers sa GAUCHE (Y négatif = vers sa droite).
    // Rotation positive = tourné vers la gauche. Rotation 0 partout = il ne tourne jamais :
    // il avance, recule ou crabe. Ajoute, enlève ou change des lignes (virgule à la fin de chaque ligne).
    public static final double[][] AUTO_POSITIONS = {
            {2900,     0, 0},
            {2900, -2900, 0},
            {   0, -2900, 0},
            {   0,     0, 0},
    };
    public static final int    AUTO_NB_TOURS = 1;         // 3 = refait toute la liste 3 fois
    public static final double AUTO_VITESSE = 0.5;        // puissance max entre deux points
    public static final double AUTO_VITESSE_MIN = 0.08;   // puissance en arrivant sur un point
    public static final double AUTO_RALENTIR_MM = 300;    // commence à ralentir à 300 mm du point
    public static final double AUTO_TOLERANCE_MM = 25;    // point atteint à 25 mm près

    // ===================== AUTONOME : CARRÉ INFERNAL =====================
    public static final double CARRE_COTE_MM = 3141;          // côté de la ligne centrale du couloir
    public static final int    CARRE_NB_TOURS = 3;
    public static final double CARRE_ROBOT_LONGUEUR_MM = 457; // avant -> arrière du robot : À MESURER
    public static final double CARRE_MARGE_MM = 30;           // (couloir 517 - robot 457) / 2 de chaque côté
    public static final double CARRE_VITESSE = 0.6;           // puissance max en ligne droite
    public static final double CARRE_ACCELERATION = 3.0;      // puissance gagnée par seconde (pas de patinage)
    public static final double CARRE_FREINAGE_MM = 200;       // commence à freiner à 200 mm de chaque coin...
    public static final double CARRE_VITESSE_COIN = 0.12;     // ... pour arriver au coin à cette puissance
    public static final double CARRE_RAYON_PASSAGE_MM = 20;   // coin atteint à 20 mm près : côté suivant
    public static final double CARRE_VISEE_MM = 100;          // vise la ligne 100 mm devant lui (revient vite dessus)
    public static final double CARRE_ANTICIPATION_S = 0.1;    // décide d'après où il sera dans 0.1 s (son élan)
    public static final double CARRE_DEPASSEMENT_ARRIVEE_MM = 120; // on franchit la ligne de 120 mm puis stop
    public static final double CARRE_K_CAP = 2.0;             // correction du cap (le robot ne doit pas tourner)
    public static final double CARRE_ROTATION_MAX = 0.4;
    public static final double CARRE_ROTATION_MIN = 0.06;
    public static final double CARRE_TOLERANCE_CAP = Math.toRadians(2);

    private Config() {}
}
