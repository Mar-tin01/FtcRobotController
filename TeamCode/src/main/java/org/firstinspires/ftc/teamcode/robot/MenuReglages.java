package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.hardware.Gamepad;
import org.firstinspires.ftc.robotcore.external.Telemetry;

/*
 * MENU RÉGLAGES du copilote (manette 2).
 *  - pendant l'INIT : toujours actif
 *  - pendant le match : maintenir BACK (SHARE sur manette PS)
 *
 *  croix haut / bas    : choisir la ligne
 *  croix droite / gauche : augmenter / diminuer (ou lancer l'action)
 *
 * Chaque changement est SAUVEGARDÉ tout de suite sur le robot.
 */
public class MenuReglages {

    private interface Ligne {
        String texte();
        void changer(int sens); // +1 ou -1
    }

    private final Tourelle tourelle;
    private final Ligne[] lignes;
    private int choix = 0;
    private String message = "";

    private final Bouton haut = new Bouton();
    private final Bouton bas = new Bouton();
    private final Bouton droite = new Bouton();
    private final Bouton gauche = new Bouton();

    public MenuReglages(Tourelle tourelle) {
        this.tourelle = tourelle;
        lignes = new Ligne[]{
            Config.SHOOTER_MODE_RPM
                ? ligne("Shooter tr/min", () -> Reglages.shooterRpm, v -> Reglages.shooterRpm = v,
                        Config.SHOOTER_PAS_RPM, 0, Config.SHOOTER_RPM_MAX, "%.0f")
                : ligne("Shooter puissance", () -> Reglages.shooterPuissance, v -> Reglages.shooterPuissance = v,
                        Config.SHOOTER_PAS_PUISSANCE, 0, 1, "%.2f"),
            new Ligne() {
                public String texte() {
                    return "Shooter 2 sens : " + (Reglages.shooter2Inverse ? "INVERSE" : "NORMAL") + " (croix = changer)";
                }
                public void changer(int sens) {
                    Reglages.shooter2Inverse = !Reglages.shooter2Inverse;
                    message = Reglages.sauver() ? "Sens shooter 2 change + sauvegarde" : "ERREUR sauvegarde";
                }
            },
            ligne("Tourelle limite +", () -> Reglages.tourelleMax, v -> Reglages.tourelleMax = v, 5, 0, 720, "%.0f deg"),
            ligne("Tourelle limite -", () -> Reglages.tourelleMin, v -> Reglages.tourelleMin = v, 5, -720, 0, "%.0f deg"),
            ligne("Tourelle vitesse", () -> Reglages.tourelleVitesse, v -> Reglages.tourelleVitesse = v, 0.05, 0, 1, "%.2f"),
            ligne("Base vitesse max", () -> Reglages.baseMax, v -> Reglages.baseMax = v, 0.05, 0, 1, "%.2f"),
            ligne("Intake vitesse max", () -> Reglages.intakeMax, v -> Reglages.intakeMax = v, 0.05, 0, 1, "%.2f"),
            ligne("Convoyeur vitesse max", () -> Reglages.convoyeurMax, v -> Reglages.convoyeurMax = v, 0.05, 0, 1, "%.2f"),
            action("Tourelle : zero ici (croix droite)", () -> {
                tourelle.zeroIci();
                message = "Zero tourelle fait";
            }),
            action("Tout remettre par defaut (croix droite)", () -> {
                Reglages.valeursParDefaut();
                message = Reglages.sauver() ? "Valeurs par defaut remises" : "ERREUR sauvegarde";
            }),
            // PID du shooter : en bas du menu (croix HAUT depuis la 1re ligne = accès direct)
            ligne("Shooter PID  F", () -> Reglages.shooterF, v -> Reglages.shooterF = v, 0.005, 0, 1, "%.3f"),
            ligne("Shooter PID  P", () -> Reglages.shooterP, v -> Reglages.shooterP = v, 0.05, 0, 10, "%.2f"),
            ligne("Shooter PID  I", () -> Reglages.shooterI, v -> Reglages.shooterI = v, 0.05, 0, 10, "%.2f"),
            ligne("Shooter PID  D", () -> Reglages.shooterD, v -> Reglages.shooterD = v, 0.005, 0, 1, "%.3f"),
        };
    }

    // Lit la manette 2 et affiche le menu
    public void update(Gamepad g, Telemetry t) {
        if (haut.appui(g.dpad_up)) choix = (choix + lignes.length - 1) % lignes.length;
        if (bas.appui(g.dpad_down)) choix = (choix + 1) % lignes.length;
        if (droite.appui(g.dpad_right)) lignes[choix].changer(+1);
        if (gauche.appui(g.dpad_left)) lignes[choix].changer(-1);

        t.addLine("===== REGLAGES (copilote, croix) =====");
        for (int i = 0; i < lignes.length; i++) {
            t.addLine((i == choix ? ">> " : "   ") + lignes[i].texte());
        }
        if (!message.isEmpty()) t.addLine(message);
    }

    // Garde l'état des boutons à jour quand le menu est fermé (évite un faux appui à l'ouverture)
    public void ignorer(Gamepad g) {
        haut.appui(g.dpad_up);
        bas.appui(g.dpad_down);
        droite.appui(g.dpad_right);
        gauche.appui(g.dpad_left);
    }

    // ----- construction des lignes -----

    private interface Lire { double v(); }
    private interface Ecrire { void v(double x); }

    private Ligne ligne(String nom, Lire lire, Ecrire ecrire, double pas, double min, double max, String format) {
        return new Ligne() {
            public String texte() {
                return nom + " : " + String.format(format, lire.v());
            }
            public void changer(int sens) {
                double v = lire.v() + sens * pas;
                v = Math.round(v * 1000) / 1000.0; // évite 0.30000000004
                ecrire.v(Math.max(min, Math.min(max, v)));
                message = Reglages.sauver() ? "Sauvegarde OK" : "ERREUR sauvegarde";
            }
        };
    }

    private Ligne action(String nom, Runnable faire) {
        return new Ligne() {
            public String texte() { return nom; }
            public void changer(int sens) { if (sens > 0) faire.run(); }
        };
    }
}
