public class WaveManager {

    private int currentWave;

    public WaveManager() {
        currentWave = 1;
    }

    public int getCurrentWave() {
        return currentWave;
    }

    public void nextWave() {
        currentWave++;
    }

    public int getZombieCount() {
        return 5 + ((currentWave - 1) * 3);
    }

    public double getZombieSpeed() {
        return 1.5 + ((currentWave - 1) * 0.2);
    }
}