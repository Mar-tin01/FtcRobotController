package org.firstinspires.ftc.teamcode.learn.java.nicolas;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

// Intake : un seul moteur (les servos d'intake ont été retirés du robot).
public class intake {

    private DcMotor intakeMotor;

    public void init(HardwareMap hdMap) {
        intakeMotor = hdMap.get(DcMotor.class, "intake");
    }

    // powerServo n'est plus utilisé (gardé pour ne pas changer main.java)
    public void drive(double powerIntake, boolean powerServo) {
        intakeMotor.setPower(powerIntake);
    }
}
