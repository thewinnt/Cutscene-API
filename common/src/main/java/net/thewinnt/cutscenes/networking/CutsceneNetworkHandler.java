package net.thewinnt.cutscenes.networking;

import com.google.common.collect.ImmutableMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.codec.StreamEncoder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.thewinnt.cutscenes.CutsceneManager;
import net.thewinnt.cutscenes.path.point.PointProvider;

import java.util.*;
import java.util.function.IntFunction;

public class CutsceneNetworkHandler {
    public static Vec3 readVec3(FriendlyByteBuf buf) {
        if (buf.readBoolean()) {
            double x = buf.readDouble();
            double y = buf.readDouble();
            double z = buf.readDouble();
            return new Vec3(x, y, z);
        } else {
            return null;
        }
    }

    public static PointProvider readPointProvider(FriendlyByteBuf buf) {
        if (buf.readBoolean()) {
            Identifier id = buf.readIdentifier();
            return CutsceneManager.getPointType(id).fromNetwork(buf);
        } else {
            return null;
        }
    }

    public static void writeVec3(FriendlyByteBuf buf, Vec3 vec) {
        if (vec == null) {
            buf.writeBoolean(false); // is present
            return;
        } else {
            buf.writeBoolean(true);
        }
        buf.writeDouble(vec.x);
        buf.writeDouble(vec.y);
        buf.writeDouble(vec.z);
    }

    public static void writePointProvider(FriendlyByteBuf buf, PointProvider point) {
        if (point == null) {
            buf.writeBoolean(false); // is present
            return;
        } else {
            buf.writeBoolean(true);
        }
        buf.writeIdentifier(CutsceneManager.getPointTypeId(point.getSerializer()));
        point.toNetwork(buf);
    }

    public static float[] readColorRGBA(FriendlyByteBuf buf) {
        float r = buf.readFloat();
        float g = buf.readFloat();
        float b = buf.readFloat();
        float a = buf.readFloat();
        return new float[]{r, g, b, a};
    }

    public static void writeColorRGBA(FriendlyByteBuf buf, float[] color) {
        buf.writeFloat(color[0]);
        buf.writeFloat(color[1]);
        buf.writeFloat(color[2]);
        buf.writeFloat(color[3]);
    }

    public static <T> T[] readArray(FriendlyByteBuf buf, IntFunction<T[]> generator, StreamDecoder<FriendlyByteBuf, T> reader) {
        T[] array = generator.apply(buf.readInt());
        for (int i = 0; i < array.length; i++) {
            array[i] = reader.decode(buf);
        }
        return array;
    }

    public static <T> void writeArray(FriendlyByteBuf buf, T[] array, StreamEncoder<FriendlyByteBuf, T> writer) {
        buf.writeInt(array.length);
        for (T i : array) {
            writer.encode(buf, i);
        }
    }

    public static <T> List<T> readList(FriendlyByteBuf buf, StreamDecoder<FriendlyByteBuf, T> reader) {
        int size = buf.readVarInt();
        List<T> array = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            array.add(reader.decode(buf));
        }
        return array;
    }

    public static <T> void writeCollection(FriendlyByteBuf buf, Collection<T> array, StreamEncoder<FriendlyByteBuf, T> writer) {
        buf.writeVarInt(array.size());
        for (T i : array) {
            writer.encode(buf, i);
        }
    }

    public static <K, V> void writeMap(FriendlyByteBuf buf, Map<K, V> map, StreamEncoder<FriendlyByteBuf, K> keyEncoder, StreamEncoder<FriendlyByteBuf, V> valueEncoder) {
        buf.writeVarInt(map.size());
        for (var entry : map.entrySet()) {
            buf.writeNullable(entry.getKey(), keyEncoder);
            buf.writeNullable(entry.getValue(), valueEncoder);
        }
    }

    public static <K, V> Map<K, V> readMap(FriendlyByteBuf buf, StreamDecoder<FriendlyByteBuf, K> keyDecoder, StreamDecoder<FriendlyByteBuf, V> valueEncoder) {
        int size = buf.readVarInt();
        Map<K, V> map = new HashMap<>();
        for (int i = 0; i < size; i++) {
            K key = buf.readNullable(keyDecoder);
            V value = buf.readNullable(valueEncoder);
            map.put(key, value);
        }
        return map;
    }
}
