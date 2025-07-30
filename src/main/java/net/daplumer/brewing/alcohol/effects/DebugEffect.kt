package net.daplumer.brewing.alcohol.effects

import com.mojang.serialization.MapCodec
import net.daplumer.brewing.Brewing
import net.daplumer.brewing.alcohol.AlcoholEffect
import net.minecraft.entity.LivingEntity
import net.minecraft.network.codec.PacketCodec
import net.minecraft.world.World

object DebugEffect:AlcoholEffect {
    override fun getDuration() = 20*30

    override fun applyPreHangoverEffect(world: World?, duration: Int?, user: LivingEntity?): Boolean {
        Brewing.LOGGER.info("PreHangoverEffect Applied on tick " + world!!.time + " with duration " + duration)
        return true
    }

    override fun applyHangoverEffect(world: World?, duration: Int?, user: LivingEntity?) {
        Brewing.LOGGER.info("PostHangoverEffect Applied on tick " + world!!.time + " with duration " + duration)
    }

    override fun type(): AlcoholEffect.EffectType<out AlcoholEffect> = DebugEffectType
}
val DebugEffectType:AlcoholEffect.EffectType<DebugEffect> = AlcoholEffect.EffectType.register("debug", MapCodec.unit(DebugEffect), PacketCodec.unit(DebugEffect))