
public class NestedLoops {
    public void testLoops() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                System.out.println(i + j);
            }
        }

        int x = 0;

        while (x < 5) {
            x++;
        }

        do {
            x--;
        } while (x > 0);
    }
}
