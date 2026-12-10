package com.cleanscreenshot;

import java.lang.ref.WeakReference;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.DecorativeObject;
import net.runelite.api.DynamicObject;
import net.runelite.api.GameObject;
import net.runelite.api.GraphicsObject;
import net.runelite.api.GroundObject;
import net.runelite.api.ItemLayer;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.Projectile;
import net.runelite.api.Renderable;
import net.runelite.api.Scene;
import net.runelite.api.Tile;
import net.runelite.api.TileItem;
import net.runelite.api.TileObject;
import net.runelite.api.WallObject;
import net.runelite.client.callback.RenderCallback;

/**
 * Hides entities, but only while {@link #setActive(boolean) active}: the plugin turns it on
 * for the single frame being captured. Same mechanism as RuneLite's Entity Hider.
 */
@Singleton
class EntityFilter implements RenderCallback
{
	private final Client client;
	private final CleanScreenshotConfig config;

	// Set on the client thread; read by the GPU renderers' render threads too
	private volatile boolean active;

	/**
	 * Map uploads (GPU renderers) call drawTile for a tile, then drawObject for its objects.
	 * Per-frame draws never call drawTile. Remembering the last uploaded tile per thread tells
	 * the two apart: uploads must never be filtered, or the object stays hidden until the area
	 * reloads. Weak, so a map loader thread doesn't keep an old scene alive.
	 */
	private final ThreadLocal<WeakReference<Tile>> uploadingTile = new ThreadLocal<>();

	@Inject
	EntityFilter(Client client, CleanScreenshotConfig config)
	{
		this.client = client;
		this.config = config;
	}

	void setActive(boolean active)
	{
		this.active = active;
	}

	@Override
	public boolean addEntity(Renderable renderable, boolean ui)
	{
		return !active || !shouldHide(renderable);
	}

	@Override
	public boolean drawTile(Scene scene, Tile tile)
	{
		uploadingTile.set(new WeakReference<>(tile));
		return true;
	}

	@Override
	public boolean drawObject(Scene scene, TileObject object)
	{
		if (!active || isUpload(object))
		{
			return true;
		}
		if (object instanceof ItemLayer)
		{
			return !config.hideGroundItems();
		}
		return !(config.hideAnimatedScenery() && isAnimated(object));
	}

	private boolean isUpload(TileObject object)
	{
		WeakReference<Tile> ref = uploadingTile.get();
		Tile tile = ref == null ? null : ref.get();
		return tile != null && isOnTile(tile, object);
	}

	static boolean isOnTile(Tile tile, TileObject object)
	{
		if (object == tile.getWallObject() || object == tile.getDecorativeObject()
			|| object == tile.getGroundObject() || object == tile.getItemLayer())
		{
			return true;
		}
		GameObject[] gameObjects = tile.getGameObjects();
		if (gameObjects != null)
		{
			for (GameObject o : gameObjects)
			{
				if (o == object)
				{
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * Animated scenery (fires, torches, flags...) renders through a {@link DynamicObject}.
	 * Players and NPCs also pass through here, wrapped in a GameObject, but their renderable is
	 * an Actor, so they are left to {@link #addEntity}.
	 */
	static boolean isAnimated(TileObject object)
	{
		if (object instanceof GameObject)
		{
			return ((GameObject) object).getRenderable() instanceof DynamicObject;
		}
		if (object instanceof WallObject)
		{
			WallObject wall = (WallObject) object;
			return wall.getRenderable1() instanceof DynamicObject || wall.getRenderable2() instanceof DynamicObject;
		}
		if (object instanceof DecorativeObject)
		{
			DecorativeObject deco = (DecorativeObject) object;
			return deco.getRenderable() instanceof DynamicObject || deco.getRenderable2() instanceof DynamicObject;
		}
		if (object instanceof GroundObject)
		{
			return ((GroundObject) object).getRenderable() instanceof DynamicObject;
		}
		return false;
	}

	boolean shouldHide(Renderable renderable)
	{
		if (renderable instanceof Player)
		{
			return renderable == client.getLocalPlayer() ? config.hideLocalPlayer() : config.hideOthers();
		}
		if (renderable instanceof NPC)
		{
			return config.hideNpcs();
		}
		if (renderable instanceof Projectile)
		{
			return config.hideProjectiles();
		}
		if (renderable instanceof TileItem)
		{
			return config.hideGroundItems();
		}
		if (renderable instanceof DynamicObject)
		{
			return config.hideAnimatedScenery();
		}
		if (renderable instanceof GraphicsObject)
		{
			return config.hideGraphicsEffects();
		}
		return false;
	}
}
