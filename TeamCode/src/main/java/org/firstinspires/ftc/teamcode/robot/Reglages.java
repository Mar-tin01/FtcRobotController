package org.firstinspires.ftc.teamcode.robot;

import org.firstinspires.ftc.robotcore.internal.system.AppUtil;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;

/*
 * Réglages modifiables par le copilote et SAUVEGARDÉS sur le Control Hub
 * (fichier FIRST/reglages_robot.properties). Ils restent quand on relance le programme.
 * Valeurs par défaut : dans Config (marquées [MENU]).
 */
public final class Reglages {

    private Reglages() {}

    public static double baseMax;
    public static double intakeMax;
    public static double convoyeurMax;
    public static double shooterRpm;
    public static double shooterPuissance;
    public static double tourelleMax;
    public static double tourelleMin;
    public static double tourelleVitesse;
    public static boolean shooter2Inverse;
    public static double shooterP, shooterI, shooterD, shooterF;

    // Remplaçable pour les tests sur PC
    public static File fichier = null;

    private static boolean charge = false;

    static {
        valeursParDefaut();
    }

    public static void valeursParDefaut() {
        baseMax = Config.BASE_VITESSE_MAX;
        intakeMax = Config.INTAKE_VITESSE_MAX;
        convoyeurMax = Config.CONVOYEUR_VITESSE_MAX;
        shooterRpm = Config.SHOOTER_RPM;
        shooterPuissance = Config.SHOOTER_PUISSANCE;
        tourelleMax = Config.TOURELLE_ANGLE_MAX;
        tourelleMin = Config.TOURELLE_ANGLE_MIN;
        tourelleVitesse = Config.TOURELLE_VITESSE_MANUELLE;
        shooter2Inverse = Config.INVERSER_SHOOTER_2;
        shooterP = Config.SHOOTER_P;
        shooterI = Config.SHOOTER_I;
        shooterD = Config.SHOOTER_D;
        shooterF = Config.SHOOTER_F;
    }

    private static File fichier() {
        if (fichier == null) fichier = new File(AppUtil.FIRST_FOLDER, "reglages_robot.properties");
        return fichier;
    }

    // Charge une seule fois par lancement de l'appli (les valeurs restent en mémoire entre les OpModes)
    public static void charger() {
        if (charge) return;
        charge = true;
        File f = fichier();
        if (!f.exists()) return;
        Properties p = new Properties();
        try (InputStream in = new FileInputStream(f)) {
            p.load(in);
        } catch (Exception e) {
            return; // fichier illisible : on garde les valeurs par défaut
        }
        baseMax = lire(p, "baseMax", baseMax, 0, 1);
        intakeMax = lire(p, "intakeMax", intakeMax, 0, 1);
        convoyeurMax = lire(p, "convoyeurMax", convoyeurMax, 0, 1);
        shooterRpm = lire(p, "shooterRpm", shooterRpm, 0, Config.SHOOTER_RPM_MAX);
        shooterPuissance = lire(p, "shooterPuissance", shooterPuissance, 0, 1);
        tourelleMax = lire(p, "tourelleMax", tourelleMax, 0, 720);
        tourelleMin = lire(p, "tourelleMin", tourelleMin, -720, 0);
        tourelleVitesse = lire(p, "tourelleVitesse", tourelleVitesse, 0, 1);
        shooter2Inverse = Boolean.parseBoolean(p.getProperty("shooter2Inverse", String.valueOf(shooter2Inverse)));
        shooterP = lire(p, "shooterP", shooterP, 0, 10);
        shooterI = lire(p, "shooterI", shooterI, 0, 10);
        shooterD = lire(p, "shooterD", shooterD, 0, 1);
        shooterF = lire(p, "shooterF", shooterF, 0, 1);
    }

    public static boolean sauver() {
        Properties p = new Properties();
        p.setProperty("baseMax", String.valueOf(baseMax));
        p.setProperty("intakeMax", String.valueOf(intakeMax));
        p.setProperty("convoyeurMax", String.valueOf(convoyeurMax));
        p.setProperty("shooterRpm", String.valueOf(shooterRpm));
        p.setProperty("shooterPuissance", String.valueOf(shooterPuissance));
        p.setProperty("tourelleMax", String.valueOf(tourelleMax));
        p.setProperty("tourelleMin", String.valueOf(tourelleMin));
        p.setProperty("tourelleVitesse", String.valueOf(tourelleVitesse));
        p.setProperty("shooter2Inverse", String.valueOf(shooter2Inverse));
        p.setProperty("shooterP", String.valueOf(shooterP));
        p.setProperty("shooterI", String.valueOf(shooterI));
        p.setProperty("shooterD", String.valueOf(shooterD));
        p.setProperty("shooterF", String.valueOf(shooterF));
        try (OutputStream out = new FileOutputStream(fichier())) {
            p.store(out, "Reglages du robot (modifies par le copilote)");
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // Pour les tests : force un nouveau chargement
    public static void oublier() {
        charge = false;
        valeursParDefaut();
    }

    private static double lire(Properties p, String cle, double defaut, double min, double max) {
        try {
            double v = Double.parseDouble(p.getProperty(cle, String.valueOf(defaut)));
            if (Double.isNaN(v)) return defaut;
            return Math.max(min, Math.min(max, v));
        } catch (NumberFormatException e) {
            return defaut;
        }
    }
}
