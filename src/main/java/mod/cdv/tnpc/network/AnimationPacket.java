package mod.cdv.tnpc.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

import static mod.cdv.tnpc.client.ClientAnimationManager.*;

public record AnimationPacket(byte animation, int id) {
    public static final byte RELOAD = 0;
    public static final byte MELEE = 1;
    public static final byte CRAWL = 2;

    public static void encode(AnimationPacket packet, FriendlyByteBuf buf) {
        buf.writeByte(packet.animation);
        buf.writeInt(packet.id);
    }

    public static AnimationPacket decode(FriendlyByteBuf buf) {
        return new AnimationPacket(
                buf.readByte(),
                buf.readInt()
        );
    }

    public static void handle(AnimationPacket packet, Supplier<NetworkEvent.Context> ctx) {

        ctx.get().enqueueWork(() -> {

            switch (packet.animation) {

                case RELOAD -> reload(packet.id);

                case MELEE -> melee(packet.id);

                case CRAWL -> crawl(packet.id);
            }
        });

        ctx.get().setPacketHandled(true);
    }
}