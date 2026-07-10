package com.miofeather.neoctm.client.properties;

import com.miofeather.neoctm.api.client.CtmProperties;
import com.miofeather.neoctm.client.NeoCtmClient;

public interface TileAmountValidator<T extends BaseCtmProperties> {
	boolean validateTileAmount(int amount, T properties);

	static <T extends BaseCtmProperties> CtmProperties.Factory<T> wrapFactory(CtmProperties.Factory<T> factory, TileAmountValidator<T> validator) {
		return (properties, resourceId, pack, packPriority, resourceManager, method) -> {
			T ctmProperties = factory.createProperties(properties, resourceId, pack, packPriority, resourceManager, method);
			if (ctmProperties == null) {
				return null;
			}
			if (validator.validateTileAmount(ctmProperties.getTileAmount(), ctmProperties)) {
				return ctmProperties;
			}
			return null;
		};
	}

	class Exactly<T extends BaseCtmProperties> implements TileAmountValidator<T> {
		protected final int targetAmount;

		public Exactly(int targetAmount) {
			this.targetAmount = targetAmount;
		}

		@Override
		public boolean validateTileAmount(int amount, T properties) {
			if (amount == targetAmount) {
				return true;
			}
			NeoCtmClient.LOGGER.error("Method '" + properties.getMethod() + "' requires exactly " + targetAmount + " tiles but " + amount + " were provided in file '" + properties.getResourceId() + "' in pack '" + properties.getPackId() + "'");
			return false;
		}
	}

	class AtLeast<T extends BaseCtmProperties> implements TileAmountValidator<T> {
		protected final int targetAmount;

		public AtLeast(int targetAmount) {
			this.targetAmount = targetAmount;
		}

		@Override
		public boolean validateTileAmount(int amount, T properties) {
			if (amount >= targetAmount) {
				return true;
			}
			NeoCtmClient.LOGGER.error("Method '" + properties.getMethod() + "' requires at least " + targetAmount + " tiles but only " + amount + " were provided in file '" + properties.getResourceId() + "' in pack '" + properties.getPackId() + "'");
			return false;
		}
	}
}
