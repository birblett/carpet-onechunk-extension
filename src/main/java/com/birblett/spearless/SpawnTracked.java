package com.birblett.spearless;

/** Implemented on every Mob by MobMixin. */
public interface SpawnTracked {
	/**
	 * True if this mob went through Mob#finalizeSpawn, i.e. the game rolled its
	 * spawn equipment.
	 */
	boolean spearless$wasFinalized();
}
