import java.util.LinkedHashMap;
import java.util.Map;

public abstract class FlexoMachine extends Machine {
    private final Map<Integer, Integer> aniloxInventory;

    protected FlexoMachine(String name, double maxHoursPerDay, int stations, Map<Integer, Integer> aniloxInventory) {
        super(name, maxHoursPerDay, stations);
        this.aniloxInventory = aniloxInventory;
    }

    public Map<Integer, Integer> getAniloxInventory() {
        return aniloxInventory;
    }

    protected static Map<Integer, Integer> aniloxMap(int[][] entries) {
        Map<Integer, Integer> map = new LinkedHashMap<>();
        for (int[] entry : entries) {
            if (entry.length >= 2) {
                map.put(entry[0], entry[1]);
            }
        }
        return map;
    }
}
