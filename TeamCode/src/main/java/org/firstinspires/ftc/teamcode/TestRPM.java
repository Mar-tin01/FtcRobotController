package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "Test RPM")
public class TestRPM extends LinearOpMode {

    @Override
    public void runOpMode() {
        DcMotorEx tourelle = hardwareMap.get(DcMotorEx.class, "tourelle");
        DcMotorEx intake   = hardwareMap.get(DcMotorEx.class, "intake");

        waitForStart();

        while (opModeIsActive()) {
            double puissance = 0;
            if (gamepad1.a) puissance = 1;
            else if (gamepad1.b) puissance = -1;

            tourelle.setPower(puissance);
            intake.setPower(puissance);

            telemetry.addData("Tourelle RPM", tourelle.getVelocity() * 60 / tourelle.getMotorType().getTicksPerRev());
            telemetry.addData("Intake RPM", intake.getVelocity() * 60 / intake.getMotorType().getTicksPerRev());
            telemetry.update();
        }
    }
}
