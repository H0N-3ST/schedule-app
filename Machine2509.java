public class Machine2509 extends FlexoMachine {
    public Machine2509(double maxHoursPerDay, int stations) {
        super("2509", maxHoursPerDay, stations, aniloxMap(new int[][]{
                {84, 9},
                {87, 4},
                {96, 9},
                {100, 9},
                {104, 9},
                {108, 9},
                {112, 9},
                {120, 9}
        }));
    }
}
