package com.tom.cpm.shared.editor.anim;

import com.tom.cpm.shared.animation.AnimationType;
import com.tom.cpm.shared.animation.IPose;

public class AnimKey {
	public final AnimationType type;
	public final String name;
	public final IPose pose;

	public AnimKey(EditorAnim anim) {
		if(anim.type.isStaged()) {
			anim = anim.findLinkedAnim();
			if(anim == null) {
				type = null;
				name = null;
				pose = null;
				return;
			}
		}
		type = anim.type;
		name = anim.getId();
		pose = anim.pose;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((name == null) ? 0 : name.hashCode());
		result = prime * result + ((pose == null) ? 0 : pose.hashCode());
		result = prime * result + ((type == null) ? 0 : type.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;
		if (obj == null) return false;
		if (getClass() != obj.getClass()) return false;
		AnimKey other = (AnimKey) obj;
		if (name == null) {
			if (other.name != null) return false;
		} else if (!name.equals(other.name)) return false;
		if (pose == null) {
			if (other.pose != null) return false;
		} else if (!pose.equals(other.pose)) return false;
		if (type != other.type) return false;
		return true;
	}

	public boolean matches(IPose pose) {
		return (type == AnimationType.POSE || type == AnimationType.CUSTOM_POSE) && this.pose.equals(pose);
	}

	public AnimationType type() {
		return type;
	}

	public String name() {
		return name;
	}

	public IPose pose() {
		return pose;
	}
}