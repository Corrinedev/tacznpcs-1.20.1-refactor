package mod.cdv.tnpc.entity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static mod.cdv.tnpc.TNPC.MODID;

public class EntityRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    public static RegistryObject<EntityType<AutoGunOperator>> NPC_REGISTER = ENTITY_TYPES.register("npc", () -> AutoGunOperator.NPC_TYPE);
}
