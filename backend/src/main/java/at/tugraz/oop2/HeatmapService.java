package at.tugraz.oop2;

import org.locationtech.jts.geom.Geometry;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;

public class HeatmapService {

    private final HeatmapExecutor executor;

    public HeatmapService(int threads) {
        this.executor = new HeatmapExecutor(threads);
    }

    public List<PaintedTile> generate(
            List<Tile> tiles,
            List<Geometry> amenities, int max_scale) throws Exception {

        List<Future<PaintedTile>> futures = new ArrayList<>(tiles.size());

        for (Tile tile : tiles) {
            futures.add(
                    executor.submit(
                            new AmenityCountTileTask(tile, amenities, max_scale)
                    )
            );
        }

        List<PaintedTile> result = new ArrayList<>(tiles.size());
        for (Future<PaintedTile> future : futures) {
            result.add(future.get());
        }

        return result;
    }

    public void shutdown() {
        executor.shutdown();
    }
}