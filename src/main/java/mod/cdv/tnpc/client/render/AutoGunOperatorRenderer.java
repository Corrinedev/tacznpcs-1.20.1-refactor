package mod.cdv.tnpc.client.render;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import mod.cdv.tnpc.client.FakePlayer;
import mod.cdv.tnpc.entity.AutoGunOperator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.*;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

public class AutoGunOperatorRenderer extends HumanoidMobRenderer<AutoGunOperator, PlayerModel<AutoGunOperator>> {
    public static HashMap<AutoGunOperator, FakePlayer> fakePlayerCache = new HashMap<>();
    private final FakeInternalPlayerRenderer slimRenderer;
    private final FakeInternalPlayerRenderer wideRenderer;

    public AutoGunOperatorRenderer(EntityRendererProvider.Context context) {
        super(context, new AutoGunOperatorModel(context.bakeLayer(ModelLayers.PLAYER)), 0.5f);
        wideRenderer = new FakeInternalPlayerRenderer(context, false, this);
        slimRenderer = new FakeInternalPlayerRenderer(context, true, this);
        this.addLayer(new HumanoidArmorLayer<>(this, new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)), new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
        this.addLayer(new PlayerItemInHandLayer(this, context.getItemInHandRenderer()));
        this.addLayer(new ArrowLayer<>(context, this));
        this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getItemInHandRenderer()));
        this.addLayer(new ElytraLayer<>(this, context.getModelSet()));
        this.addLayer(new ParrotOnShoulderLayer(this, context.getModelSet()));
        this.addLayer(new SpinAttackEffectLayer<>(this, context.getModelSet()));
        this.addLayer(new BeeStingerLayer<>(this));
    }

    @Override
    public PlayerModel getModel() {
        return wideRenderer.getModel();
    }

    @Override
    public void render(@NotNull AutoGunOperator op, float i1, float i2, PoseStack poseStack, MultiBufferSource bufferSource, int i3) {
        var plr = fakePlayerCache.computeIfAbsent(op, e ->
                new FakePlayer(
                        Minecraft.getInstance().level,
                        new GameProfile(op.getUUID(), "npc"),
                        op
                )
        );

        plr.tickCount = op.tickCount;
        plr.setPos(
                op.getX(),
                op.getY(),
                op.getZ()
        );

        plr.xo = op.xo;
        plr.yo = op.yo;
        plr.zo = op.zo;

        plr.setDeltaMovement(op.getDeltaMovement());

        plr.setYRot(op.getYRot());
        plr.yRotO = op.yRotO;

        plr.setXRot(op.getXRot());
        plr.xRotO = op.xRotO;

        plr.yHeadRot = op.yHeadRot;
        plr.yHeadRotO = op.yHeadRotO;

        plr.yBodyRot = op.yBodyRot;
        plr.yBodyRotO = op.yBodyRotO;

        plr.setPose(op.getPose());

        plr.setSprinting(op.isSprinting());
        plr.setShiftKeyDown(op.isCrouching());

        plr.hurtTime = op.hurtTime;
        plr.deathTime = op.deathTime;

        plr.swinging = op.swinging;
        plr.swingingArm = op.swingingArm;
        plr.swingTime = op.swingTime;

        plr.setHealth(op.getHealth());
        for (EquipmentSlot value : EquipmentSlot.values()) {
            plr.setItemSlot(value, op.getItemBySlot(value));
        }

        setModelProperties(plr);
        if(plr.link.isSlim())
            slimRenderer.render(plr, i1, i2, poseStack, bufferSource, i3);
        else
            wideRenderer.render(plr, i1, i2, poseStack, bufferSource, i3);
    }

    private void setModelProperties(AbstractClientPlayer p_117819_) {
        PlayerModel<AbstractClientPlayer> playermodel = (PlayerModel)this.getModel();
        if (p_117819_.isSpectator()) {
            playermodel.setAllVisible(false);
            playermodel.head.visible = true;
            playermodel.hat.visible = true;
        } else {
            playermodel.setAllVisible(true);
            playermodel.hat.visible = p_117819_.isModelPartShown(PlayerModelPart.HAT);
            playermodel.jacket.visible = p_117819_.isModelPartShown(PlayerModelPart.JACKET);
            playermodel.leftPants.visible = p_117819_.isModelPartShown(PlayerModelPart.LEFT_PANTS_LEG);
            playermodel.rightPants.visible = p_117819_.isModelPartShown(PlayerModelPart.RIGHT_PANTS_LEG);
            playermodel.leftSleeve.visible = p_117819_.isModelPartShown(PlayerModelPart.LEFT_SLEEVE);
            playermodel.rightSleeve.visible = p_117819_.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE);
            playermodel.crouching = p_117819_.isCrouching();
            HumanoidModel.ArmPose humanoidmodel$armpose = getArmPose(p_117819_, InteractionHand.MAIN_HAND);
            HumanoidModel.ArmPose humanoidmodel$armpose1 = getArmPose(p_117819_, InteractionHand.OFF_HAND);
            if (humanoidmodel$armpose.isTwoHanded()) {
                humanoidmodel$armpose1 = p_117819_.getOffhandItem().isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;
            }

            if (p_117819_.getMainArm() == HumanoidArm.RIGHT) {
                playermodel.rightArmPose = humanoidmodel$armpose;
                playermodel.leftArmPose = humanoidmodel$armpose1;
            } else {
                playermodel.rightArmPose = humanoidmodel$armpose1;
                playermodel.leftArmPose = humanoidmodel$armpose;
            }
        }

    }

    private static HumanoidModel.ArmPose getArmPose(AbstractClientPlayer p_117795_, InteractionHand p_117796_) {
        ItemStack itemstack = p_117795_.getItemInHand(p_117796_);
        if (itemstack.isEmpty()) {
            return HumanoidModel.ArmPose.EMPTY;
        } else {
            if (p_117795_.getUsedItemHand() == p_117796_ && p_117795_.getUseItemRemainingTicks() > 0) {
                UseAnim useanim = itemstack.getUseAnimation();
                if (useanim == UseAnim.BLOCK) {
                    return HumanoidModel.ArmPose.BLOCK;
                }

                if (useanim == UseAnim.BOW) {
                    return HumanoidModel.ArmPose.BOW_AND_ARROW;
                }

                if (useanim == UseAnim.SPEAR) {
                    return HumanoidModel.ArmPose.THROW_SPEAR;
                }

                if (useanim == UseAnim.CROSSBOW && p_117796_ == p_117795_.getUsedItemHand()) {
                    return HumanoidModel.ArmPose.CROSSBOW_CHARGE;
                }

                if (useanim == UseAnim.SPYGLASS) {
                    return HumanoidModel.ArmPose.SPYGLASS;
                }

                if (useanim == UseAnim.TOOT_HORN) {
                    return HumanoidModel.ArmPose.TOOT_HORN;
                }

                if (useanim == UseAnim.BRUSH) {
                    return HumanoidModel.ArmPose.BRUSH;
                }
            } else if (!p_117795_.swinging && itemstack.getItem() instanceof CrossbowItem && CrossbowItem.isCharged(itemstack)) {
                return HumanoidModel.ArmPose.CROSSBOW_HOLD;
            }

            HumanoidModel.ArmPose forgeArmPose = IClientItemExtensions.of(itemstack).getArmPose(p_117795_, p_117796_, itemstack);
            return forgeArmPose != null ? forgeArmPose : HumanoidModel.ArmPose.ITEM;
        }
    }

    @Override
    protected boolean shouldShowName(AutoGunOperator op) {
        return super.shouldShowName(op) && !op.getName().getString().isBlank();
    }

    @Override
    public ResourceLocation getTextureLocation(AutoGunOperator autoGunOperator) {
        return autoGunOperator.getPlayerSkin();
    }
}
