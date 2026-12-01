package arcane.client;

import arcane.entity.StormLordEntity;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.util.math.MathHelper;

/**
 * Модель Повелителя Бури с анимациями.
 * <ul>
 *     <li>Покой: копьё в руке, «дыхание», левая рука чуть отведена (в ней искрит буря).</li>
 *     <li>Замах каждой атаки — своя поза, к концу замаха руки дрожат от напряжения.</li>
 *     <li>После замаха — быстрый удар (взмах) и плавный возврат в покой.</li>
 * </ul>
 * Позы задаются углами: правая рука (P,Y,R), левая рука (P,Y,R), правая нога (P,R), левая нога (P,R).
 */
public class StormLordModel extends BipedEntityModel<StormLordRenderState> {

	private static final int R_P = 0, R_Y = 1, R_R = 2, L_P = 3, L_Y = 4, L_R = 5, RL_P = 6, RL_R = 7, LL_P = 8, LL_R = 9;
	private static final int N = 10;

	// Позы замаха (к концу замаха) для каждой атаки.
	private static final float[][] CAST = new float[5][];
	// Позы удара (сразу после замаха).
	private static final float[][] STRIKE = new float[5][];

	static {
		//                                       rP     rY     rR     lP     lY     lR    rlP    rlR    llP    llR
		CAST[StormLordEntity.CHAIN] = new float[]{-2.95f, 0.0f, 0.15f, -1.45f, 0.25f, 0.0f, -0.15f, 0.0f, 0.20f, 0.0f};
		STRIKE[StormLordEntity.CHAIN] = new float[]{-1.20f, 0.0f, 0.10f, -0.60f, 0.0f, -0.30f, -0.30f, 0.0f, 0.30f, 0.0f};

		CAST[StormLordEntity.METEORS] = new float[]{-0.30f, 0.0f, 2.50f, -0.30f, 0.0f, -2.50f, 0.0f, 0.10f, 0.0f, -0.10f};
		STRIKE[StormLordEntity.METEORS] = new float[]{-1.70f, 0.0f, 0.30f, -1.70f, 0.0f, -0.30f, -0.20f, 0.0f, 0.20f, 0.0f};

		CAST[StormLordEntity.SLAM] = new float[]{-2.80f, 0.0f, -0.25f, -2.80f, 0.0f, 0.25f, -0.10f, 0.05f, 0.10f, -0.05f};
		STRIKE[StormLordEntity.SLAM] = new float[]{-0.50f, 0.0f, -0.20f, -0.50f, 0.0f, 0.20f, -0.45f, 0.25f, 0.45f, -0.25f};

		CAST[StormLordEntity.CHARGE] = new float[]{0.70f, 0.0f, 0.20f, -1.50f, 0.30f, 0.0f, 0.35f, 0.0f, -0.35f, 0.0f};
		STRIKE[StormLordEntity.CHARGE] = new float[]{-1.65f, -0.20f, 0.0f, 0.40f, 0.0f, -0.20f, 0.50f, 0.0f, -0.50f, 0.0f};

		CAST[StormLordEntity.ORBS] = new float[]{-1.10f, 0.0f, 0.35f, -1.35f, 0.15f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f};
		STRIKE[StormLordEntity.ORBS] = new float[]{-0.90f, 0.0f, 0.30f, -1.75f, 0.0f, 0.0f, -0.10f, 0.0f, 0.10f, 0.0f};
	}

	public StormLordModel(ModelPart root) {
		super(root);
	}

	@Override
	public void setAngles(StormLordRenderState state) {
		super.setAngles(state);
		float t = state.age;

		// ---- Покой: дыхание и отведённая левая рука ----
		float breathe = MathHelper.sin(t * 0.09f);
		this.rightArm.pitch += breathe * 0.04f;
		this.rightArm.roll = 0.06f + breathe * 0.02f;
		this.leftArm.pitch += MathHelper.sin(t * 0.09f + 1.3f) * 0.05f;
		this.leftArm.roll = -0.18f - breathe * 0.05f;
		this.leftArm.yaw = 0.0f;
		this.rightLeg.roll = 0.0f;
		this.leftLeg.roll = 0.0f;

		int cast = clampAttack(state.castAttack);
		int release = clampAttack(state.releaseAttack);
		if (cast < 0 && release < 0) {
			return;
		}

		float[] rest = read();
		if (cast >= 0) {
			// ---- Замах ----
			float p = smooth(state.castProgress);
			float[] pose = CAST[cast].clone();
			if (cast == StormLordEntity.METEORS) {
				// Руки к небу, покачиваются как у заклинателя.
				float wobble = MathHelper.cos(t * 0.6662f) * 0.25f;
				pose[R_P] += wobble;
				pose[L_P] -= wobble;
			} else if (cast == StormLordEntity.ORBS) {
				pose[L_P] += MathHelper.sin(t * 0.5f) * 0.08f;
			}
			float[] out = lerp(p, rest, pose);
			if (state.castProgress > 0.7f) {
				// Напряжение перед ударом: руки дрожат.
				float shake = MathHelper.sin(t * 2.6f) * 0.06f * (state.castProgress - 0.7f) / 0.3f;
				out[R_P] += shake;
				out[L_P] -= shake;
			}
			write(out);
		} else {
			// ---- Удар: быстрый взмах из позы замаха в позу удара, затем возврат в покой ----
			float r = state.releaseProgress;
			float[] out;
			if (r < 0.2f) {
				out = lerp(smooth(r / 0.2f), CAST[release], STRIKE[release]);
			} else {
				out = lerp(smooth((r - 0.2f) / 0.8f), STRIKE[release], rest);
			}
			write(out);
		}
	}

	private static int clampAttack(int id) {
		return id >= 0 && id < CAST.length ? id : -1;
	}

	private static float smooth(float x) {
		float c = MathHelper.clamp(x, 0.0f, 1.0f);
		return c * c * (3.0f - 2.0f * c);
	}

	private static float[] lerp(float delta, float[] from, float[] to) {
		float[] out = new float[N];
		for (int i = 0; i < N; i++) {
			out[i] = MathHelper.lerp(delta, from[i], to[i]);
		}
		return out;
	}

	private float[] read() {
		float[] a = new float[N];
		a[R_P] = this.rightArm.pitch;
		a[R_Y] = this.rightArm.yaw;
		a[R_R] = this.rightArm.roll;
		a[L_P] = this.leftArm.pitch;
		a[L_Y] = this.leftArm.yaw;
		a[L_R] = this.leftArm.roll;
		a[RL_P] = this.rightLeg.pitch;
		a[RL_R] = this.rightLeg.roll;
		a[LL_P] = this.leftLeg.pitch;
		a[LL_R] = this.leftLeg.roll;
		return a;
	}

	private void write(float[] a) {
		this.rightArm.pitch = a[R_P];
		this.rightArm.yaw = a[R_Y];
		this.rightArm.roll = a[R_R];
		this.leftArm.pitch = a[L_P];
		this.leftArm.yaw = a[L_Y];
		this.leftArm.roll = a[L_R];
		this.rightLeg.pitch = a[RL_P];
		this.rightLeg.roll = a[RL_R];
		this.leftLeg.pitch = a[LL_P];
		this.leftLeg.roll = a[LL_R];
	}
}
