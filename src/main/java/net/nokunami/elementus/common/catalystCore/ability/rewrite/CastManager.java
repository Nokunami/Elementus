package net.nokunami.elementus.common.catalystCore.ability.rewrite;

import net.minecraft.nbt.CompoundTag;
import net.nokunami.elementus.common.catalystCore.ability.AbstractAbility;
import net.nokunami.elementus.common.catalystCore.ability.CooldownReason;
import net.nokunami.elementus.common.registry.ERegistries;

import javax.annotation.Nullable;

public class CastManager {
    private boolean castKeyState = false;
    private boolean shouldTickCast = false;
    private int preCast;
    private int castTicks;
    @Nullable
    private AbstractAbility selectedAbility = null;

    public boolean getCastState() { return castKeyState; }
    public boolean isCastTicking() { return shouldTickCast; }
    @Nullable public AbstractAbility getAbility() { return selectedAbility; }
    public int getPreCast() { return preCast; }
    public int getCastTicks() { return castTicks; }

    public void setCastState(boolean b) { castKeyState = b; }
    public void setCastTicking(boolean b) { shouldTickCast = b; }
    public void setPreCast(int i) { preCast = i; }
    public void setCastTicks(int i) { castTicks = i; }
    public void setAbility(@Nullable AbstractAbility ability) { selectedAbility = ability; }

    // For players only
    public void startClientCast() { }
    // For players only
    public void stopClientCast() { }

    public void startServerCast(NewAbilityData data) {
        var entity = data.getEntity();
        var level = entity.level();
        var storage = data.getStorage();
        var cooldowns = data.getCooldowns();

        var selected = storage.getSelectedAbility();
        if (selected != null && !castKeyState) {
            if (selected.isReadyToCast(entity)) {
                selected.onCastStart(entity, level, data);
            }
        }
        setCastState(true);
    }

    public void stopServerCast(NewAbilityData data) {
        setCastState(false);
    }

    public void triggerTickingCast(NewAbilityData data) {
        var entity = data.getEntity();
        var level = entity.level();
        var storage = data.getStorage();
        var cooldowns = data.getCooldowns();

        var selected = storage.getSelectedAbility();
        if (selected == null || selected.isReadyToCast(entity)) return;
        if (preCast++ >= selected.getPreCast()) setCastTicking(true);
    }

    public void triggerCooldown(NewAbilityData data) {

    }

    public void tick(NewAbilityData data) {
        var storage = data.getStorage();
        var cooldown = data.getCooldowns();
        var entity = data.getEntity();
        storage.getPassives().forEach(passive -> {
            if (!cooldown.isOnCooldown(passive)) {
                passive.onCastTick(entity, entity.level());
                if (passive.applyCooldown(data, CooldownReason.TICK))
                    data.addCooldown(passive);
            }
        });
    }

    public void save(CompoundTag tag) {
        var cTag = new CompoundTag();
        cTag.putBoolean("CastState", castKeyState);
        cTag.putBoolean("TickCast", shouldTickCast);
//        cTag.putInt("PreCast", preCast);
//        cTag.putInt("CastTicks", castTicks);
        if (selectedAbility != null)
            cTag.put("SelectedAbility", selectedAbility.saveAsTag());
        tag.put("CastManager", cTag);
    }
    public void load(CompoundTag tag) {
        var cTag = (CompoundTag) tag.get("CastManager");
        if (cTag != null) {
            castKeyState = cTag.getBoolean("CastState");
            shouldTickCast = cTag.getBoolean("TickCast");
//            preCast = cTag.getInt("PreCast");
//            castTicks = cTag.getInt("CastTicks");
            if (cTag.contains("SelectedAbility"))
                selectedAbility = ERegistries.getAbility(cTag.getString("SelectedAbility"));
        }
    }
}