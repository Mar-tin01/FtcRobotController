package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import java.util.List;

/*
 * Limelight (code de Nicolas) : trouve l'AprilTag de NOTRE alliance le plus proche du centre
 * et calcule la correction pour que la tourelle le suive.
 * Si la Limelight est absente, tout renvoie "pas de tag" et la tourelle reste manuelle.
 */
public class Vision {

    private final Limelight3A limelight; // null si absente
    private final boolean allianceRouge;

    private double rotationAuto = 0.0;
    private double meilleurTx = 0.0;
    private int meilleurID = -1;
    private boolean tagDetecte = false;
    private double dernierTx = 0.0;
    private long dernierTemps = 0;

    public Vision(HardwareMap hardwareMap, boolean allianceRouge) {
        this.allianceRouge = allianceRouge;
        Limelight3A ll = null;
        try {
            ll = hardwareMap.get(Limelight3A.class, Config.LIMELIGHT);
            ll.pipelineSwitch(0);
            ll.start();
        } catch (Exception e) {
            Materiel.noterManquant(Config.LIMELIGHT);
            ll = null;
        }
        limelight = ll;
    }

    public boolean presente() {
        return limelight != null;
    }

    // Un tag correspond-il à notre alliance ?
    public boolean bonTag(int id) {
        return allianceRouge
                ? id >= Config.TAG_ROUGE_MIN && id <= Config.TAG_ROUGE_MAX
                : id >= Config.TAG_BLEU_MIN && id <= Config.TAG_BLEU_MAX;
    }

    // À appeler à chaque boucle
    public void update() {
        rotationAuto = 0.0;
        tagDetecte = false;
        meilleurID = -1;
        if (limelight == null) return;

        LLResult result = limelight.getLatestResult();
        if (result == null || !result.isValid() || result.getStaleness() >= 100) return;

        LLResultTypes.FiducialResult meilleur = null;
        double meilleurEcart = Double.MAX_VALUE;
        List<LLResultTypes.FiducialResult> tags = result.getFiducialResults();
        if (tags != null) {
            for (LLResultTypes.FiducialResult tag : tags) {
                if (!bonTag(tag.getFiducialId())) continue;
                double ecart = Math.abs(tag.getTargetXDegrees());
                if (ecart < meilleurEcart) {
                    meilleurEcart = ecart;
                    meilleur = tag;
                }
            }
        }
        if (meilleur == null) return;

        meilleurTx = meilleur.getTargetXDegrees();
        meilleurID = meilleur.getFiducialId();
        tagDetecte = true;

        // Correction PD
        long maintenant = System.nanoTime();
        double dt = (maintenant - dernierTemps) / 1e9;
        double derivee = (dernierTemps != 0 && dt > 0 && dt < 0.2) ? (meilleurTx - dernierTx) / dt : 0.0;
        dernierTx = meilleurTx;
        dernierTemps = maintenant;

        if (Math.abs(meilleurTx) >= Config.VISION_ZONE_MORTE_DEG) {
            rotationAuto = Config.VISION_KP * meilleurTx + Config.VISION_KD * derivee;
            rotationAuto = Math.max(-Config.VISION_ROTATION_MAX, Math.min(Config.VISION_ROTATION_MAX, rotationAuto));
        }
    }

    public boolean tagVu()        { return tagDetecte; }
    public boolean aligne()       { return tagDetecte && Math.abs(meilleurTx) < Config.VISION_ZONE_MORTE_DEG; }
    public double rotationAuto()  { return rotationAuto; }
    public int idTag()            { return meilleurID; }

    public void stop() {
        if (limelight != null) limelight.stop();
    }
}
