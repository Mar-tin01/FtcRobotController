package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import java.util.Iterator;

// Lit la tension et compense la puissance de TOUS les moteurs (voir Config).
public class Batterie {

    // La tension varie lentement : inutile de la relire à chaque boucle
    private static final long PERIODE_LECTURE_MS = 200;

    private final VoltageSensor capteur; // null si introuvable
    private double tension;
    private long derniereLectureMs;

    public Batterie(HardwareMap hardwareMap) {
        Iterator<VoltageSensor> it = hardwareMap.voltageSensor.iterator();
        capteur = it.hasNext() ? it.next() : null;
        tension = lireCapteur();
        derniereLectureMs = System.currentTimeMillis();
    }

    private double lireCapteur() {
        if (capteur == null) return Config.TENSION_REFERENCE;
        double v = capteur.getVoltage();
        return v > 1 ? v : Config.TENSION_REFERENCE; // sécurité si lecture nulle
    }

    public double getVoltage() {
        long maintenant = System.currentTimeMillis();
        if (maintenant - derniereLectureMs >= PERIODE_LECTURE_MS) {
            tension = lireCapteur();
            derniereLectureMs = maintenant;
        }
        return tension;
    }

    // Coefficient à appliquer à une puissance (1 si compensation désactivée)
    public double coefficient() {
        if (!Config.COMPENSATION_BATTERIE) return 1.0;
        return Config.TENSION_REFERENCE / getVoltage();
    }

    // Puissance compensée et bornée à -1..1
    public double compenser(double puissance) {
        return Math.max(-1, Math.min(1, puissance * coefficient()));
    }
}
