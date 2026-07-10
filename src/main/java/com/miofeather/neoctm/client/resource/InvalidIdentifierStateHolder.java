package com.miofeather.neoctm.client.resource;

import com.miofeather.neoctm.client.util.BooleanState;

public final class InvalidIdentifierStateHolder {
	private static final ThreadLocal<BooleanState> STATES = ThreadLocal.withInitial(BooleanState::new);

	public static BooleanState get() {
		return STATES.get();
	}
}
