package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;

/*
 * TEST TOURELLE : trouve pourquoi la tourelle ne bouge pas.
 * Stick gauche (manette 1 OU 2) -> commande DIRECTE du servo, sans limites ni réglages.
 * Affiche comment le servo est déclaré dans la config de la Driver Station.
 */
@TeleOp(name = "Test tourelle", group = "Test")
public class TestTourelle extends OpMode {

    private CRServo crServo;   // si déclaré "Continuous Rotation Servo"
    private Servo servo;       // si déclaré "Servo" (position)
    private DcMotor encodeur;
    private String type;

    @Override
    public void init() {
        String nom = Config.SERVO_TOURELLE;
        try {
            crServo = hardwareMap.get(CRServo.class, nom);
            type = "Continuous Rotation Servo (OK)";
        } catch (Exception e) {
            try {
                servo = hardwareMap.get(Servo.class, nom);
                type = "SERVO NORMAL (position) -> dans la config DS, mets 'Continuous Rotation Servo'";
            } catch (Exception e2) {
                type = "ABSENT : aucun appareil nomme '" + nom + "' dans la config DS";
            }
        }
        try {
            encodeur = hardwareMap.get(DcMotor.class, Config.ENCODEUR_TOURELLE);
        } catch (Exception e) {
            encodeur = null;
        }
    }

    @Override
    public void init_loop() {
        afficher(0);
    }

    @Override
    public void loop() {
        double stick = gamepad2.left_stick_x;
        if (Math.abs(gamepad1.left_stick_x) > Math.abs(stick)) stick = gamepad1.left_stick_x;
        if (Math.abs(stick) < 0.05) stick = 0;

        if (crServo != null) crServo.setPower(stick);
        if (servo != null) servo.setPosition(0.5 + 0.5 * stick);
        afficher(stick);
    }

    private void afficher(double stick) {
        telemetry.addData("VERSION", Config.VERSION);
        telemetry.addData("Servo '" + Config.SERVO_TOURELLE + "'", type);
        telemetry.addData("Servos continus dans la config", hardwareMap.getAllNames(CRServo.class));
        telemetry.addData("Servos normaux dans la config", hardwareMap.getAllNames(Servo.class));
        telemetry.addData("Commande envoyee", "%.2f (stick gauche, manette 1 ou 2)", stick);
        telemetry.addData("Encodeur tourelle (port intake)", encodeur == null ? "ABSENT" : String.valueOf(encodeur.getCurrentPosition()));
        telemetry.addLine("Stick a fond : la tourelle doit tourner. Sinon : branchement / servo.");
        telemetry.update();
    }

    @Override
    public void stop() {
        if (crServo != null) crServo.setPower(0);
    }
}
