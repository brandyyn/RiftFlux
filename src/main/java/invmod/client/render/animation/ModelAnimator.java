package invmod.client.render.animation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.client.model.ModelRenderer;

public class ModelAnimator<T extends Enum<T>> {
	private final List<PartState> parts;
	private float animationPeriod;

	public ModelAnimator() {
		this(1.0F);
	}

	public ModelAnimator(float animationPeriod) {
		this.animationPeriod = animationPeriod;
		this.parts = new ArrayList<PartState>(1);
	}

	public ModelAnimator(Map<T, ModelRenderer> modelParts, Animation<T> animation) {
		this.animationPeriod = animation.getAnimationPeriod();
		this.parts = new ArrayList<PartState>(animation.getSkeletonType().getEnumConstants().length);
		for (Map.Entry<T, ModelRenderer> entry : modelParts.entrySet()) {
			List<KeyFrame> keyFrames = animation.getKeyFramesFor(entry.getKey());
			if (keyFrames != null) {
				this.parts.add(new PartState(entry.getValue(), keyFrames));
			}
		}
	}

	public void addPart(ModelRenderer part, List<KeyFrame> keyFrames) {
		if (validate(keyFrames)) {
			this.parts.add(new PartState(part, keyFrames));
		}
	}

	public void clearParts() {
		this.parts.clear();
	}

	public void updateAnimation(float newTime) {
		for (int partIndex = 0; partIndex < this.parts.size(); partIndex++) {
			PartState entry = this.parts.get(partIndex);
			int prevIndex = entry.previousIndex;
			List<KeyFrame> keyFrames = entry.keyFrames;
			KeyFrame prevFrame = (KeyFrame) keyFrames.get(prevIndex++);
			KeyFrame nextFrame = null;

			if (prevFrame.getTime() <= newTime) {
				for (; prevIndex < keyFrames.size(); prevIndex++) {
					KeyFrame keyFrame = (KeyFrame) keyFrames.get(prevIndex);
					if (newTime < keyFrame.getTime()) {
						nextFrame = keyFrame;
						prevIndex--;
						break;
					}

					prevFrame = keyFrame;
				}

				if (prevIndex >= keyFrames.size()) {
					prevIndex = keyFrames.size() - 1;
					nextFrame = (KeyFrame) keyFrames.get(0);
				}
			} else {
				for (prevIndex = 0; prevIndex < keyFrames.size(); prevIndex++) {
					KeyFrame keyFrame = (KeyFrame) keyFrames.get(prevIndex);
					if (newTime < keyFrame.getTime()) {
						nextFrame = keyFrame;
						prevIndex--;
						prevFrame = (KeyFrame) keyFrames.get(prevIndex);
						break;
					}
				}
			}
			entry.previousIndex = prevIndex;
			interpolate(prevFrame, nextFrame, newTime, entry.model);
		}
	}

	private static final class PartState {
		final ModelRenderer model;
		final List<KeyFrame> keyFrames;
		int previousIndex;

		PartState(ModelRenderer model, List<KeyFrame> keyFrames) {
			this.model = model;
			this.keyFrames = keyFrames;
		}
	}

	private void interpolate(KeyFrame prevFrame, KeyFrame nextFrame, float time, ModelRenderer part) {
		if (prevFrame.getInterpType() == InterpType.LINEAR) {
			float dtPrev = time - prevFrame.getTime();
			float dtFrame = nextFrame.getTime() - prevFrame.getTime();
			if (dtFrame < 0.0F) {
				dtFrame += this.animationPeriod;
			}

			float r = dtPrev / dtFrame;
			part.rotateAngleX = (prevFrame.getRotX() + r * (nextFrame.getRotX() - prevFrame.getRotX()));
			part.rotateAngleY = (prevFrame.getRotY() + r * (nextFrame.getRotY() - prevFrame.getRotY()));
			part.rotateAngleZ = (prevFrame.getRotZ() + r * (nextFrame.getRotZ() - prevFrame.getRotZ()));

			if (prevFrame.hasPos()) {
				if (nextFrame.hasPos()) {
					part.rotationPointX = (prevFrame.getPosX() + r * (nextFrame.getPosX() - prevFrame.getPosX()));
					part.rotationPointY = (prevFrame.getPosY() + r * (nextFrame.getPosY() - prevFrame.getPosY()));
					part.rotationPointZ = (prevFrame.getPosZ() + r * (nextFrame.getPosZ() - prevFrame.getPosZ()));
				} else {
					part.rotationPointX = prevFrame.getPosX();
					part.rotationPointY = prevFrame.getPosY();
					part.rotationPointZ = prevFrame.getPosZ();
				}
			}
		}
	}

	private boolean validate(List<KeyFrame> keyFrames) {
		if (keyFrames.size() < 2) {
			return false;
		}
		if (((KeyFrame) keyFrames.get(0)).getTime() != 0.0F) {
			return false;
		}
		int prevTime = 0;
		for (int i = 1; i < keyFrames.size(); i++) {
			if (((KeyFrame) keyFrames.get(i)).getTime() <= prevTime) {
				return false;
			}
		}
		return true;
	}
}
