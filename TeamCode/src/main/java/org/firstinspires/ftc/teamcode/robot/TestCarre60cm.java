package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/*
 * TEST AVANT LE CARRÉ : le même programme que "Auto Carre Infernal", mais en petit et lentement.
 * Un carré de 60 cm, 1 tour, à 40 % : il faut environ 1,2 m x 1,2 m de place.
 * Même pose qu'au Carré : le robot part en avant, puis va vers SA DROITE.
 * Sert à vérifier l'odométrie et l'autonome sans risquer de taper un mur.
 */
@Autonomous(name = "Test carre 60 cm", group = "Test")
public class TestCarre60cm extends AutoCarreInfernal {
    public TestCarre60cm() {
        cote = 600;
        nbTours = 1;
        vitesseMax = 0.4;
    }
}
