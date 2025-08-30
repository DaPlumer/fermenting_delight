package net.daplumer.brewers_delight.alcohol.effects.custom;

import com.mojang.serialization.MapCodec;
import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect;
import net.daplumer.brewers_delight.datagen.tools.Time;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import java.util.List;

import static net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect.translatable;

public record PestilenceEffect(float pestilenceRadius) implements AlcoholHalfEffect {
	public static final MapCodec<PestilenceEffect> CODEC = Codecs.rangedInclusiveFloat(0F,64F).fieldOf("radius").xmap(PestilenceEffect::new,PestilenceEffect::pestilenceRadius);
	public static final PacketCodec<RegistryByteBuf, PestilenceEffect> PACKET_CODEC = PacketCodecs.FLOAT.xmap(PestilenceEffect::new,PestilenceEffect::pestilenceRadius).cast();
	@Override
	public Serializer<? extends AlcoholHalfEffect> getSerializer() {
		return PESTILENCE;
	}
	public static PestilenceEffect of(float pestilenceRadius){
		return new PestilenceEffect(pestilenceRadius);
	}

	@Override
	public boolean applyEffect(AlcoholEffectContext context) {
		PestilenceCloudEntity cloud = new PestilenceCloudEntity(context.user().getWorld(), context.duration());
		cloud.setRadius(pestilenceRadius);
		cloud.setVelocity(context.user().getVelocity().getHorizontal());

		return true;
	}

	@Override
	public List<MutableText> getTooltipText() {return List.of(translatable("pestilence").withColor(Colors.GRAY));}

	public static class PestilenceCloudEntity extends Entity{
		private static final float DEFAULT_RADIUS = 8F;
		private static final int DEFAULT_DURATION = Time.MINECRAFT_DAY;
		private static final TrackedData<Float> RADIUS = DataTracker.registerData(PestilenceCloudEntity.class, TrackedDataHandlerRegistry.FLOAT);
		private int remainingDuration;




		public PestilenceCloudEntity(EntityType<PestilenceCloudEntity> type, World world){
			super(type, world);
			remainingDuration = DEFAULT_DURATION;
		}
		public PestilenceCloudEntity(World world, int duration) {
			super(BrewersDelight.PESTILENCE_CLOUD, world);
			remainingDuration = duration;
		}

		@Override
		public boolean hasNoGravity() {return true;}

		@Override
		protected void initDataTracker(DataTracker.Builder builder) {
			builder.add(RADIUS,DEFAULT_RADIUS);
		}
		@Override public boolean damage(ServerWorld world, DamageSource source, float amount) {return false;}

		@Override
		protected void readCustomData(ReadView view) {
			remainingDuration = view.getInt("duration", DEFAULT_DURATION);
		}
		@Override
		protected void writeCustomData(WriteView view) {
		}
		public int getDuration() {
			return this.remainingDuration;
		}

		public void setDuration(int duration) {
			this.remainingDuration = duration;
		}


		public float getRadius() {
			return this.getDataTracker().get(RADIUS);
		}
		public void setRadius(float radius) {
			if (!this.getWorld().isClient) {
				this.getDataTracker().set(RADIUS, MathHelper.clamp(radius, 0.0F, 32.0F));
			}
		}

		@Override
		public void tick() {
			super.tick();
			if (getWorld() instanceof ServerWorld serverWorld){
				serverTick(serverWorld);
			} else {
				spawnParticles();
			}
		}

		private void spawnParticles(){
			float radius = getRadius();
			if(this.random.nextBoolean()){
				ParticleEffect particleEffect = ParticleTypes.ASH;
				int particles = MathHelper.ceil((float) Math.PI * radius * radius);
				for (int i = 0; i < particles; i++){
					float angle = this.random.nextFloat() * (float) (Math.PI * 2);
					float magnitude = MathHelper.sqrt(this.random.nextFloat()) * radius;
					double X = this.getX() + MathHelper.cos(angle) * magnitude;
					double Y = this.getY();
					double Z = this.getZ() + MathHelper.sin(angle) * magnitude;
					getWorld().addImportantParticleClient(particleEffect, X,Y,Z,(0.5 - this.random.nextDouble()) * 0.15, 0.01F, (0.5 - this.random.nextDouble()) * 0.15);
				}
			}
		}
		private void serverTick(ServerWorld world){
			float radius = getRadius();
			float radiusSquared = radius * radius;
			int minX = MathHelper.floor(getX() - radius);
			int maxX = MathHelper.ceil(getX() + radius);
			int minZ = MathHelper.floor(getZ() - radius);
			int maxZ = MathHelper.ceil(getZ() + radius);
			for(int x = minX; x <= maxX; x++){
				for (int z = minZ; z <= maxZ; z++){
					for (int y = getBlockY() - 1; y <= getBlockY() + 1; y++){
						BlockPos pos = new BlockPos(x,y,z);
						if(pos.toCenterPos().subtract(getPos()).lengthSquared() <= radiusSquared){
							BlockState state = world.getBlockState(pos);
							if(state.isIn(BlockTags.BEE_GROWABLES)) applyPestilence(world,pos);
						}
					}
				}
			}
		}
		private void applyPestilence(ServerWorld world, BlockPos pos){
			world.setBlockState(pos, Blocks.DEAD_BUSH.getDefaultState());

		}
	}
}
