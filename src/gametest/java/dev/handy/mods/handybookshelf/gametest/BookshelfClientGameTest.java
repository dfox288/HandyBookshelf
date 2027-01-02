package dev.handy.mods.handybookshelf.gametest;

import dev.handy.mods.handybookshelf.client.render.ChiseledBookshelfRenderer;
import dev.handy.mods.handybookshelf.config.HandyBookshelfConfig;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;

/**
 * Real-client check: the shelf's books reach the client (our block entity sync), our
 * renderer is the one registered for chiseled bookshelves (26.4 moved that into a vanilla
 * registry), and a screenshot of a shelf with an enchanted and a named book for review.
 */
public class BookshelfClientGameTest implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		// The glint mask may only cover pixels where vanilla draws a book (issue #20):
		// a mask pixel over empty shelf makes the glint look bigger than the book.
		String maskProblems = context.computeOnClient(mc -> {
			try (var occupied = image(mc, "minecraft", "textures/block/chiseled_bookshelf_occupied.png");
					var empty = image(mc, "minecraft", "textures/block/chiseled_bookshelf_empty.png");
					var mask = image(mc, "handybookshelf", "textures/block/chiseled_bookshelf_glint_mask.png")) {
				StringBuilder bad = new StringBuilder();
				int covered = 0;
				for (int y = 0; y < 16; y++) {
					for (int x = 0; x < 16; x++) {
						if ((mask.getPixel(x, y) >>> 24) == 0) continue;
						covered++;
						if (occupied.getPixel(x, y) == empty.getPixel(x, y)) bad.append(" (").append(x).append(',').append(y).append(')');
					}
				}
				return covered == 0 ? "mask is empty" : bad.toString();
			} catch (java.io.IOException e) {
				return e.toString();
			}
		});
		check(maskProblems.isEmpty(), "glint mask covers pixels that are not book:" + maskProblems);

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			world.getServer().runCommand("time set day");
			BlockPos playerPos = context.computeOnClient(mc -> mc.player.blockPosition());
			BlockPos shelf = playerPos.east(2).above();
			world.getServer().runCommand(("setblock %d %d %d minecraft:chiseled_bookshelf[facing=west,"
					+ "slot_0_occupied=true,slot_1_occupied=true,slot_4_occupied=true]{Items:["
					+ "{Slot:0b,id:\"minecraft:enchanted_book\",count:1,components:{\"minecraft:stored_enchantments\":{\"minecraft:sharpness\":3}}},"
					+ "{Slot:1b,id:\"minecraft:book\",count:1,components:{\"minecraft:custom_name\":\"Spells\"}},"
					+ "{Slot:4b,id:\"minecraft:book\",count:1}]}")
					.formatted(shelf.getX(), shelf.getY(), shelf.getZ()));

			context.waitFor(mc -> mc.level.getBlockEntity(shelf) instanceof ChiseledBookShelfBlockEntity be
					&& be.getItem(0).is(Items.ENCHANTED_BOOK) && be.getItem(1).is(Items.BOOK));
			boolean ours = context.computeOnClient(mc -> {
				Object renderer = mc.getBlockEntityRenderDispatcher()
						.getRenderer((ChiseledBookShelfBlockEntity) mc.level.getBlockEntity(shelf));
				return renderer instanceof ChiseledBookshelfRenderer;
			});
			check(ours, "chiseled bookshelf should render with our renderer");

			context.getInput().lookAt(shelf);
			context.waitTicks(10);
			java.nio.file.Path withGlint = context.takeScreenshot("handybookshelf-1-shelf");

			// Same view with the glint switched off: the top shelf row (enchanted book) must differ.
			context.runOnClient(mc -> HandyBookshelfConfig.get().enableGlint = false);
			context.waitTicks(2);
			java.nio.file.Path noGlint = context.takeScreenshot("handybookshelf-2-no-glint");
			context.waitTicks(10);
			java.nio.file.Path noGlintAgain = context.takeScreenshot("handybookshelf-3-no-glint-again");
			context.runOnClient(mc -> HandyBookshelfConfig.get().enableGlint = true);
			long diff = regionDiff(withGlint, noGlint);
			long noise = regionDiff(noGlint, noGlintAgain);
			System.out.println("[handybookshelf-gametest] glint diff=" + diff + " noise=" + noise);
			check(diff > 4 * noise + 2000,
					"enchanted book should look different with the glint on (diff " + diff + ", noise " + noise + ")");
		}
	}

	/** Summed RGB difference over the top shelf row, which sits just above the crosshair. */
	private static long regionDiff(java.nio.file.Path a, java.nio.file.Path b) {
		try {
			java.awt.image.BufferedImage ia = javax.imageio.ImageIO.read(a.toFile());
			java.awt.image.BufferedImage ib = javax.imageio.ImageIO.read(b.toFile());
			int cx = ia.getWidth() / 2, cy = ia.getHeight() / 2;
			int h = ia.getHeight();
			long sum = 0;
			for (int y = cy - h * 95 / 480; y < cy - h * 10 / 480; y++) {
				for (int x = cx - h * 100 / 480; x < cx + h * 110 / 480; x++) {
					int pa = ia.getRGB(x, y), pb = ib.getRGB(x, y);
					for (int shift = 0; shift <= 16; shift += 8) {
						sum += Math.abs(((pa >> shift) & 0xFF) - ((pb >> shift) & 0xFF));
					}
				}
			}
			return sum;
		} catch (java.io.IOException e) {
			throw new AssertionError(e);
		}
	}

	private static com.mojang.blaze3d.platform.NativeImage image(net.minecraft.client.Minecraft mc, String ns, String path)
			throws java.io.IOException {
		try (var in = mc.getResourceManager().open(net.minecraft.resources.Identifier.fromNamespaceAndPath(ns, path))) {
			return com.mojang.blaze3d.platform.NativeImage.read(in);
		}
	}

	private static void check(boolean ok, String message) {
		if (!ok) throw new AssertionError(message);
	}
}
