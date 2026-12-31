package net.nokunami.elementus.common.catalystCore.ability.rewrite;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.nokunami.elementus.common.catalystCore.ability.AbstractAbility;
import net.nokunami.elementus.common.registry.ERegistries;

import java.util.ArrayList;
import java.util.List;

public class NewAbilityInstance {
    private AbstractAbility ability;
    private boolean selected;
    private boolean addToGUI;

    public NewAbilityInstance(AbstractAbility abstractAbility) { ability = abstractAbility; }

    public AbstractAbility getAbility() { return ability; }

    public boolean match(AbstractAbility abstractAbility) { return ability.equals(abstractAbility); }

    public boolean isSelected() { return selected; }
    public boolean isAddToGUI() { return addToGUI; }

    public NewAbilityInstance setSelected(boolean b) { selected = b; return this; }
    public NewAbilityInstance setAddToGui(boolean b) { addToGUI = b; return this; }

    public CompoundTag save() {
        var tag = new CompoundTag();
        tag.putString("Id", ability.getAsString());
        tag.putBoolean("Selected", selected);
        tag.putBoolean("addToGui", addToGUI);
        return tag;
    }
    public NewAbilityInstance(CompoundTag tag) {
        ability = ERegistries.getAbility(tag.getString("Id"));
        selected = tag.getBoolean("Selected");
        addToGUI = tag.getBoolean("addToGui");
    }

    public static NewAbilityInstance fromNetwork(FriendlyByteBuf buf) { return new NewAbilityInstance(buf); }
    protected NewAbilityInstance(FriendlyByteBuf buf) {
        ability = ERegistries.getAbility(buf.readUtf());
        selected = buf.readBoolean();
        addToGUI = buf.readBoolean();
    }

    public static void toNetwork(FriendlyByteBuf buf, NewAbilityInstance instance) {
        buf.writeUtf(instance.ability.getAsString());
        buf.writeBoolean(instance.isSelected());
        buf.writeBoolean(instance.isAddToGUI());
    }
}