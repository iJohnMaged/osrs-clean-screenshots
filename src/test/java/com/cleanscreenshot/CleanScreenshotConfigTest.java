package com.cleanscreenshot;

import static org.junit.Assert.assertEquals;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import org.junit.Test;

/**
 * RuneLite reads config through a dynamic proxy of the config interface. A config item whose
 * type the proxy cannot access (e.g. a package-private enum) throws IllegalAccessError at
 * runtime, mid-frame. Build a proxy the same way and read every item.
 */
public class CleanScreenshotConfigTest
{
	@Test
	public void everyConfigItemIsReadableThroughAProxy() throws Throwable
	{
		CleanScreenshotConfig config = (CleanScreenshotConfig) Proxy.newProxyInstance(
			CleanScreenshotConfig.class.getClassLoader(),
			new Class<?>[]{CleanScreenshotConfig.class},
			(proxy, method, args) -> MethodHandles.privateLookupIn(CleanScreenshotConfig.class, MethodHandles.lookup())
				.unreflectSpecial(method, CleanScreenshotConfig.class)
				.bindTo(proxy)
				.invokeWithArguments(args == null ? new Object[0] : args));

		assertEquals(CaptureSound.SAFE_CLICK, config.captureSound());
		for (Method m : CleanScreenshotConfig.class.getDeclaredMethods())
		{
			if (m.isDefault())
			{
				m.invoke(config);
			}
		}
	}
}
