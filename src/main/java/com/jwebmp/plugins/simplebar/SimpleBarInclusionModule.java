package com.jwebmp.plugins.simplebar;

import com.guicedee.client.services.config.IGuiceScanModuleInclusions;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

/**
 * Includes the SimpleBar module in the Guice classpath scan so its page configurator and component are discovered.
 */
public class SimpleBarInclusionModule implements IGuiceScanModuleInclusions<SimpleBarInclusionModule>
{
	@Override
	public @NotNull Set<String> includeModules()
	{
		return Set.of("com.jwebmp.plugins.simplebar");
	}
}
