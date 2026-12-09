package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;

/*
 * Base commune des autonomes : l'INIT prépare TOUT le robot de la même façon à chaque fois.
 *  - moteurs arrêtés, sens et freins remis (quel que soit l'OpMode d'avant)
 *  - zéro de la tourelle (tourelle centrée à la pose)
 *  - odométrie remise à 0 + calibration de l'IMU (ROBOT IMMOBILE pendant l'init)
 *  - affichage : matériel manquant, batterie
 */
public abstract class RobotAuto extends OpMode {

    protected Batterie batterie;
    protected Mecanum base;
    protected Odometrie odo; // null si pas de Pinpoint : l'autonome ne bouge pas
    protected Deplacement deplacement;
    protected Intake intake;
    protected Convoyeur convoyeur;
    protected Shooter shooter;
    protected Tourelle tourelle;

    @Override
    public void init() {
        Materiel.reset();
        Reglages.charger();
        Hubs.activerBulkCaching(hardwareMap);

        batterie = new Batterie(hardwareMap);
        base = new Mecanum(hardwareMap, batterie);
        intake = new Intake(hardwareMap, batterie);
        convoyeur = new Convoyeur(hardwareMap, batterie);
        shooter = new Shooter(hardwareMap, batterie);
        tourelle = new Tourelle(hardwareMap, true);
        odo = Odometrie.creer(hardwareMap, true);
        if (odo != null) deplacement = new Deplacement(odo, base);
    }

    @Override
    public void init_loop() {
        if (odo != null) odo.update();
        telemetry.addData("VERSION", Config.VERSION);
        double v = batterie.getVoltage();
        telemetry.addData("Batterie", "%.2f V %s", v, v < Config.ALERTE_BATTERIE ? "<< CHANGE LA BATTERIE" : "OK");
        telemetry.addData("Materiel", Materiel.toutEstLa() ? "tout est la" : "MANQUANT : " + Materiel.manquants);
        if (odo == null) {
            telemetry.addLine("!! PAS DE PINPOINT : l'autonome ne bougera pas !!");
        } else {
            telemetry.addData("Pinpoint", odo.etat());
            telemetry.addData("X / Y / cap", "%.0f / %.0f / %.1f deg", odo.getX(), odo.getY(), Math.toDegrees(odo.getCap()));
        }
        telemetry.addLine("Robot immobile, tourelle centree -> START");
        telemetry.update();
    }

    @Override
    public void stop() {
        base.stop();
        intake.stop();
        convoyeur.stop();
        shooter.stop();
        tourelle.stop();
    }
}
