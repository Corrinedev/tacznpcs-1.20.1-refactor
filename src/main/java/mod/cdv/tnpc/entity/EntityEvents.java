package mod.cdv.tnpc.entity;

import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;

public final class EntityEvents {
    public static void init(IEventBus modBus) {
        modBus.addListener(EntityEvents::registerAttributes);
    }

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(AutoGunOperator.NPC_TYPE, AutoGunOperator.createAttributes().build());
    }
}
