package arcane.client;

import arcane.ArcaneMod;
import arcane.entity.StormLordEntity;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.util.Identifier;

/**
 * Повелитель Бури: человекоподобная модель (без «зомби-рук») со своими анимациями атак
 * и текстурой грозовой брони. Размер задаётся атрибутом SCALE у сущности.
 */
public class StormLordRenderer extends BipedEntityRenderer<StormLordEntity, StormLordRenderState, StormLordModel> {
	private static final Identifier TEXTURE = ArcaneMod.id("textures/entity/storm_lord.png");

	public StormLordRenderer(EntityRendererFactory.Context context) {
		super(context, new StormLordModel(context.getPart(EntityModelLayers.ZOMBIE)), 0.5f);
	}

	@Override
	public StormLordRenderState createRenderState() {
		return new StormLordRenderState();
	}

	@Override
	public void updateRenderState(StormLordEntity entity, StormLordRenderState state, float tickDelta) {
		super.updateRenderState(entity, state, tickDelta);
		state.castAttack = entity.getAnimAttack();
		state.castProgress = entity.getCastProgress(tickDelta);
		state.releaseAttack = entity.getReleaseAttack();
		state.releaseProgress = entity.getReleaseProgress(tickDelta);
	}

	@Override
	public Identifier getTexture(StormLordRenderState state) {
		return TEXTURE;
	}
}
