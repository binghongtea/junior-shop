package test;


public class Test5 {
    static class Product {
        private final long id;
        private int stock;
        private final String name;
        Product(long id, int stock, String name) {
            if (id <= 0 || stock < 0 || name == null || name.isBlank()) {
                throw new IllegalArgumentException("编号或库存或名字不合法");
            }
            this.id = id;
            this.stock = stock;
            this.name = name;
        }
        public void deduct(int quantity) {
            if (quantity <= 0 || quantity > stock) {
                throw new IllegalArgumentException("购买数量不合法或库存不足");
            }
            stock -= quantity;
        }
        public void restock(int quantity) {
            if (quantity <= 0) {
                throw new IllegalArgumentException("补齐数量不合法");
            }
            stock += quantity;
        }
        public int getStock() { return stock; }
        public long getId() { return id; }
        public String getName() { return name; }
    }
    public static void main(String[] args) {
        Product first = new Product(1L, 10, "例子");
        Product same = first;
        same.deduct(3);
        same.restock(1);
        System.out.println(first.getStock());  // 7
        System.out.println(first == same);     // true
        System.out.println(same.getName());
    }
}
