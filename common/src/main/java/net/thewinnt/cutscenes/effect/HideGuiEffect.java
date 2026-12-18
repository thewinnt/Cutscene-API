package net.thewinnt.cutscenes.effect;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.thewinnt.cutscenes.CutsceneType;
import net.thewinnt.cutscenes.mixin.HudAccessor;

public class HideGuiEffect extends CutsceneEffect<Void> {
    private boolean wasHidden;
    public HideGuiEffect(double startTime, double endTime, Void config) {
        super(startTime, endTime, config);
    }

    @Override
    public void onStart(ClientLevel level, CutsceneType cutscene) {
        wasHidden = Minecraft.getInstance().gui.hud.isHidden();
        ((HudAccessor) Minecraft.getInstance().gui.hud).setHidden(true);
    }

    @Override
    public void onFrame(double time, ClientLevel level, CutsceneType cutscene) {
        ((HudAccessor) Minecraft.getInstance().gui.hud).setHidden(true);
    }

    @Override
    public void onEnd(ClientLevel level, CutsceneType cutscene) {
        ((HudAccessor) Minecraft.getInstance().gui.hud).setHidden(wasHidden);
    }

    @Override
    public CutsceneEffectSerializer<Void> getSerializer() {
        return CutsceneEffectSerializer.HIDE_GUI;
    }
}
