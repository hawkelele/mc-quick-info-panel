package hawkelele.quickinfopanel.services;

import net.hawkelele.quickinfopanel.providers.DimensionProvider;
import net.hawkelele.quickinfopanel.providers.PositionProvider;
import net.hawkelele.quickinfopanel.services.Coordinates;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class CoordinatesTest {
    private static class MockPositionProvider implements PositionProvider {
        private double[] position = new double[]{0, 0, 0};

        public void setPosition(double[] position) {
            this.position = position;
        }

        @Override
        public double[] getPosition() {
            return position;
        }
    }

    private static class MockDimensionProvider implements DimensionProvider {
        public static final String OVERWORLD = "minecraft:overworld";
        public static final String NETHER = "minecraft:the_nether";
        public static final String END = "minecraft:the_end";

        private String dimension = OVERWORLD;

        public void setDimension(String dimension) {
            this.dimension = dimension;
        }

        @Override
        public String getDimension() {
            return dimension;
        }
    }

    @Test
    void testCoordinatesAndDimensions() {
        MockPositionProvider positionProvider = new MockPositionProvider();
        MockDimensionProvider dimensionProvider = new MockDimensionProvider();

        Coordinates coordinates = new Coordinates(positionProvider, dimensionProvider);

        positionProvider.setPosition(new double[]{100, 200, 300});
        dimensionProvider.setDimension(MockDimensionProvider.OVERWORLD);
        Assertions.assertArrayEquals(new int[]{100, 200, 300}, coordinates.getCurrentPosition());

        positionProvider.setPosition(new double[]{10, 20, 30});
        dimensionProvider.setDimension(MockDimensionProvider.NETHER);
        Assertions.assertEquals(MockDimensionProvider.NETHER, coordinates.getCurrentDimension());
        Assertions.assertArrayEquals(new int[]{10, 20, 30}, coordinates.getCurrentPosition());
        Assertions.assertArrayEquals(new int[]{80, 20, 240}, coordinates.getOppositeDimensionPosition());

        // Test rounding
        positionProvider.setPosition(new double[]{100.5, 200.5, 300.5});
        Assertions.assertArrayEquals(new int[]{100, 200, 300}, coordinates.getCurrentPosition());

        // Test END dimension
        dimensionProvider.setDimension(MockDimensionProvider.END);
        Assertions.assertEquals(MockDimensionProvider.END, coordinates.getCurrentDimension());
        Assertions.assertArrayEquals(new int[]{100, 200, 300}, coordinates.getCurrentPosition());
        Assertions.assertTrue(coordinates.hasNoOppositeDimension());
        Assertions.assertArrayEquals(new int[]{0, 0, 0}, coordinates.getOppositeDimensionPosition());
    }

    @Test
    void testConvert() {
        BlockPos pos = new BlockPos(100, 64, -100);
        Assertions.assertEquals(pos, Coordinates.convert(pos, MockDimensionProvider.OVERWORLD, MockDimensionProvider.OVERWORLD));
        Assertions.assertEquals(new BlockPos(12, 64, -13), Coordinates.convert(pos, MockDimensionProvider.OVERWORLD, MockDimensionProvider.NETHER));
        Assertions.assertEquals(new BlockPos(800, 64, -800), Coordinates.convert(pos, MockDimensionProvider.NETHER, MockDimensionProvider.OVERWORLD));
        Assertions.assertNull(Coordinates.convert(pos, MockDimensionProvider.END, MockDimensionProvider.OVERWORLD));
        Assertions.assertNull(Coordinates.convert(pos, MockDimensionProvider.OVERWORLD, MockDimensionProvider.END));
    }

    @Test
    void testParse() {
        BlockPos origin = new BlockPos(10, 64, 20);
        Assertions.assertEquals(new BlockPos(1, 2, 3), Coordinates.parse("1 2 3", origin));
        Assertions.assertEquals(new BlockPos(1, 64, 3), Coordinates.parse("1 3", origin));
        Assertions.assertEquals(new BlockPos(10, 69, 15), Coordinates.parse("~ ~5 ~-5", origin));
        Assertions.assertEquals(new BlockPos(-4, 2, 3), Coordinates.parse("  -4   2 3 ", origin));
        Assertions.assertEquals(new BlockPos(1, 2, 3), Coordinates.parse("1 2 3", null));

        Assertions.assertNull(Coordinates.parse("1 3", null));
        Assertions.assertNull(Coordinates.parse("~ 2 3", null));
        Assertions.assertNull(Coordinates.parse("1", origin));
        Assertions.assertNull(Coordinates.parse("1 2 3 4", origin));
        Assertions.assertNull(Coordinates.parse("a b c", origin));
        Assertions.assertNull(Coordinates.parse("", origin));
    }
}
