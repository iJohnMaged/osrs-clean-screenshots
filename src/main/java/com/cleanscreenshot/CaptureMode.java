package com.cleanscreenshot;

/**
 * What the current frame is doing for the screenshot.
 */
enum CaptureMode
{
	/** Not capturing this frame. */
	NONE,
	/** CPU renderer, no UI: copy the scene buffer before widgets are drawn. */
	CPU_SCENE,
	/** GPU renderer, no UI: clear the UI buffer, then grab the finished frame. */
	GPU_CLEAR,
	/** UI kept (any renderer): grab the finished frame as-is. */
	FULL_FRAME;

	static CaptureMode select(boolean gpu, boolean keepUi)
	{
		if (keepUi)
		{
			return FULL_FRAME;
		}
		return gpu ? GPU_CLEAR : CPU_SCENE;
	}
}
