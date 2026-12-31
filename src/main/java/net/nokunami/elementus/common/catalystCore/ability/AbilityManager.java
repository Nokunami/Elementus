package net.nokunami.elementus.common.catalystCore.ability;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.*;
import net.nokunami.elementus.Elementus;
import net.nokunami.elementus.api.IAbilitySupplier;
import net.nokunami.elementus.common.capability.abilityData.AbilityData;
import net.nokunami.elementus.common.catalystCore.ability.rewrite.AbilityGroup;
import net.nokunami.elementus.common.catalystCore.ability.rewrite.NewAbilityData;
import net.nokunami.elementus.common.catalystCore.ability.rewrite.NewAbilityInstance;
import net.nokunami.elementus.common.network.ENet;
import net.nokunami.elementus.common.network.client.ability.AbilityListSyncS2CPacket;
import net.nokunami.elementus.common.network.client.ability.SyncAbilitySelectionS2CPacket;
import net.nokunami.elementus.common.registry.EGameRules;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static net.nokunami.elementus.api.util.AttributeUtil.attributeUtil;

public class AbilityManager {
    public static final UUID castMoveSpeedUUID = UUID.fromString("e644db8d-dedb-45e5-b153-c63dc482dd65");
    public static final AttributeModifier CASTING_MOVEMENT_SPEED = new AttributeModifier(castMoveSpeedUUID, "Casting Speed Movement", -0.3D, AttributeModifier.Operation.MULTIPLY_TOTAL);

    private static NewAbilityData abilityData(LivingEntity entity) { return NewAbilityData.instance(entity); }

    public static void onKeyPress(ServerPlayer player) {
//        var data = AbilityData.instance(player);
//        var level = player.level();
//
//        data.setCastKeyDown(true);
//        if (EGameRules.isDebugModeOn(level))
//            player.sendSystemMessage(Component.literal("Cast Start"));
//            logStartCast();
//        if (data.getAbilityStorage().isEmpty()) {
//        if (data.getAbilityStorageNew().isEmpty()) {
//            if (data.isCastTicking()) data.setCastTicking(false);
//            return;
//        }
//        data.onCastStart();
        var data = abilityData(player);
        var cast = data.getCastManager();
        data.onStartCast();
    }

    public static void onKeyRelease(ServerPlayer player) {
//        var data = AbilityData.instance(player);
//        var level = player.level();
//
//        data.setCastKeyDown(false);
//        if (EGameRules.isDebugModeOn(level))
////            player.sendSystemMessage(Component.literal("Cast Stop"));
//            logStopCast();
////        if (data.getAbilityStorage().isEmpty()) {
//        if (data.getAbilityStorageNew().isEmpty()) {
//            if (data.isCastTicking()) data.setCastTicking(false);
//            return;
//        }
//        data.onCastStop();
        var data = abilityData(player);
        var cast = data.getCastManager();
        data.onStopCast();
    }

    public static void onCancel(ServerPlayer player) {
//        var data = AbilityData.instance(player);
//        var level = player.level();
//
//        if (data.isCastKeyDown()) {
//            data.setCastKeyDown(false);
//            if (data.isCastTicking()) data.setCastTicking(false);
////            if (data.getAbilityStorage().isEmpty()) {
//            if (data.getAbilityStorageNew().isEmpty()) return;
//
//            data.onCastStop();
//            if (EGameRules.isDebugModeOn(level))
////                player.sendSystemMessage(Component.literal("Cast Canceled"));
//                logCancelCast();
//        }
    }

    public static void onServerCastStart(AbilityData data, Level level) {
        var entity = data.getEntity();
        boolean castState = false;

//        if (!data.getAbilities().isEmpty()) {
//            int selection = Mth.clamp(data.getSelection(), 0, data.getAbilities().size() - 1);
//            data.setCurrentAbility(data.getAbilities().get(selection));
//            var ability = ERegistries.getAbility(data.getCurrentAbilityId());
//
//            if (ability.isReadyToCast(entity)) {
//                ability.onCastStart(entity, level);
//                if (ability.isTriggered()) {
//                    ability.castAbility(entity, level, data);
//                    ability.onCastStop(entity, level, data);
//                    data.addCooldown(ability);
//                } else {
//                    castState = true;
//                    data.setCastKeyDown(castState);
//                    data.setCastTicking(true);
//                }
//            } else {
//                entity.displayClientMessage(ability.failedCastMessage(entity, ability), true);
//            }
//            if (ability.getType().movementSpeedPenalty() || ability.getCastDuration() > 0)
//                attributeUtil(entity, Attributes.MOVEMENT_SPEED).addTransient(CASTING_MOVEMENT_SPEED);
//
//            ENet.sendTo(entity, new SyncCastStateS2CPacket(castState, ability.getCastDuration()));
//        }
        var ability = data.getStoredAbility();

        if (ability != null) {
            if (ability.isReadyToCast(entity) && ability.getPreCast() > 0)
                attributeUtil(entity, Attributes.MOVEMENT_SPEED).addTransient(CASTING_MOVEMENT_SPEED);
        }
    }

    public static void onServerCastStop(ServerPlayer player) {
//        var data = AbilityData.instance(player);
//        var level = player.level();
//        var ability = data.getStoredAbility();
//        boolean shouldAddCooldown = false;

//        data.setCastKeyDown(false);
//        if (EGameRules.isDebugModeOn(level)) player.sendSystemMessage(Component.literal("cancel test"));
//        if (ability.isTriggered()) return;
//
//        ENet.sendTo(player, new SyncCastStateS2CPacket(false, 0));
//        if (!data.isOnCooldown(ability) && player.isAlive()) {
//            if (ability.castOnTick(data.getCastTick()) && !data.isCastKeyDown()) {
//                ability.onCastStop(player, level, data);
//                shouldAddCooldown = ability.castAbility(player, level, data);
//            }
//        }
//        data.setCastTicking(false);
//        data.setCastTick(0);
//        attributeUtil(player, Attributes.MOVEMENT_SPEED).removeModifier(castMoveSpeedUUID);
//        if (shouldAddCooldown) data.addCooldown(ability);

//        attributeUtil(player, Attributes.MOVEMENT_SPEED).removeModifier(castMoveSpeedUUID);
//        if (data.getAbilityStorage().isEmpty()) {
//            if (data.isCastKeyDown()) data.setCastKeyDown(false);
//            if (data.isCastTicking()) data.setCastTicking(false);
//            return;
//        }
//        data.setCastKeyDown(false);
//        data.setCastTicking(false);
    }

    public static void sync(LivingEntity entity, Level level) {
        if (level.isClientSide()) return;

//        List<NewAbilityInstance> tempList = new ArrayList<>();
        List<AbilityGroup> tempList = new ArrayList<>();
        var data = abilityData(entity);
        List<EquipmentSlot> slots = List.of(
                EquipmentSlot.HEAD,
                EquipmentSlot.CHEST,
                EquipmentSlot.LEGS,
                EquipmentSlot.FEET,
                EquipmentSlot.OFFHAND,
                EquipmentSlot.MAINHAND
        );

        for (EquipmentSlot slot : slots) {
            var itemStack = entity.getItemBySlot(slot);
            var item = itemStack.getItem();
            if (item instanceof Equipable equipable) {
                if (equipable.getEquipmentSlot() == slot && item instanceof IAbilitySupplier supplier)
                    tempList.add(group(supplier.getAbilities(itemStack), data));
            } else {
                if (item instanceof IAbilitySupplier supplier)
                    tempList.add(group(supplier.getAbilities(itemStack), data));
            }
        }

//        data.addToStorage(tempListNew);
//        data.addToStorage1(tempList);
//        data.getAbilityStorageNew().addAbilityInstances(tempList);
//        data.addToStorage2(tempList);
//        data.scroll(data.getPrevSelection(), data.getSelection());
//        if (entity instanceof ServerPlayer serverPlayer) ENet.sendTo(serverPlayer, new AbilityListSyncS2CPacket(data.getAbilityStorageNew()));

//        data.addAbilitiesToStorage(tempList);
        data.addGroup(tempList);
        if (entity instanceof ServerPlayer serverPlayer) ENet.sendTo(serverPlayer, new AbilityListSyncS2CPacket(data.getStorage()));
    }

    public static AbilityGroup group(List<AbstractAbility> abilities, NewAbilityData data) {
        List<NewAbilityInstance> list = new ArrayList<>();
        abilities.forEach(ability -> list.add(new NewAbilityInstance(ability).setAddToGui(ability.showOnClient(data.getCooldowns()))));
        return new AbilityGroup(list);
    }

    public static void sync(ServerPlayer player) {
//        var inst = AbilityData.instance(player);
//        inst.getCooldowns().sync(player);
//        inst.sync();
//        ENet.sendTo(player, new SyncAbilitySelectionS2CPacket(inst));
        var data = NewAbilityData.instance(player);
        data.sync();
    }

    public static void onHurt(LivingHurtEvent event) {
        var data = abilityData(event.getEntity());
        var cooldowns = data.getCooldowns();
        for (PassiveAbility passive : data.getStorage().getPassives()) {
            if (!cooldowns.isOnCooldown(passive)) {
                passive.onHurtEvent(event);
                if (passive.applyCooldown(data, CooldownReason.HURT))
                    data.addCooldown(passive);
            }
        }
    }
    public static void onDamage(LivingDamageEvent event) {
        var data = abilityData(event.getEntity());
        var cooldowns = data.getCooldowns();
        for (PassiveAbility passive : data.getStorage().getPassives()) {
            if (!cooldowns.isOnCooldown(passive)) {
                passive.onDamageEvent(event);
                if (passive.applyCooldown(data, CooldownReason.DAMAGE))
                    data.addCooldown(passive);
            }
        }
    }
    public static void onDeath(LivingDeathEvent event) {
        var data = abilityData(event.getEntity());
        var cooldowns = data.getCooldowns();
        for (PassiveAbility passive : data.getStorage().getPassives()) {
            if (!cooldowns.isOnCooldown(passive)) {
                passive.onDeathEvent(event);
                if (passive.applyCooldown(data, CooldownReason.DEATH))
                    data.addCooldown(passive);
            }
        }
    }
    public static void onEffect(MobEffectEvent event) {
        var data = abilityData(event.getEntity());
        var cooldowns = data.getCooldowns();
        for (PassiveAbility passive : data.getStorage().getPassives()) {
            if (!cooldowns.isOnCooldown(passive)) {
                passive.onEffectEvent(event);
                if (passive.applyCooldown(data, CooldownReason.EFFECT))
                    data.addCooldown(passive);
            }
        }
    }

    public static void tick(LivingEvent.LivingTickEvent event) { abilityData(event.getEntity()).tick(); }

    public static void selectAbility(LivingEntity entity, int scrollAmount) {
        var data = abilityData(entity);

        int selection = Mth.clamp(data.getStorage().getSelected() + scrollAmount, 0, data.getStorage().getSelectableAbilityCount());
        data.scroll(data.getStorage().getPrevSelected(), selection);

        if (entity instanceof ServerPlayer player) {
            ENet.sendTo(player, new SyncAbilitySelectionS2CPacket(data));
            if (EGameRules.isDebugModeOn(entity.level())) {
                player.sendSystemMessage(Component.literal(String.valueOf(data.getStorage().getSelected())));
            }
        }
    }

    public static void logStartCast() { Elementus.LOGGER.info("cast start"); }
    public static void logStopCast() { Elementus.LOGGER.info("cast stop"); }
    public static void logCancelCast() { Elementus.LOGGER.info("cast cancelled"); }
    public static void logCastStateSwitch(CastState s) { Elementus.LOGGER.info("cast state -> {}", s); }
}
