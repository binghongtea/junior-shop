package test;

import java.util.*;

public class Test7 {
    public static void main(String[] args) {
        List<String> strList = new ArrayList<String>(List.of("Java","Redis","Java","MySQL"));
        strList.add("Redis");
        Map<String,Integer> mapList = new HashMap<>();
        for (String str : strList) {
            mapList.put(str, mapList.getOrDefault(str, 0) + 1);
        }
        System.out.println(mapList);
    }
}
