package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

// AUTONOME DE TEST : un carré de 60 cm puis retour au départ.
// Sert à vérifier les signes et la précision de l'odométrie avant le carré infernal :
// à la fin, le robot doit être revenu sur sa position de départ (marque au sol).
@Autonomous(name = "Auto test 60 cm", group = "Test")
public class Autonome extends RobotAuto {

    private static final double[][] PARCOURS = {
            {600, 0}, {600, -600}, {0, -600}, {0, 0}
    };
    private int etape = 0;

    @Override
    public void loop() {
        if (odo == null) {
            telemetry.addLine("PAS DE PINPOINT : arret");
            telemetry.update();
            return;
        }
        odo.update();

        if (etape < PARCOURS.length) {
            double[] p = PARCOURS[etape];
            if (deplacement.allerA(p[0], p[1], 0, 0.4)) etape++;
        } else {
            base.stop();
        }

        telemetry.addData("Etape", "%d / %d", Math.min(etape + 1, PARCOURS.length), PARCOURS.length);
        telemetry.addData("Pinpoint X / Y", "%.0f / %.0f", odo.getXPinpoint(), odo.getYPinpoint());
        telemetry.addData("Calcul   X / Y", "%.0f / %.0f", odo.getXCalcul(), odo.getYCalcul());
        telemetry.addData("Cap", "%.1f deg", Math.toDegrees(odo.getCap()));
        telemetry.update();
    }
}
