package test;

import java.util.ArrayList;
import java.util.List;

public class Test9 {
    public static void main(String[] args) {
        List<Integer> list = new ArrayList<Integer>(List.of(3,1,3,-2,0,5));
        System.out.println(list);
        List<Integer> result = list.stream().filter(n -> n > 0).distinct().sorted().toList();
        List<Integer> result2 = list.stream().filter(n -> n > 0).toList();
        Integer sum = result.stream().reduce(0, Integer::sum);
        Integer sum2 = result2.stream().reduce(0, Integer::sum);
        System.out.println(result);
        System.out.println(sum);
        System.out.println(sum2);
    }
}
