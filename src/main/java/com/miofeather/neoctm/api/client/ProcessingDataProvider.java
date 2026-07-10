package com.miofeather.neoctm.api.client;

public interface ProcessingDataProvider {
	<T> T getData(ProcessingDataKey<T> key);
}
