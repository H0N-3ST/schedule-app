public abstract class Machine {
    private final String name;
    private final double maxHoursPerDay;
    private final int stations;

    protected Machine(String name, double maxHoursPerDay, int stations) {
        this.name = name;
        this.maxHoursPerDay = maxHoursPerDay;
        this.stations = stations;
    }

    public String getName() {
        return name;
    }

    public double getMaxHoursPerDay() {
        return maxHoursPerDay;
    }

    public int getStations() {
        return stations;
    }

    @Override
    public String toString() {
        return name;
    }
}
