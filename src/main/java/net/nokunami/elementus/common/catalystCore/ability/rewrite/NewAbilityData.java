package net.nokunami.elementus.common.catalystCore.ability.rewrite;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.nokunami.elementus.common.capability.abilityData.AbilityDataCap;
import net.nokunami.elementus.common.capability.abilityData.CooldownData;
import net.nokunami.elementus.common.catalystCore.ability.AbilityManager;
import net.nokunami.elementus.common.catalystCore.ability.AbstractAbility;
import net.nokunami.elementus.common.network.ENet;
import net.nokunami.elementus.common.network.client.ability.AbilityListSyncS2CPacket;
import net.nokunami.elementus.common.network.client.ability.SyncAbilitySelectionS2CPacket;

import java.util.List;

public class NewAbilityData {
    private ServerPlayer serverPlayer;
    private LivingEntity livingEntity;
    private CooldownData cooldowns = new CooldownData();
    private NewAbilityStorage storage = new NewAbilityStorage();
    private CastManager castManager = new CastManager();

    public NewAbilityData() { }

    public NewAbilityData(LivingEntity entity) {
        livingEntity = entity;
        if (entity instanceof ServerPlayer player) serverPlayer = player;
    }

    public LivingEntity getEntity() { return livingEntity; }
    public void setPlayer(ServerPlayer player) { serverPlayer = player; }

    public CooldownData getCooldowns() { return cooldowns; }
    public NewAbilityStorage getStorage() { return storage; }
    public CastManager getCastManager() { return castManager; }

    public void addCooldown(AbstractAbility abstractAbility) {
//        int cooldown = playerInstaBuild(livingEntity) ? 10 : abstractAbility.getCooldown();
//        getCooldowns().addCooldown(abstractAbility.getAsString(), cooldown, abstractAbility.getCharges());
//        if (livingEntity instanceof ServerPlayer player) {
//            ENet.sendTo(player, new CACooldownSyncS2CPacket(abstractAbility.getAsString(), cooldown, abstractAbility.getCharges()));
//            AbilityManager.sync(livingEntity, livingEntity.level());
//        }
        var abilityInst = storage.getGroup(abstractAbility);
        if (abilityInst != null) {
            if (abilityInst.size() > 1 && abstractAbility.properties().triggersGroupCooldown())
                cooldowns.addCooldownToGroup(abstractAbility, abilityInst, livingEntity);
            else
                cooldowns.addCooldown(abstractAbility, livingEntity);
        }
        if (serverPlayer != null)
            cooldowns.sync(serverPlayer);
        AbilityManager.sync(livingEntity, livingEntity.level());
    }

//    public void addAbilities(List<AbstractAbility> abilities) {
//        List<NewAbilityInstance> temp = new ArrayList<>();
//        abilities.forEach(ability -> {
//            temp.add(new NewAbilityInstance(ability)
//                    .setAddToGui(ability.showOnClient(cooldowns))
//            );
//        });
//        storage.add(temp);
//    }
    public void addGroup(List<AbilityGroup> groups) { storage.add(groups); }

//    public void addAbilitiesToStorage(List<NewAbilityInstance> abilities) { storage.add(abilities); }

    public void scroll(int prev, int next) {
        storage.select(prev, next);
//        if (storageNew.selected() != null) abilityInstance.setAbility(storageNew.selected());
    }

    public void sync() {
        if (serverPlayer != null) {
            getCooldowns().sync(serverPlayer);
            ENet.sendTo(serverPlayer, new AbilityListSyncS2CPacket(getStorage()));
            ENet.sendTo(serverPlayer, new SyncAbilitySelectionS2CPacket(this));
        }
    }

    public void onStartCast() {
        castManager.startServerCast(this);
    }

    public void onStopCast() {
        castManager.stopServerCast(this);
    }

    public void tick() {
        cooldowns.tick(livingEntity);
        castManager.tick(this);
    }

    public void save(CompoundTag compoundTag) {
        cooldowns.save(compoundTag);
        storage.save(compoundTag);
        castManager.save(compoundTag);
    }
    public void load(CompoundTag compoundTag) {
        cooldowns.load(compoundTag);
        storage.load(compoundTag);
        castManager.load(compoundTag);
    }
    public void copy(NewAbilityData oldData) {
        cooldowns = oldData.cooldowns;
        storage = oldData.storage;
        castManager = oldData.castManager;
    }

    public static NewAbilityData instance(LivingEntity entity) {
        var cap = entity.getCapability(AbilityDataCap.CAP);
        var opt = cap.resolve();
        if (cap.isPresent()) {
            if (opt.isEmpty()) return new NewAbilityData(entity);
            var data = opt.get();
            if (entity instanceof ServerPlayer player) {
                data.setPlayer(player);
                return data;
            }
            return data;
        }
        return new NewAbilityData(entity);
    }
}