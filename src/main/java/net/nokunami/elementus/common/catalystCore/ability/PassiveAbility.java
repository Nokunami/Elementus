package net.nokunami.elementus.common.catalystCore.ability;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.nokunami.elementus.common.catalystCore.ability.rewrite.NewAbilityData;

import static net.nokunami.elementus.Elementus.modLoc;

public abstract class PassiveAbility extends AbstractAbility {

    @Override public AbilityProperties properties() { return new AbilityProperties(0); }

    public void onHurtEvent(LivingHurtEvent event) { }
    public void onDamageEvent(LivingDamageEvent event) { }
    public void onDeathEvent(LivingDeathEvent event) { }
    public void onEffectEvent(MobEffectEvent event) { }

    @Override public final boolean isReadyToCast(LivingEntity entity) { return false; }

    public boolean applyCooldown(NewAbilityData data, CooldownReason reason) { return false; }
}