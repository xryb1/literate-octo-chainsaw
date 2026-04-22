import java.util.Random;

public class SimulationEngine {
    public enum CellType {
        EMPTY(0), PRODUCER(1), CONSUMER(2), OBSTACLE(3);
        public final int value;
        CellType(int v) { this.value = v; }
    }

    private int[][] grid;
    private int[][] nextGrid;
    private int size;
    private Random random = new Random();

    // Simulation Parameters
    private double growthRate = 0.05; // 5% chance to spread
    private int consumerEnergy = 10;
    private int[][] energyGrid;

    public SimulationEngine(int size) {
        this.size = size;
        this.grid = new int[size][size];
        this.nextGrid = new int[size][size];
        this.energyGrid = new int[size][size];
    }

    public void setCell(int r, int c, CellType type) {
        if (r >= 0 && r < size && c >= 0 && c < size) {
            grid[r][c] = type.value;
            if (type == CellType.CONSUMER) {
                energyGrid[r][c] = consumerEnergy;
            }
        }
    }

    public void update() {
        // Copy current to next
        for (int r = 0; r < size; r++) {
            System.arraycopy(grid[r], 0, nextGrid[r], 0, size);
        }

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (grid[r][c] == CellType.PRODUCER.value) {
                    updateProducer(r, c);
                } else if (grid[r][c] == CellType.CONSUMER.value) {
                    updateConsumer(r, c);
                }
            }
        }

        // Swap grids
        int[][] temp = grid;
        grid = nextGrid;
        nextGrid = temp;
    }

    private void updateProducer(int r, int c) {
        // Spread to neighbors
        int[][] neighbors = {{r-1, c}, {r+1, c}, {r, c-1}, {r, c+1}};
        for (int[] n : neighbors) {
            int nr = n[0], nc = n[1];
            if (nr >= 0 && nr < size && nc >= 0 && nc < size) {
                if (grid[nr][nc] == CellType.EMPTY.value && random.nextDouble() < growthRate) {
                    nextGrid[nr][nc] = CellType.PRODUCER.value;
                }
            }
        }
    }

    private void updateConsumer(int r, int c) {
        // Find nearest producer (simplified: just adjacent for now)
        int[][] neighbors = {{r-1, c}, {r+1, c}, {r, c-1}, {r, c+1}};
        boolean moved = false;
        
        // Try to eat
        for (int[] n : neighbors) {
            int nr = n[0], nc = n[1];
            if (nr >= 0 && nr < size && nc >= 0 && nc < size) {
                if (grid[nr][nc] == CellType.PRODUCER.value) {
                    // Eat it!
                    nextGrid[nr][nc] = CellType.CONSUMER.value;
                    energyGrid[nr][nc] = consumerEnergy;
                    nextGrid[r][c] = CellType.EMPTY.value;
                    moved = true;
                    break;
                }
            }
        }

        if (!moved) {
            // Move randomly to empty space or just stay
            int dir = random.nextInt(4);
            int nr = neighbors[dir][0];
            int nc = neighbors[dir][1];
            
            if (nr >= 0 && nr < size && nc >= 0 && nc < size && grid[nr][nc] == CellType.EMPTY.value) {
                nextGrid[nr][nc] = CellType.CONSUMER.value;
                energyGrid[nr][nc] = energyGrid[r][c] - 1;
                nextGrid[r][c] = CellType.EMPTY.value;
            } else {
                energyGrid[r][c]--;
            }

            // Death check
            if (energyGrid[r][c] <= 0) {
                nextGrid[r][c] = CellType.EMPTY.value;
            }
        }
    }

    public int[][] getGrid() { return grid; }
    public void setGrowthRate(double rate) { this.growthRate = rate; }
}
