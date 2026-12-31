package net.nokunami.elementus.common.catalystCore.ability;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.nokunami.elementus.common.capability.abilityData.AbilityData;
import net.nokunami.elementus.common.capability.abilityData.CooldownData;
import net.nokunami.elementus.common.registry.ERegistries;

public class AbilityStorageInstance {
    private final AbstractAbility ability;
    private ItemStack source;
    private boolean selected;
    private boolean addToGUI;

    public AbilityStorageInstance(AbstractAbility abstractAbility) { ability = abstractAbility; }

    public AbilityStorageInstance(AbstractAbility abstractAbility, ItemStack stack) {
        this(abstractAbility);
        source = stack;
    }

    public AbilityStorageInstance(AbstractAbility abstractAbility, boolean isSelected, boolean shouldAddToGUI) {
        this(abstractAbility);
        selected = isSelected;
        addToGUI = shouldAddToGUI;
    }
    public AbilityStorageInstance(AbstractAbility abstractAbility, int i, AbilityData data) {
        this(abstractAbility);
        selected = i == data.getSelection();
        addToGUI = abstractAbility.showOnClient(data.getCooldowns());
    }

    public AbstractAbility getAbility() { return ability; }
    public ItemStack getSource() { return source; }
    public boolean isSelected() { return selected; }
    public boolean addToGUI() { return addToGUI; }

    public AbilityStorageInstance setSelected(boolean b) { selected = b; return this; }
    public AbilityStorageInstance shouldAddToGui(boolean b) { addToGUI = b; return this; }

    public boolean matchSource(AbilityStorageInstance instance) {
        return source != null && instance.source != null && source.is(instance.source.getItem());
    }

    public CompoundTag save() {
        var tag = new CompoundTag();
        if (source != null)
            tag.put("SourceStack", source.save(tag));
        tag.putString("Id", ability.getAsString());
        tag.putBoolean("Selected", isSelected());
        return tag;
    }
    public AbilityStorageInstance(CompoundTag tag) {
        if (tag.contains("SourceStack"))
            source = ItemStack.of(tag.getCompound("SourceStack"));
        ability = ERegistries.getAbility(tag.getString("Id"));
        selected = tag.getBoolean("Selected");
    }

    public static AbilityStorageInstance fromNetwork(FriendlyByteBuf buf) { return new AbilityStorageInstance(buf); }
    public AbilityStorageInstance(FriendlyByteBuf buf) {
        ability = ERegistries.getAbility(buf.readUtf());
        source = buf.readItem();
        selected = buf.readBoolean();
        addToGUI = buf.readBoolean();
    }

    public static void toNetwork(FriendlyByteBuf buf, AbilityStorageInstance instance) { instance.toNetwork(buf); }
    public void toNetwork(FriendlyByteBuf buf) {
        buf.writeUtf(getAbility().getAsString());
        buf.writeItem(source);
        buf.writeBoolean(selected);
        buf.writeBoolean(addToGUI);
    }
}