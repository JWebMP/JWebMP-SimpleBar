package com.jwebmp.plugins.simplebar;

import com.jwebmp.core.htmlbuilder.javascript.JavaScriptPart;

import java.util.ArrayList;
import java.util.List;

/**
 * The options of a SimpleBar scroll area, the {@code options} input of {@code <ngx-simplebar>} (simplebar-core 1.3).
 * <p>
 * Only options that were set are rendered, so an untouched instance leaves every library default in place. The DOM
 * node options of the library ({@code scrollableNode}, {@code contentNode}) and the {@code classNames} map are not
 * exposed because they cannot be expressed from the server side.
 * <p>
 * Invalid values are rejected with an {@link IllegalArgumentException} when they are set, and the relationship between
 * the scrollbar sizes is checked by {@link #validate()}, which {@link SimpleBar} calls when it renders.
 *
 * @param <J> the fluent return type
 */
@SuppressWarnings("unchecked")
public class SimpleBarOptions<J extends SimpleBarOptions<J>>
		extends JavaScriptPart<J>
{
	private Boolean autoHide;
	private Object forceVisible;
	private Boolean clickOnTrack;
	private Integer scrollbarMinSize;
	private Integer scrollbarMaxSize;
	private String ariaLabel;
	private Integer tabIndex;

	/**
	 * Constructs options with nothing set
	 */
	public SimpleBarOptions()
	{
		//Nothing needed
	}

	/**
	 * @return whether the scrollbar hides when the pointer leaves, or null for the library default (true)
	 */
	public Boolean getAutoHide()
	{
		return autoHide;
	}

	/**
	 * Hide the scrollbar when it is not in use. Set to false to keep it always shown.
	 *
	 * @param autoHide the value, or null to leave it unset
	 * @return this
	 */
	public J setAutoHide(Boolean autoHide)
	{
		this.autoHide = autoHide;
		return (J) this;
	}

	/**
	 * @return {@code Boolean} or the axis string {@code "x"}/{@code "y"}, or null for the library default (false)
	 */
	public Object getForceVisible()
	{
		return forceVisible;
	}

	/**
	 * Show the scrollbar of both axes even when the content does not overflow.
	 *
	 * @param forceVisible the value, or null to leave it unset
	 * @return this
	 */
	public J setForceVisible(Boolean forceVisible)
	{
		this.forceVisible = forceVisible;
		return (J) this;
	}

	/**
	 * Show the scrollbar of one axis even when the content does not overflow.
	 *
	 * @param axis the axis, or null to leave the option unset
	 * @return this
	 */
	public J setForceVisible(SimpleBarAxis axis)
	{
		this.forceVisible = axis == null ? null : axis.value();
		return (J) this;
	}

	public Boolean getClickOnTrack()
	{
		return clickOnTrack;
	}

	/**
	 * Scroll to the clicked position when the track is clicked.
	 *
	 * @param clickOnTrack the value, or null to leave it unset (library default true)
	 * @return this
	 */
	public J setClickOnTrack(Boolean clickOnTrack)
	{
		this.clickOnTrack = clickOnTrack;
		return (J) this;
	}

	public Integer getScrollbarMinSize()
	{
		return scrollbarMinSize;
	}

	/**
	 * The minimum size of the scrollbar thumb in pixels.
	 *
	 * @param scrollbarMinSize zero or more, or null to leave it unset (library default 25)
	 * @return this
	 * @throws IllegalArgumentException if the size is negative
	 */
	public J setScrollbarMinSize(Integer scrollbarMinSize)
	{
		this.scrollbarMinSize = requireNotNegative(scrollbarMinSize, "scrollbarMinSize");
		return (J) this;
	}

	public Integer getScrollbarMaxSize()
	{
		return scrollbarMaxSize;
	}

	/**
	 * The maximum size of the scrollbar thumb in pixels, 0 meaning unlimited.
	 *
	 * @param scrollbarMaxSize zero or more, or null to leave it unset (library default 0)
	 * @return this
	 * @throws IllegalArgumentException if the size is negative
	 */
	public J setScrollbarMaxSize(Integer scrollbarMaxSize)
	{
		this.scrollbarMaxSize = requireNotNegative(scrollbarMaxSize, "scrollbarMaxSize");
		return (J) this;
	}

	public String getAriaLabel()
	{
		return ariaLabel;
	}

	/**
	 * The accessible name of the scrollable region.
	 *
	 * @param ariaLabel a label, or null to leave it unset (library default "scrollable content")
	 * @return this
	 * @throws IllegalArgumentException if the label is blank or contains a double quote, angle bracket or control
	 *                                  character, which cannot be rendered into the template attribute
	 */
	public J setAriaLabel(String ariaLabel)
	{
		if (ariaLabel != null)
		{
			if (ariaLabel.isBlank())
			{
				throw new IllegalArgumentException("ariaLabel must not be blank");
			}
			for (int i = 0; i < ariaLabel.length(); i++)
			{
				char c = ariaLabel.charAt(i);
				if (c == '"' || c == '<' || c == '>' || c < 0x20 || c == 0x7f)
				{
					throw new IllegalArgumentException("ariaLabel contains a character that cannot be rendered: " + (int) c);
				}
			}
		}
		this.ariaLabel = ariaLabel;
		return (J) this;
	}

	public Integer getTabIndex()
	{
		return tabIndex;
	}

	/**
	 * The tab index of the scrollable region. 0 makes it reachable with the keyboard, -1 removes it from the tab order.
	 *
	 * @param tabIndex -1 or more, or null to leave it unset (library default 0)
	 * @return this
	 * @throws IllegalArgumentException if the tab index is below -1
	 */
	public J setTabIndex(Integer tabIndex)
	{
		if (tabIndex != null && tabIndex < -1)
		{
			throw new IllegalArgumentException("tabIndex must be -1 or more but was " + tabIndex);
		}
		this.tabIndex = tabIndex;
		return (J) this;
	}

	/**
	 * Checks the relationship between the options.
	 *
	 * @return this
	 * @throws IllegalArgumentException if a maximum scrollbar size (non zero) is smaller than the minimum size
	 */
	public J validate()
	{
		if (scrollbarMaxSize != null && scrollbarMaxSize > 0 && scrollbarMinSize != null && scrollbarMaxSize < scrollbarMinSize)
		{
			throw new IllegalArgumentException(
					"scrollbarMaxSize (" + scrollbarMaxSize + ") must not be smaller than scrollbarMinSize (" + scrollbarMinSize + ")");
		}
		return (J) this;
	}

	/**
	 * @return true when no option was set
	 */
	public boolean isEmpty()
	{
		return autoHide == null && forceVisible == null && clickOnTrack == null && scrollbarMinSize == null
		       && scrollbarMaxSize == null && ariaLabel == null && tabIndex == null;
	}

	/**
	 * Renders the options as an Angular template object literal, e.g. {@code {autoHide:false,forceVisible:'y'}}, for the
	 * {@code [options]} binding. Strings are single quoted and escaped. Returns {@code {}} when nothing is set.
	 *
	 * @return the literal
	 */
	public String toTemplateLiteral()
	{
		List<String> parts = new ArrayList<>();
		if (autoHide != null)
		{
			parts.add("autoHide:" + autoHide);
		}
		if (forceVisible != null)
		{
			parts.add("forceVisible:" + (forceVisible instanceof String axis ? quote(axis) : forceVisible));
		}
		if (clickOnTrack != null)
		{
			parts.add("clickOnTrack:" + clickOnTrack);
		}
		if (scrollbarMinSize != null)
		{
			parts.add("scrollbarMinSize:" + scrollbarMinSize);
		}
		if (scrollbarMaxSize != null)
		{
			parts.add("scrollbarMaxSize:" + scrollbarMaxSize);
		}
		if (ariaLabel != null)
		{
			parts.add("ariaLabel:" + quote(ariaLabel));
		}
		if (tabIndex != null)
		{
			parts.add("tabIndex:" + tabIndex);
		}
		return "{" + String.join(",", parts) + "}";
	}

	private static String quote(String value)
	{
		return "'" + value.replace("\\", "\\\\")
		                  .replace("'", "\\'") + "'";
	}

	private static Integer requireNotNegative(Integer value, String name)
	{
		if (value != null && value < 0)
		{
			throw new IllegalArgumentException(name + " must not be negative but was " + value);
		}
		return value;
	}
}
