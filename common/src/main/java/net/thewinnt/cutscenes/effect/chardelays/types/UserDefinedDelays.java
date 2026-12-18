package net.thewinnt.cutscenes.effect.chardelays.types;

import net.minecraft.network.FriendlyByteBuf;
import net.thewinnt.cutscenes.effect.chardelays.DelayProvider;
import net.thewinnt.cutscenes.effect.chardelays.DelayProviderSerializer;
import net.thewinnt.cutscenes.effect.chardelays.serializers.UserDelaySerializer;
import net.thewinnt.cutscenes.networking.CutsceneNetworkHandler;

import java.util.Map;

public record UserDefinedDelays(
    int activation,
    Map<Integer, Double> delaysSpecial,
    double fallbackSpecial,
    Map<Integer, Double> delaysDefault,
    double fallbackNormal
) implements DelayProvider {

    @Override
    public int activationCodepoint() {
        return activation;
    }

    @Override
    public double delay(int input) {
        return delaysSpecial.getOrDefault(input, fallbackSpecial);
    }

    @Override
    public void toNetwork(FriendlyByteBuf buf) {
        buf.writeChar(activation);
        CutsceneNetworkHandler.writeMap(buf, delaysSpecial, FriendlyByteBuf::writeInt, FriendlyByteBuf::writeDouble);
        buf.writeDouble(fallbackSpecial);
        CutsceneNetworkHandler.writeMap(buf, delaysDefault, FriendlyByteBuf::writeInt, FriendlyByteBuf::writeDouble);
        buf.writeDouble(fallbackNormal);
    }

    @Override
    public double defaultDelay(int codepoint) {
        return delaysDefault.getOrDefault(codepoint, fallbackNormal);
    }

    @Override
    public DelayProviderSerializer<?> getSerializer() {
        return UserDelaySerializer.INSTANCE;
    }
}
