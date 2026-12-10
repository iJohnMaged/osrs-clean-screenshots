package com.cleanscreenshot;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import net.runelite.api.Client;
import net.runelite.api.DecorativeObject;
import net.runelite.api.DynamicObject;
import net.runelite.api.GameObject;
import net.runelite.api.GraphicsObject;
import net.runelite.api.ItemLayer;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.Projectile;
import net.runelite.api.Tile;
import net.runelite.api.TileItem;
import org.junit.Before;
import org.junit.Test;

public class EntityFilterTest
{
	private final Client client = mock(Client.class);
	private final CleanScreenshotConfig config = mock(CleanScreenshotConfig.class);
	private final Player local = mock(Player.class);
	private final Player other = mock(Player.class);
	private final NPC npc = mock(NPC.class);
	private final Projectile projectile = mock(Projectile.class);
	private final TileItem item = mock(TileItem.class);
	private EntityFilter filter;

	@Before
	public void setUp()
	{
		when(client.getLocalPlayer()).thenReturn(local);
		filter = new EntityFilter(client, config);
	}

	private void hideEverything()
	{
		when(config.hideOthers()).thenReturn(true);
		when(config.hideLocalPlayer()).thenReturn(true);
		when(config.hideNpcs()).thenReturn(true);
		when(config.hideProjectiles()).thenReturn(true);
		when(config.hideGroundItems()).thenReturn(true);
		when(config.hideAnimatedScenery()).thenReturn(true);
		when(config.hideGraphicsEffects()).thenReturn(true);
	}

	private static GameObject gameObject(net.runelite.api.Renderable renderable)
	{
		GameObject object = mock(GameObject.class);
		when(object.getRenderable()).thenReturn(renderable);
		return object;
	}

	@Test
	public void drawsEverythingWhenNotCapturing()
	{
		hideEverything();
		filter.setActive(false);
		assertTrue(filter.addEntity(other, false));
		assertTrue(filter.addEntity(local, true));
		assertTrue(filter.addEntity(npc, false));
		assertTrue(filter.addEntity(projectile, false));
		assertTrue(filter.drawObject(null, mock(ItemLayer.class)));
	}

	@Test
	public void hidesConfiguredEntitiesWhileCapturing()
	{
		hideEverything();
		filter.setActive(true);
		assertFalse(filter.addEntity(other, false));
		assertFalse(filter.addEntity(local, false));
		assertFalse(filter.addEntity(npc, false));
		assertFalse(filter.addEntity(projectile, false));
		assertFalse(filter.addEntity(item, false));
		assertFalse(filter.drawObject(null, mock(ItemLayer.class)));
		// Their 2D elements (hp bars, overhead text) go too
		assertFalse(filter.addEntity(npc, true));
	}

	@Test
	public void ownPlayerAndOthersAreIndependent()
	{
		when(config.hideOthers()).thenReturn(true);
		filter.setActive(true);
		assertFalse(filter.addEntity(other, false));
		assertTrue(filter.addEntity(local, false));
	}

	@Test
	public void keepsUnconfiguredTypesWhileCapturing()
	{
		when(config.hideNpcs()).thenReturn(true);
		filter.setActive(true);
		assertFalse(filter.addEntity(npc, false));
		assertTrue(filter.addEntity(other, false));
		assertTrue(filter.addEntity(projectile, false));
		assertTrue(filter.drawObject(null, mock(ItemLayer.class)));
	}

	@Test
	public void neverHidesScenery()
	{
		hideEverything();
		filter.setActive(true);
		assertTrue(filter.drawObject(null, mock(GameObject.class)));
	}

	@Test
	public void hidesAnimatedSceneryLikeFires()
	{
		hideEverything();
		filter.setActive(true);
		assertFalse(filter.drawObject(null, gameObject(mock(DynamicObject.class))));
	}

	@Test
	public void hidesAnimatedWallDecoration()
	{
		hideEverything();
		filter.setActive(true);
		DecorativeObject torch = mock(DecorativeObject.class);
		when(torch.getRenderable2()).thenReturn(mock(DynamicObject.class));
		assertFalse(filter.drawObject(null, torch));
	}

	@Test
	public void keepsStaticSceneryAndActorsWrappedInGameObjects()
	{
		hideEverything();
		filter.setActive(true);
		assertTrue(filter.drawObject(null, gameObject(mock(net.runelite.api.Model.class))));
		assertTrue(filter.drawObject(null, gameObject(npc)));
	}

	@Test
	public void animatedSceneryOptionOff()
	{
		filter.setActive(true);
		assertTrue(filter.drawObject(null, gameObject(mock(DynamicObject.class))));
	}

	@Test
	public void hidesOnRenderThreads() throws Exception
	{
		// GPU renderers draw animated objects from their own render threads
		hideEverything();
		filter.setActive(true);
		GameObject fire = gameObject(mock(DynamicObject.class));
		boolean[] drawn = new boolean[1];
		Thread renderThread = new Thread(() -> drawn[0] = filter.drawObject(null, fire));
		renderThread.start();
		renderThread.join();
		assertFalse(drawn[0]);
	}

	@Test
	public void neverHidesDuringMapUpload()
	{
		hideEverything();
		filter.setActive(true);
		GameObject fire = gameObject(mock(DynamicObject.class));
		ItemLayer items = mock(ItemLayer.class);
		Tile tile = mock(Tile.class);
		when(tile.getGameObjects()).thenReturn(new GameObject[]{null, fire});
		when(tile.getItemLayer()).thenReturn(items);

		// The uploader announces the tile, then asks about its objects
		assertTrue(filter.drawTile(null, tile));
		assertTrue(filter.drawObject(null, fire));
		assertTrue(filter.drawObject(null, items));
		// A frame draw of an object elsewhere on this thread is still filtered
		assertFalse(filter.drawObject(null, gameObject(mock(DynamicObject.class))));
	}

	@Test
	public void uploadOnAnotherThreadDoesNotShieldFrameDraws() throws Exception
	{
		hideEverything();
		filter.setActive(true);
		GameObject fire = gameObject(mock(DynamicObject.class));
		Tile tile = mock(Tile.class);
		when(tile.getGameObjects()).thenReturn(new GameObject[]{fire});
		Thread mapLoader = new Thread(() -> filter.drawTile(null, tile));
		mapLoader.start();
		mapLoader.join();
		assertFalse(filter.drawObject(null, fire));
	}

	@Test
	public void hidesAnimatedSceneryReachingAddEntity()
	{
		hideEverything();
		filter.setActive(true);
		assertFalse(filter.addEntity(mock(DynamicObject.class), false));
	}

	@Test
	public void hidesGraphicsEffectsOnlyWhenEnabled()
	{
		filter.setActive(true);
		GraphicsObject smoke = mock(GraphicsObject.class);
		assertTrue(filter.addEntity(smoke, false));
		when(config.hideGraphicsEffects()).thenReturn(true);
		assertFalse(filter.addEntity(smoke, false));
	}

	@Test
	public void captureModeSelection()
	{
		assertTrue(CaptureMode.select(false, false) == CaptureMode.CPU_SCENE);
		assertTrue(CaptureMode.select(true, false) == CaptureMode.GPU_CLEAR);
		assertTrue(CaptureMode.select(true, true) == CaptureMode.FULL_FRAME);
		assertTrue(CaptureMode.select(false, true) == CaptureMode.FULL_FRAME);
	}
}
