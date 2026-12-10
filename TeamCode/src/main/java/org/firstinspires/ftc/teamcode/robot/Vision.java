package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import java.util.List;

/*
 * LIMELIGHT (code de Nicolas) : trouve l'AprilTag de NOTRE alliance le plus proche
 * du centre de l'image, et donne son écart horizontal en degrés (tx).
 * Si la Limelight n'est pas branchée : tagVu() est toujours faux, la tourelle reste manuelle.
 */
public class Vision {

    private Limelight3A limelight;          // null si absente
    private final boolean allianceRouge;

    private boolean tagVu = false;
    private double tx = 0;                  // écart horizontal du tag (degrés, > 0 = tag à droite)
    private int idTag = -1;

    public Vision(HardwareMap hardwareMap, boolean allianceRouge) {
        this.allianceRouge = allianceRouge;
        try {
            limelight = hardwareMap.get(Limelight3A.class, Config.LIMELIGHT);
            limelight.pipelineSwitch(0);
            limelight.start();
        } catch (Exception e) {
            limelight = null;
        }
    }

    // À appeler à chaque boucle
    public void mettreAJour() {
        tagVu = false;
        if (limelight == null) return;

        LLResult resultat = limelight.getLatestResult();
        if (resultat == null || !resultat.isValid() || resultat.getStaleness() > 100) return;   // image trop vieille
        List<LLResultTypes.FiducialResult> tags = resultat.getFiducialResults();
        if (tags == null) return;

        // Parmi les tags de notre alliance, on garde le plus proche du centre
        for (LLResultTypes.FiducialResult tag : tags) {
            if (!bonneAlliance(tag.getFiducialId())) continue;
            if (!tagVu || Math.abs(tag.getTargetXDegrees()) < Math.abs(tx)) {
                tagVu = true;
                tx = tag.getTargetXDegrees();
                idTag = tag.getFiducialId();
            }
        }
    }

    private boolean bonneAlliance(int id) {
        if (allianceRouge) return id >= Config.TAG_ROUGE_MIN && id <= Config.TAG_ROUGE_MAX;
        return id >= Config.TAG_BLEU_MIN && id <= Config.TAG_BLEU_MAX;
    }

    public boolean branchee() { return limelight != null; }
    public boolean tagVu()    { return tagVu; }
    public double tx()        { return tx; }
    public int idTag()        { return idTag; }

    public void arreter() {
        if (limelight != null) limelight.stop();
    }
}
