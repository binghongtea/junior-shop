package test;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

public class Test8 {
    static int positiveInt(String input) {
        int value = Integer.parseInt(input.trim());
        if (value <= 0) throw new IllegalArgumentException("必须是正整数");
        return value;
    }
    public static void main(String[] args) {
        try {
            System.out.println(positiveInt("0"));
        } catch (IllegalArgumentException e) {
            System.out.println("输入无效");
        }
        try {
            System.out.println(positiveInt("-2"));
        } catch (IllegalArgumentException e) {
            System.out.println("输入无效");
        }
        try {
            System.out.println(positiveInt("5"));
        } catch (IllegalArgumentException e) {
            System.out.println("输入无效");
        }
        Path path = Path.of("learning-data", "order.txt");
        System.out.println(path.toAbsolutePath());
        System.out.println(path.isAbsolute());
        try {
            Files.createDirectories(path.getParent());
            String content = "订单1001，数量3，创建时间：" + LocalDateTime.now();
            Files.writeString(path, content, StandardCharsets.UTF_8);
            System.out.println(Files.readString(path, StandardCharsets.UTF_8));
        } catch (IOException e) {
            System.err.println("文件操作失败：" + e.getMessage());
        }
    }
}
