package test;

public class Test6 {
    interface Notifier {
        void send(String message);
    }
    static class ConsoleNotifier implements Notifier {
        @Override
        public void send(String message) {
            System.out.println("通知：" + message);
        }
    }
    static class PrefixNotifier implements Notifier {
        @Override
        public void send(String message) {
            System.out.println("系统消息：" + message);
        }
    }
    enum Status { CREATED, CANCELLED }
    static class Box<T> {
        private final T value;
        Box(T value) { this.value = value; }
        T get() { return value; }
    }
    static void announce(Notifier notifier) {
        notifier.send("订单已创建");
    }
    public static void main(String[] args) {
        Notifier notifier = new ConsoleNotifier();
        Notifier notifier2 = new PrefixNotifier();
        announce(notifier);
        announce(notifier2);
        Box<String> box = new Box<>("Java");
        System.out.println(box.get());         // Java
        System.out.println(Status.CREATED);    // CREATED
    }
}

