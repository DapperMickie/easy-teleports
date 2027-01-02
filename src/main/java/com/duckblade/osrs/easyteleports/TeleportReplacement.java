package com.duckblade.osrs.easyteleports;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Value;

@Value
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class TeleportReplacement
{

	private final String original;
	private final String replacement;
	private final boolean exactMatchOnly;

	public TeleportReplacement(String original, String replacement)
	{
		this(original, replacement, false);
	}

	public static TeleportReplacement exact(String original, String replacement)
	{
		return new TeleportReplacement(original, replacement, true);
	}

}
