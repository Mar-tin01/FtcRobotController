package org.firstinspires.ftc.teamcode.learn.java.nicolas;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class convoyeur {

    static final String NOM_MOTEUR = "convoyeur";  // nom dans la config : À ADAPTER
    static final boolean INVERSER = false;         // mettre true si le convoyeur tourne à l'envers
    static final double PUISSANCE = 1.0;           // pleine puissance

    private DcMotor moteur;

    public void init(HardwareMap hdMap) {
        moteur = hdMap.get(DcMotor.class, NOM_MOTEUR);
        if (INVERSER) {
            moteur.setDirection(DcMotor.Direction.REVERSE);
        }
    }

    // avant = convoyeur à fond, arriere = sens inverse (pour dégager un bourrage)
    public void drive(boolean avant, boolean arriere) {
        double p = avant ? PUISSANCE : (arriere ? -PUISSANCE : 0.0);
        moteur.setPower(p);
    }
}