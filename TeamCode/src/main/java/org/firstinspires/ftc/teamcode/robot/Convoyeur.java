package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

// Convoyeur : un moteur qui amène les balles de l'intake au shooter.
public class Convoyeur {

    private final DcMotorEx moteur;
    private final Batterie batterie;

    public Convoyeur(HardwareMap hardwareMap, Batterie batterie) {
        this.batterie = batterie;
        moteur = Materiel.moteur(hardwareMap, Config.MOTEUR_CONVOYEUR);
        moteur.setPower(0);
        moteur.setDirection(Config.INVERSER_CONVOYEUR ? DcMotor.Direction.REVERSE : DcMotor.Direction.FORWARD);
        moteur.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        moteur.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    // avant = vers le shooter, arriere = sens inverse (bourrage)
    public void drive(boolean avant, boolean arriere) {
        double p = 0;
        if (avant) p = Reglages.convoyeurMax;
        else if (arriere) p = -Config.CONVOYEUR_PUISSANCE_ARRIERE * Reglages.convoyeurMax;
        moteur.setPower(batterie.compenser(p));
    }

    public void stop() {
        moteur.setPower(0);
    }
}
