package com.cleanscreenshot;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * GPU / 117 HD: the interface is drawn into a buffer that the GPU composites over the scene.
 * Clearing that buffer to transparent for the captured frame leaves only the scene
 * (the technique Blindfold uses).
 */
class UiClearOverlay extends Overlay
{
	private static final Color TRANSPARENT = new Color(0, 0, 0, 0);

	private final Client client;
	private final CleanScreenshotPlugin plugin;

	@Inject
	UiClearOverlay(Client client, CleanScreenshotPlugin plugin)
	{
		this.client = client;
		this.plugin = plugin;
		setLayer(OverlayLayer.ALWAYS_ON_TOP);
		// TOOLTIP is the last position drawn in a layer, and non-dynamic overlays draw in
		// descending priority, so this runs after every other overlay, mouse tooltips included.
		setPosition(OverlayPosition.TOOLTIP);
		setPriority(-1f);
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		if (plugin.getMode() != CaptureMode.GPU_CLEAR)
		{
			return null;
		}

		int w = client.getCanvasWidth();
		int h = client.getCanvasHeight();
		g.setTransform(new AffineTransform());
		g.setClip(0, 0, w, h);
		g.setBackground(TRANSPARENT);
		g.clearRect(0, 0, w, h);
		// clearRect's result can depend on the system; also fill with full transparency
		g.setComposite(java.awt.AlphaComposite.Src);
		g.setColor(TRANSPARENT);
		g.fillRect(0, 0, w, h);
		return null;
	}
}
