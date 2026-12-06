package org.firstinspires.ftc.teamcode.robot;

// Filtre d'un axe de joystick : zone morte -> courbe -> lissage (réglages dans Config).
public class FiltreJoystick {

    private double sortie = 0;

    public double deadzone(double valeur) {
        if (Math.abs(valeur) < Config.JOYSTICK_ZONE_MORTE) {
            return 0;
        }
        double v = (Math.abs(valeur) - Config.JOYSTICK_ZONE_MORTE) / (1 - Config.JOYSTICK_ZONE_MORTE);
        return Math.copySign(v, valeur);
    }

    public double courbe(double valeur) {
        double v = Math.pow(Math.abs(valeur), Config.JOYSTICK_COURBE);
        return Math.copySign(v, valeur);
    }

    public double lissage(double cible) {
        sortie = sortie + (cible - sortie) * Config.JOYSTICK_LISSAGE;
        return sortie;
    }

    public double traiter(double valeur) {
        double x = courbe(deadzone(valeur));
        return lissage(x);
    }
}
