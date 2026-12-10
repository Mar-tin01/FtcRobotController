package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

// TeleOp quand on est dans l'alliance ROUGE (la tourelle suit les tags rouges). Tout est dans TeleopMatch.
@TeleOp(name = "TeleOp ROUGE", group = "Match")
public class TeleopRouge extends TeleopMatch {
    public TeleopRouge() {
        allianceRouge = true;
    }
}
