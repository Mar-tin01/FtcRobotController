package org.firstinspires.ftc.teamcode.learn.java.nicolas;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

public class shooter {

    static final double PUISSANCE_DEPART = 1.0;   // puissance des deux moteurs au démarrage
    static final double PALIER = 0.05;            // pas de réglage
    static final double PUISSANCE_INVERSE = 0.5;  // marche arrière (dégager un bourrage)

    private DcMotorEx moteur1;
    private DcMotorEx moteur2;
    private double puissance = PUISSANCE_DEPART;

    public void init(HardwareMap hdMap) {
        moteur1 = hdMap.get(DcMotorEx.class, "shooterPollen");
        moteur2 = hdMap.get(DcMotorEx.class, "tourelle"); // à renommer la semaine prochaine
        moteur2.setDirection(DcMotor.Direction.REVERSE);
    }

    // Monter la puissance d'un palier (maximum 1.0)
    public void augmenter() {
        puissance = Math.min(1.0, Math.round((puissance + PALIER) * 100) / 100.0);
    }

    // Baisser la puissance d'un palier (minimum 0.0)
    public void diminuer() {
        puissance = Math.max(0.0, Math.round((puissance - PALIER) * 100) / 100.0);
    }

    public double getPuissance() {
        return puissance;
    }

    // avant = tir, arriere = marche arrière
    public void drive(boolean avant, boolean arriere) {
        double p = avant ? puissance : (arriere ? -PUISSANCE_INVERSE : 0.0);
        moteur1.setPower(p);
        moteur2.setPower(p);
    }

    public double getRpm1() {
        return moteur1.getVelocity(AngleUnit.DEGREES) / 6;
    }

    public double getRpm2() {
        return moteur2.getVelocity(AngleUnit.DEGREES) / 6;
    }
}