package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

// TeleOp quand on est dans l'alliance BLEUE (la tourelle suit les tags bleus). Tout est dans TeleopMatch.
@TeleOp(name = "TeleOp BLEU", group = "Match")
public class TeleopBleu extends TeleopMatch {
    public TeleopBleu() {
        allianceRouge = false;
    }
}
