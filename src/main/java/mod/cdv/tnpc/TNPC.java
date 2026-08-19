package mod.cdv.tnpc;

import com.mojang.brigadier.CommandDispatcher;
import mod.cdv.tnpc.client.FakePlayerPlayerAnimatorEvent;
import mod.cdv.tnpc.client.render.AutoGunOperatorRenderer;
import mod.cdv.tnpc.data.StructureTemplate;
import mod.cdv.tnpc.data.TemplateDataManager;
import mod.cdv.tnpc.entity.AutoGunOperator;
import mod.cdv.tnpc.entity.EntityEvents;
import mod.cdv.tnpc.entity.EntityRegistry;
import mod.cdv.tnpc.network.NetworkManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import java.util.ArrayList;
import java.util.logging.Logger;

@Mod(TNPC.MODID)
public class TNPC {
    public static final String MODID = "tacznpcs";
    private static final Logger LOGGER = Logger.getLogger(MODID);

    public TNPC() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        EntityRegistry.ENTITY_TYPES.register(modEventBus);
        EntityEvents.init(modEventBus);
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.addListener(ClientEventHandler::clientTick);
        NetworkManager.register();
    }

    @SubscribeEvent
    public void serverLoading(ServerAboutToStartEvent event) {
        TemplateDataManager.init(event.getServer());
    }

    @SubscribeEvent
    public void registerCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("tacznpcs_reload")
                .executes(context -> {
                    TemplateDataManager.init(context.getSource().getServer());
                    context.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("npc_loadouts.json reloaded"), false);
                    context.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("npc_factions.json reloaded"), false);
                    return 1;
                })
        );
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ClientEventHandler {
        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(AutoGunOperator.NPC_TYPE, AutoGunOperatorRenderer::new);
        }

        public static void clientTick(TickEvent.ClientTickEvent event) {
            if(event.phase == TickEvent.Phase.START && ModList.get().isLoaded("playeranimator")) {
                FakePlayerPlayerAnimatorEvent.animateTick();
            }
        }
    }

    @Mod.EventBusSubscriber(modid = "tacznpcs", bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class StructureSpawnHandler {

        @SubscribeEvent
        public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
            if (event.getSpawnType() == MobSpawnType.STRUCTURE || event.getSpawnType() == MobSpawnType.NATURAL) {
                ServerLevel level = event.getLevel().getLevel();
                String originalEntityId = EntityType.getKey(event.getEntity().getType()).toString();
                Vec3 spawnPos = new Vec3(event.getX(), event.getY(), event.getZ());
                BlockPos blockPos = BlockPos.containing(spawnPos);
                for (var structure : level.structureManager().getAllStructuresAt(blockPos).keySet()) {
                    ResourceLocation structureLocation = level.registryAccess()
                            .registryOrThrow(Registries.STRUCTURE)
                            .getKey(structure);

                    if (structureLocation != null) {
                        String structureId = structureLocation.toString();
                        ArrayList<StructureTemplate> templateArr = TemplateDataManager.STRUCTURES.getOrDefault(structureId, new ArrayList<>());
                        for (StructureTemplate template : templateArr) {
                            if (template.toReplace().contains(originalEntityId) && level.random.nextFloat() < template.chance()) {
                                AutoGunOperator op = AutoGunOperator.create(level, template.loadout());
                                op.moveTo(spawnPos);
                                op.setXRot(event.getEntity().getXRot());
                                op.setYRot(event.getEntity().getYRot());
                                level.addFreshEntity(op);

                                event.getEntity().discard();
                                event.setSpawnCancelled(true);
                            }
                        }
                    }
                }
            }
        }
    }
}
