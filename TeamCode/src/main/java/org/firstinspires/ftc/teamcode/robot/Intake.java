package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

// Intake : un moteur qui attrape les balles et les envoie dans le convoyeur.
// /!\ Son port encodeur sert à l'encodeur de la TOURELLE : ne jamais faire de reset ici.
public class Intake {

    private final DcMotorEx moteur;
    private final Batterie batterie;

    public Intake(HardwareMap hardwareMap, Batterie batterie) {
        this.batterie = batterie;
        moteur = Materiel.moteur(hardwareMap, Config.MOTEUR_INTAKE);
        moteur.setPower(0);
        moteur.setDirection(Config.INVERSER_INTAKE ? DcMotor.Direction.REVERSE : DcMotor.Direction.FORWARD);
        moteur.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER); // garde le compteur de la tourelle
        moteur.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    // -1..1 : > 0 avale, < 0 rejette
    public void drive(double puissance) {
        double p = Math.max(-1, Math.min(1, puissance)) * Reglages.intakeMax;
        moteur.setPower(batterie.compenser(p));
    }

    public void stop() {
        moteur.setPower(0);
    }
}
