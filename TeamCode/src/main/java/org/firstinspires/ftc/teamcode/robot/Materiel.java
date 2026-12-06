package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/*
 * Récupère le matériel SANS faire planter le programme s'il manque quelque chose.
 * Un appareil absent est remplacé par un "faux" qui ne fait rien,
 * et son nom est ajouté à la liste "manquants" affichée à l'init.
 * Exemple : convoyeur débranché -> la base, l'intake et le shooter marchent quand même.
 */
public final class Materiel {

    private Materiel() {}

    public static final List<String> manquants = new ArrayList<>();

    public static void reset() {
        manquants.clear();
    }

    public static DcMotorEx moteur(HardwareMap hw, String nom) {
        try {
            return hw.get(DcMotorEx.class, nom);
        } catch (Exception e) {
            noterManquant(nom);
            return faux(DcMotorEx.class);
        }
    }

    public static CRServo servoContinu(HardwareMap hw, String nom) {
        try {
            return hw.get(CRServo.class, nom);
        } catch (Exception e) {
            noterManquant(nom);
            return faux(CRServo.class);
        }
    }

    public static void noterManquant(String nom) {
        if (!manquants.contains(nom)) manquants.add(nom);
    }

    public static boolean toutEstLa() {
        return manquants.isEmpty();
    }

    @SuppressWarnings("unchecked")
    private static <T> T faux(Class<T> type) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (p, m, a) -> {
            Class<?> r = m.getReturnType();
            if (m.getName().equals("equals")) return p == a[0];
            if (m.getName().equals("hashCode")) return System.identityHashCode(p);
            if (m.getName().equals("toString")) return "absent";
            if (r == boolean.class) return false;
            if (r == double.class) return 0.0;
            if (r == float.class) return 0f;
            if (r == int.class) return 0;
            if (r == long.class) return 0L;
            if (r == String.class) return "absent";
            return null;
        });
    }
}
