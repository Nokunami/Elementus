package net.nokunami.elementus.event;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.*;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingConversionEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import net.nokunami.elementus.EClient;
import net.nokunami.elementus.EIdentifier;
import net.nokunami.elementus.ElementusModCheck;
import net.nokunami.elementus.client.AbilityDataClient;
import net.nokunami.elementus.client.EKeyMap;
import net.nokunami.elementus.client.NewAbilityDataClient;
import net.nokunami.elementus.client.gui.screens.inventory.ModHangingSignEditScreen;
import net.nokunami.elementus.client.model.ArmorRenderProperties;
import net.nokunami.elementus.client.model.CustomModelProperties;
import net.nokunami.elementus.client.model.EHierarchicalModel;
import net.nokunami.elementus.client.model.ICatalystArmorPostRenderer;
import net.nokunami.elementus.client.render.ERenderType;
import net.nokunami.elementus.common.block.entity.ModHangingSignBlockEntity;
import net.nokunami.elementus.common.catalystCore.ability.AbilityManager;
import net.nokunami.elementus.common.catalystCore.ability.rewrite.NewAbilityData;
import net.nokunami.elementus.common.effect.IElementusMobEffect;
import net.nokunami.elementus.common.item.DiarkriteBootsItem;
import net.nokunami.elementus.common.item.EBowItem;
import net.nokunami.elementus.common.item.IMovcadiaTool;
import net.nokunami.elementus.common.item.IShieldedArmor;
import net.nokunami.elementus.common.item.basic.EShieldItem;
import net.nokunami.elementus.common.item.enchantment.IChargeBladeEnchantment;
import net.nokunami.elementus.common.item.unique.CatalystItemUtil;
import net.nokunami.elementus.common.item.unique.ChargeBladeItem;
import net.nokunami.elementus.common.item.unique.TestCatalystArmorItem;
import net.nokunami.elementus.common.network.ENet;
import net.nokunami.elementus.common.network.server.AbilitySelectionPacket;
import net.nokunami.elementus.common.network.server.CatalystSlotC2SPacket;
import net.nokunami.elementus.common.network.server.ChargeBladeAbilityC2SPacket;
import net.nokunami.elementus.common.registry.EItems;
import net.nokunami.elementus.common.registry.ESounds;
import net.nokunami.elementus.common.registry.ETiers;
import net.nokunami.elementus.common.tags.EItemTags;
import nokunami.inconvapi.events.client.OpenCustomSignScreen;
import nokunami.inconvapi.events.client.entity.RenderCapeEvent;
import nokunami.inconvapi.events.client.entity.RenderHumanoidArmorEvent;
import nokunami.inconvapi.events.common.effect.INMobEffectEvents;
import nokunami.inconvapi.events.common.enchantment.ThornsHurtEvent;
import nokunami.inconvapi.events.common.entity.*;
import nokunami.inconvapi.events.common.item.DisableShieldEvent;

import java.util.Map;

import static net.minecraft.world.item.enchantment.ThornsEnchantment.shouldHit;
import static net.nokunami.elementus.Elementus.EID;
import static net.nokunami.elementus.ElementusModCheck.shieldExp;
import static net.nokunami.elementus.common.catalystCore.core.CatalystCore.CORE_ITEM_MAP;
import static net.nokunami.elementus.common.item.unique.CatalystItemUtil.getTrimVisibility;
import static net.nokunami.elementus.common.registry.ERegistries.CatalystCoreHelper.CatalystCoreUtil;

public class ForgeEvents {

    @Mod.EventBusSubscriber(modid = EID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    static class Client {
        @SubscribeEvent
        public static void itemTooltip(ItemTooltipEvent event) {
            ItemStack itemStack = event.getItemStack();
            if (!event.getItemStack().isEmpty()) {
                if (CORE_ITEM_MAP.containsKey(itemStack.getItem())) {
                    if (itemStack.is(Items.BARRIER)) {
                        if (Screen.hasShiftDown()) event.getToolTip().add(Component.translatableWithFallback(EIdentifier.Description.catalystCoreFallbackDesc, "Fallback Catalyst Core").withStyle(ChatFormatting.GRAY));
                    } else {
                        event.getToolTip().add(1, Component.translatable(EIdentifier.Description.catalystCoreDesc).withStyle(ChatFormatting.GRAY));
                    }
                }
                if (itemStack.getItem() instanceof IMovcadiaTool) {
                    event.getToolTip().add(1, Component.translatable(EIdentifier.Description.movcadiaToolDesc).withStyle(ChatFormatting.DARK_PURPLE));
                    // TODO: Maybe a new tooltip
                    // Smth like [Fragile Tool] Shift for info
                    // - Tool degrades with use.
                    // - Attack Damage is at %.
                    // - Attack Speed is at %.
                    // - Mining Speed is at %.
                    // you get the gist
                }
                if (itemStack.is(EItemTags.REPAIR_ON_KILL)) {
                    event.getToolTip().add(1, Component.translatableWithFallback(EIdentifier.Description.repairOnKillDesc, "Item repairs itself on kill.").withStyle(ChatFormatting.GRAY));
                }
            }
        }

        /// Code from SpartanObliviousSpartan's SpartanShields mod
        @SubscribeEvent
        public static void onMouseInputEvent(InputEvent.MouseButton ev) {
            Minecraft mc = Minecraft.getInstance();

            Player player = mc.player;

            // Ensure the following
            // - Shield Bashing is NOT disabled
            // - The game is NOT paused
            // - The game is NOT in any GUI
            // - The game is loaded into a world
            // - The player is valid. If there is no valid player, do not execute this event as it will cause a crash
            // If not, then don't continue the attack
            if(mc.level == null || mc.screen != null || mc.isPaused() || player == null) return;

            if(player.isUsingItem()) {
                ItemStack itemStack;
                InteractionHand hand;
                ItemStack usedItem = player.getUseItem();
                Item item = usedItem.getItem();
                // NOTE: To prevent erroneous hand swinging, the attack keybind needs to be 'consumed' so it isn't used after this
                if(item instanceof ChargeBladeItem && mc.options.keyAttack.consumeClick()) {
                    itemStack = player.getUseItem();
                    hand = player.getUsedItemHand();
                } else return;

                if(player.getCooldowns().isOnCooldown(itemStack.getItem())) return;
                ENet.sendToServer(new ChargeBladeAbilityC2SPacket(hand));
            }
        }

        @SubscribeEvent
        public static void castAbilityEvents(InputEvent.Key event) {
            EKeyMap.onKeyDown(event);
        }

        @SubscribeEvent
        public static void abilitySelectionEvent(InputEvent.MouseScrollingEvent event) {
            Minecraft mc = Minecraft.getInstance();
            Player player = mc.player;
            if (mc.level == null || mc.screen != null || mc.isPaused() || player == null) return;

            if (EKeyMap.ABILITY_SWITCH_KEY.isDown()) {
                int scroll = (int) Mth.clamp(event.getScrollDelta(), -1, 1);
                ENet.sendToServer(new AbilitySelectionPacket(scroll));
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onCatalystAbilityCast(ScreenEvent.MouseScrolled.Pre event) {
            Minecraft mc = Minecraft.getInstance();
            Player player = mc.player;
            if (mc.level == null || mc.screen == null || mc.isPaused() || player == null) return;

            if (mc.screen instanceof AbstractContainerScreen<?> container) {
                AbstractContainerMenu menu = container.getMenu();
                Slot hoveredSlot = container.getSlotUnderMouse();
                int scroll = (int) event.getScrollDelta();
                boolean creativeSlot = container instanceof CreativeModeInventoryScreen c && c.isCreativeSlot(hoveredSlot);

                if (hoveredSlot != null && !creativeSlot) {
                    int index = container.getMenu().slots.indexOf(hoveredSlot);

                    if (hoveredSlot.getItem().getItem() instanceof TestCatalystArmorItem) {
                        ENet.sendToServer(new CatalystSlotC2SPacket(
                                menu.containerId,
                                menu.getStateId(),
                                index,
                                -scroll));
                        event.setCanceled(true);
                    }
                }
            }
        }

        @SubscribeEvent
        public static <T extends LivingEntity, M extends EntityModel<T>> void preRenderEvent(RenderLivingEvent.Pre<T, M> event) {
            EntityModel<T> model = event.getRenderer().getModel();
            LivingEntity entity = event.getEntity();
            float partialTick = event.getPartialTick();
            model.riding = entity.isPassenger() && (entity.getVehicle() != null && entity.getVehicle().shouldRiderSit());
            float limbSwing = entity.walkAnimation.position(partialTick);
            float limbSwingAmount = entity.walkAnimation.speed(partialTick);
            float ageInTicks = getBob(entity, partialTick);

            if (model instanceof EHierarchicalModel<T> custom) {
                custom.postSetupAnim((T) entity, new CustomModelProperties()
                        .limbSwing(limbSwing, limbSwingAmount)
                        .ticks(partialTick, ageInTicks));
            }
        }

        protected static float getBob(Entity pLivingBase, float pPartialTick) {
            return (float) pLivingBase.tickCount + pPartialTick;
        }

        @SubscribeEvent
        public static void onClientTick(TickEvent.PlayerTickEvent event) {
            if (event.side.isClient() && event.phase == TickEvent.Phase.END && event.player == Minecraft.getInstance().player) {
//                AbilityDataClient.clientTick();
                NewAbilityDataClient.tick();
            }
        }

//        @SubscribeEvent
//        public static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
//            if (event.getPlayer() != null) {
//                AbilityManager.onServerCastStop();
//            }
//        }

//        @SubscribeEvent
//        public static void fovEvent(ViewportEvent.ComputeFov event) {
//            var mc = Minecraft.getInstance();
//            var player = mc.player;
//            var f = event.getFOV();
//
//            if (player != null) {
//                var bowItem = player.getUseItem();
//                if (player.isUsingItem()) {
//                    if (bowItem.getItem() instanceof EBowItem bow) {
//                        int i = player.getTicksUsingItem();
////                        float f1 = (float) i / 20.0F;
//                        float f1 = (float) i / bow.getPullLimit();
//                        if (f1 > 1) {
//                            f1 = 1;
//                        } else {
//                            f1 *= f1;
//                        }
//
//                        f *= 1 - f1 * 0.15F;
//                    } else if (mc.options.getCameraType().isFirstPerson() && player.isScoping()) {
//                        f = 0.1F;
//                    }
//                }
//                event.setFOV(f);
//            }
//        }
        @SubscribeEvent
        public static void fovEvent(ComputeFovModifierEvent event) {
            if (ElementusModCheck.archeryExp) return;
            var mc = Minecraft.getInstance();
            var player = event.getPlayer();
            var f = event.getFovModifier();

            var bowItem = player.getUseItem();
            if (player.isUsingItem()) {
                if (bowItem.getItem() instanceof EBowItem bow) {
                    int i = player.getTicksUsingItem();
//                        float f1 = (float) i / 20.0F;
                    float f1 = (float) i / bow.getPullLimit();
                    if (f1 > 1) {
                        f1 = 1;
                    } else {
                        f1 *= f1;
                    }

                    f *= 1 - f1 * 0.15F;
                } else if (mc.options.getCameraType().isFirstPerson() && player.isScoping()) {
                    f = 0.1F;
                }
            }
            event.setNewFovModifier(f);
        }

        @SubscribeEvent
        public static void onPlayerTick(RenderCapeEvent event) {
            ItemStack itemStack = event.getLivingEntity().getItemBySlot(EquipmentSlot.CHEST);
            if (CatalystItemUtil.hasElytra(itemStack)) event.setCanceled(true);
        }

        @SubscribeEvent
        public static void openSignScreen(OpenCustomSignScreen event) {
            var signBlockEntity = event.getBlockEntity();
            var minecraft = Minecraft.getInstance();
            boolean isFront = event.isFront();
            if (signBlockEntity instanceof ModHangingSignBlockEntity) {
                event.setScreen(new ModHangingSignEditScreen(signBlockEntity, isFront, minecraft.isTextFilteringEnabled()));
            }
        }

        @SubscribeEvent
        public static void renderArmor(RenderHumanoidArmorEvent.RenderArmor event) {
            var poseStack = event.getPoseStack();
            var bufferSource = event.getBufferSource();
            var entity = event.getEntity();
            var slot = event.getSlot();
            var packedLight = event.getPackedLight();
            var model = event.getModel();

            var atlas = event.getArmorTrimAtlas();
            var accessor = event.getAccessor();
            var self = event.getLayer();

            ItemStack itemStack = entity.getItemBySlot(slot);
            Item item = itemStack.getItem();
            if (item instanceof TestCatalystArmorItem armorItem) {
                event.setCanceled(true);
                if (armorItem.getEquipmentSlot() == slot) {
                    var parent = (HumanoidModel) self.getParentModel();
                    parent.copyPropertiesTo(model);
                    accessor.invokeSetPartVisibility(model, slot);
                    Model catalystArmorModel = accessor.invokeGetArmorModelHook(entity, itemStack, slot, model);
                    Model armorTrimModel = elementus$getCatalystTrimModelHook(entity, itemStack, slot, parent);
                    var core = CatalystCoreUtil(itemStack).getCore().getBaseTexture(itemStack, entity, slot, null);

                    if (catalystArmorModel instanceof ICatalystArmorPostRenderer renderer)
                        renderer.postRender(new ArmorRenderProperties(new ResourceLocation(core)), poseStack, bufferSource, entity, slot, packedLight, catalystArmorModel);
                    ArmorTrim.getTrim(entity.level().registryAccess(), itemStack).ifPresent((trim) -> catalyst$renderTrim(atlas, armorItem.getMaterial(), poseStack, bufferSource, packedLight, itemStack, trim, armorTrimModel));
                    if (itemStack.hasFoil()) accessor.invokeRenderGlint(poseStack, bufferSource, packedLight, catalystArmorModel);
                }
            }
        }

        private static void catalyst$renderTrim(TextureAtlas armorTrimAtlas, ArmorMaterial armorMaterial, PoseStack poseStack, MultiBufferSource buffer, int packedLight, ItemStack stack, ArmorTrim trim, Model model) {
            if (getTrimVisibility(stack) < 2) {
                TextureAtlasSprite sprite = armorTrimAtlas.getSprite(trim.outerTexture(armorMaterial));
                VertexConsumer vertex = sprite.wrap(buffer.getBuffer(Sheets.armorTrimsSheet()));
                if (CatalystCoreUtil(stack).hasCore())  vertex = sprite.wrap(buffer.getBuffer(ERenderType.noShadingArmor(Sheets.ARMOR_TRIMS_SHEET)));
                model.renderToBuffer(poseStack, vertex, packedLight, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
            }
        }

        private static Model elementus$getCatalystTrimModelHook(LivingEntity entity, ItemStack itemStack, EquipmentSlot slot, HumanoidModel model) {
            return EClient.getTrimArmorModel(entity, itemStack, slot, model);
        }

        @SubscribeEvent
        public static void armorHook(RenderHumanoidArmorEvent.ArmorModelHook event) {
            var entity = event.getEntity();
            var itemStack = event.getItemStack();
            var slot = event.getSlot();
            var model = event.getModel();

            if (entity instanceof LivingEntity living && model instanceof HumanoidModel<?> humanoidModel) {
                if (itemStack.getItem() instanceof TestCatalystArmorItem) {
                    Model model1 = EClient.getArmorModel(living, itemStack, slot, humanoidModel);
                    event.setNewModel(model1);
                }
            }
        }
    }

    @Mod.EventBusSubscriber(modid = EID, bus = Mod.EventBusSubscriber.Bus.FORGE/*, value = Dist.DEDICATED_SERVER*/)
    static class Server {

        @SubscribeEvent
        public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
            if(event.side == LogicalSide.SERVER) {
                Player player = event.player;
                if (player != null) {
                    ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
                    if (chest.getItem() instanceof TestCatalystArmorItem) {
//                        ENet.sendTo(player, new CatalystCoreSyncPacket(chest));
//                        ENet.sendTo(player, new AbilityCooldownPacket());
                    }
                }
            }
        }

        @SubscribeEvent
        public static void attributeModifierEvent(ItemAttributeModifierEvent event) {
            var stack = event.getItemStack();
            var item = stack.getItem();
            if (!stack.getAllEnchantments().isEmpty()) {
                for (Enchantment enchantment : stack.getAllEnchantments().keySet()) {
                    if (enchantment instanceof IChargeBladeEnchantment bladeEnchantment) {

                    }
                }
            }
        }

        @SubscribeEvent
        public static void onLevelJoin(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getEntity() instanceof ServerPlayer player) {
                AbilityManager.sync(player);
            }
        }

//        @SubscribeEvent
//        public static void onRespawn(PlayerEvent.PlayerLoggedInEvent event) {
//            if (event.getEntity() instanceof ServerPlayer player) {
//                AbilityData inst = AbilityData.instance(player);
//                inst.getCooldowns().sync(player);
//            }
//        }

//        @SubscribeEvent
//        public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
//            if (event.getEntity() instanceof ServerPlayer player) {
//                AbilityData inst = AbilityData.instance(player);
//                inst.getCooldowns().sync(player);
//            }
//        }

        public void steelGolemConversion(LivingConversionEvent event) {
        }

//    @SubscribeEvent
//    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
//        if(event.side == LogicalSide.SERVER) {
//            event.player.getCapability(CatalystExhaustionProvider.CAP).ifPresent(exhaustion -> {
//                if(exhaustion.getExhaustion() > 0 && event.player.tickCount % 20 == 0) { // Once Every 10 Seconds on Avg
//                    exhaustion.subExhaustion(1);
//                    ModNetwork.INSTANCE.send(PacketDistributor.PLAYER.with(() -> (ServerPlayer) event.player), new CatalystExhaustionSyncPacket(exhaustion.getExhaustion()));
//                }
//            });
//        }
//    }

//        @SubscribeEvent
//        public static void recallTrident(PlayerInteractEvent.RightClickEmpty event) {
//            ItemStack stack = event.getItemStack();
//            Player player = event.getEntity();
//            if (stack.isEmpty()) {
//            }
//        }

        @SubscribeEvent
        public static void jumpBoostPower(JumpBoostPowerEvent event) {
            var entity = event.getEntity();
            var effectsMap = entity.getActiveEffects();

            if (DiarkriteBootsItem.SculkWalkerActivation(entity)) event.setModifiedPower(-1);

            float f0 = 0;
            float f1 = event.getOriginalPower();
            boolean shouldApply = false;
            if (effectsMap.stream().findAny().isPresent()) {
                for (MobEffectInstance effectInst : effectsMap) {
                    if (effectInst != null && effectInst.getEffect() instanceof IElementusMobEffect) {
                        f0 = effectInst.getAmplifier() + 1;
                        shouldApply = true;
                    }
                }
            }

            if (shouldApply) event.setModifiedPower(0.1F * Math.max(f0, f1));
        }

        @SubscribeEvent
        public static void onDamageSourceBlockedEvent(DamageSourceBlockedEvent event) {
            var source = event.getSource();
            LivingEntity entity = event.getEntity();
            Entity directEntity = source.getDirectEntity();
            boolean flag = false;
            if (directEntity instanceof AbstractArrow abstractarrow) {
                if (abstractarrow.getPierceLevel() > 0) {
                    flag = true;
                }
            }

            for (EquipmentSlot slot : EquipmentSlot.values()) {
                ItemStack stack = entity.getItemBySlot(slot);
                if (slot.isArmor()) {
                    if (stack.getItem() instanceof IShieldedArmor shieldedArmor) {
                        event.setNewResult(shieldedArmor.isShielded(entity, source, stack, flag));
                        stack.hurtAndBreak(1, entity, e -> e.broadcastBreakEvent(slot));
                    }
                }
            }
        }

        @SubscribeEvent
        public static void shieldBlockSound(ShieldBlockSoundEvent event) {
            var entity = event.getEntity();
            var useItem = event.getUsedItemStack();
            if (useItem.is(EItems.DIARKRITE_SHIELD.get())) {
                event.setSoundEvent(ESounds.DIARKRITE_SHIELD_BLOCK.get(), 1, 0.8F + entity.level().random.nextFloat() * 0.4F);
            }
            if (useItem.is(EItems.ANTHEKTITE_SHIELD.get())) {
                event.setSoundEvent(ESounds.ANTHEKTITE_SHIELD_BLOCK.get(), 1, 0.8F + entity.level().random.nextFloat() * 0.4F);
            }
        }

        @SubscribeEvent
        public static void onShieldBlock(EntityBlockingEvent event) {
            var entity = event.getEntity();
            var useItem = event.getStack();
            if (entity instanceof LivingEntity living) {
                if (living.isUsingItem() && !useItem.isEmpty()) {
                    if (useItem.getItem() instanceof ChargeBladeItem)
                        event.setBlocking(true);
                    if (useItem.getItem() instanceof EShieldItem shieldItem)
                        event.setBlocking(shieldItem.applyCustomDelay(useItem, event.getUseTimeRemaining()));
                }
            }
        }

        @SubscribeEvent
        public static void calculateFallDamage(CalculateFallDamageEvent event) {
            var entity = event.getEntity();
            float f0 = 0;
            boolean shouldApply = false;
            if (entity instanceof LivingEntity living && living.getActiveEffects().stream().findAny().isPresent())
                for (MobEffectInstance effectInst : living.getActiveEffects())
                    if (effectInst != null && effectInst.getEffect() instanceof IElementusMobEffect ie && ie.fallProtection()) {
                        f0 = effectInst.getAmplifier() + 1;
                        shouldApply = true;
                    }

            if (shouldApply) event.overrideApply();
            event.setFallProtection(f0);
        }

        @SubscribeEvent
        public static void maybeDisableShield(DisableShieldEvent.MobDisableShieldEvent event) {
            if (event.getPlayerItemStack().getItem() instanceof ChargeBladeItem) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void playerMaybeDisableShield(DisableShieldEvent.PlayerDisableShieldEvent event) {
            var entity = event.getPlayer();
            var useItem = entity.getUseItem();
            if (useItem.getItem() instanceof ChargeBladeItem) {
                event.setCanceled(true);
            }
            if (!shieldExp) {
                if (useItem.getItem() instanceof EShieldItem shieldItem) {
                    event.setCanceled(true);
                    shieldItem.applyCustomCooldown((Player) entity, useItem);
                }
            }
        }

        @SubscribeEvent
        public static void thornsHurt(ThornsHurtEvent event) {
            event.setCanceled(true);
            var user = event.getUser();
            var level = event.getLevel();
            var attacker = event.getAttacker();
            RandomSource randomsource = user.getRandom();
            Map.Entry<EquipmentSlot, ItemStack> entry = EnchantmentHelper.getRandomItemWith(Enchantments.THORNS, user);
            if (shouldHit(level, randomsource)) {
                if (attacker != null) attacker.hurt(user.damageSources().thorns(user), E$getDamage(level, randomsource));

                if (entry != null && !E$getDiarkriteItems(entry.getValue())) entry.getValue().hurtAndBreak(2, user, entity -> entity.broadcastBreakEvent(entry.getKey()));
            }
        }

        private static boolean E$getDiarkriteItems(ItemStack stack) {
            return stack.getItem() instanceof TieredItem tieredItem && tieredItem.getTier().equals(ETiers.DIARKRITE);
        }

        private static int E$getDamage(int pLevel, RandomSource pRandom) {
            return pLevel > 10 ? pLevel - 10 : 1 + pRandom.nextInt(4);
        }

        @SubscribeEvent
        public static void digSpeedAmplification(INMobEffectEvents.DigSpeedBonus event) {
            int defaultValue = event.getBonusSpeed();
            int netherStarHaste = 0;
            var entity = event.getEntity();
            if (entity instanceof LivingEntity living) {
                if (living.getActiveEffects().stream().findAny().isPresent()) {
                    for (MobEffectInstance effectInst : living.getActiveEffects()) {
                        if (effectInst != null && effectInst.getEffect() instanceof IElementusMobEffect effect) {
                            netherStarHaste = effect.getBonusDigSpeed() + effectInst.getAmplifier();
                        }
                    }
                }
            }
            event.setBonusSpeed(Math.max(defaultValue, netherStarHaste));
        }

        @SubscribeEvent
        public static void digSpeedAmplification(INMobEffectEvents.HasDigSpeedBonus event) {
            var entity = event.getEntity();
            boolean hasDigSpeed = false;
            if (entity instanceof LivingEntity living) {
                if (living.getActiveEffects().stream().findAny().isPresent()) {
                    for (MobEffectInstance effectInst : living.getActiveEffects()) {
                        if (effectInst != null && effectInst.getEffect() instanceof IElementusMobEffect effect) {
                            hasDigSpeed = effect.hasDigSpeed();
                        }
                    }
                }
            }
            if (event.hasBonus() || hasDigSpeed) {
                event.setHasBonus(true);
            }
        }
    }
}
