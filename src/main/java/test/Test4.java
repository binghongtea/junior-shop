package test;

public class Test4 {
    static int countPositive(int[] nums) {
        int total = 0;

        if (nums == null) {
            throw new IllegalArgumentException("数组不能为空");
        } else if (nums.length == 0) {
            return 0;
        }

        for (int i = 0; i < nums.length; i++) {
            if (nums[i] > 0) {
                total += 1;
            }
        }
        return total;

    }

    public static void main(String[] args) {
        int[] nums = null;
        System.out.println(countPositive(nums));
    }
}
