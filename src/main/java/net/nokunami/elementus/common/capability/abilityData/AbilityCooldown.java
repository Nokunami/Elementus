package net.nokunami.elementus.common.capability.abilityData;

import net.minecraft.network.FriendlyByteBuf;
import net.nokunami.elementus.common.catalystCore.ability.rewrite.NewAbilityInstance;
import net.nokunami.elementus.common.registry.ERegistries;

public class AbilityCooldown {
    private int totalTicks;
    private int ticks;
    private int charge;
    private int chargeAmount;

    public AbilityCooldown() { }

    public AbilityCooldown(int cd, int tks, int ca) {
        totalTicks = cd;
        ticks = tks;
        charge = 1;
        chargeAmount = ca;
    }

    public int getTotalTicks() { return totalTicks; }
    public void setTotalTicks(int i) { totalTicks = i; }

    public int getTicks() { return ticks; }
    public void setTicks(int i) { ticks = i; }

    public int getCharge() { return charge; }
    public void setCharge(int i) { charge = i; }
    public int getChargeAmount() { return chargeAmount; }
    public void setChargeAmount(int i) { chargeAmount = i; }

    public void decrement() { decrement(1); }
    public void decrement(int i) {
        setTicks(getTicks() - i);
        if (getTicks() <= 0) {
            if (getCharge() > 1) {
                setTicks(getTotalTicks());
                setCharge(getCharge() - 1);
            } else {
                setCharge(0);
            }
        }
    }

    public float getCooldownPercent() { return ticks == 0 ? 0 : ticks / (float) totalTicks; }

    public static AbilityCooldown fromNetwork(FriendlyByteBuf buf) { return new AbilityCooldown(buf); }
    private AbilityCooldown(FriendlyByteBuf buf) {
        totalTicks = buf.readInt();
        ticks = buf.readInt();
        charge = buf.readInt();
        chargeAmount = buf.readInt();
    }

    public static void toNetwork(FriendlyByteBuf buf, AbilityCooldown instance) {
        buf.writeInt(instance.totalTicks);
        buf.writeInt(instance.ticks);
        buf.writeInt(instance.charge);
        buf.writeInt(instance.chargeAmount);
    }
}