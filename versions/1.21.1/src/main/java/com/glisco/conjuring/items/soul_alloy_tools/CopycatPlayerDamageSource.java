package com.glisco.conjuring.items.soul_alloy_tools;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.player.Player;

public class CopycatPlayerDamageSource extends DamageSource {

    private boolean pierceArmor = false;

    public CopycatPlayerDamageSource(Player source) {
        super(source.level().damageSources().playerAttack(source).typeHolder(), source);
    }

    public CopycatPlayerDamageSource pierceArmor() {
        this.pierceArmor = true;
        return this;
    }

    public boolean isArmorPiercing() {
        return this.pierceArmor;
    }

    @Override
    public boolean is(TagKey<DamageType> tag) {
        if (this.pierceArmor) {
            if (tag == DamageTypeTags.BYPASSES_ARMOR) return true;
            if (tag == DamageTypeTags.BYPASSES_EFFECTS) return true;
        }

        return super.is(tag);
    }
}
