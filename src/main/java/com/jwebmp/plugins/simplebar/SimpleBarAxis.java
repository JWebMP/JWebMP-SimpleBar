package com.jwebmp.plugins.simplebar;

/**
 * An axis of a SimpleBar scroll area, the accepted string values of the {@code forceVisible} option.
 */
public enum SimpleBarAxis
{
	/**
	 * The horizontal scrollbar
	 */
	X,
	/**
	 * The vertical scrollbar
	 */
	Y;

	/**
	 * @return the value the library expects, {@code "x"} or {@code "y"}
	 */
	public String value()
	{
		return name().toLowerCase();
	}

	@Override
	public String toString()
	{
		return value();
	}
}
