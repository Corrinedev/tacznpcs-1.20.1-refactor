package mod.cdv.tnpc.data;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.Map;

public record EquipmentTable(ResourceLocation lootTable, Map<EquipmentSlot, Float> slotDropChances) {}
