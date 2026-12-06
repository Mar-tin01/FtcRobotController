package org.firstinspires.ftc.teamcode.robot;

// Détecte l'APPUI sur un bouton (une seule fois, même si on reste appuyé).
public class Bouton {

    private boolean avant = false;

    public boolean appui(boolean maintenant) {
        boolean r = maintenant && !avant;
        avant = maintenant;
        return r;
    }
}
