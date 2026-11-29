package org.firstinspires.ftc.teamcode.learn.java.nicolas;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

public class shooter {

    private DcMotorEx moteur1;
    private DcMotorEx moteur2;

    public void init(HardwareMap hdMap) {
        moteur1 = hdMap.get(DcMotorEx.class, "shooterPollen");
        moteur2 = hdMap.get(DcMotorEx.class, "tourelle"); // à renommer la semaine prochaine
        moteur2.setDirection(DcMotor.Direction.REVERSE);
    }

    // avant = tir, arriere = marche arrière
    public void drive(boolean avant, boolean arriere) {
        double p = avant ? 1.0 : (arriere ? -0.5 : 0.0);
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