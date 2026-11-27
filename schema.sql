CREATE DATABASE IF NOT EXISTS java_course CHARACTER SET utf8mb4;
USE java_course;
CREATE TABLE IF NOT EXISTS product (
  id BIGINT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  stock INT NOT NULL,
  CONSTRAINT chk_product_price CHECK(price>0),
  CONSTRAINT chk_product_stock CHECK(stock>=0)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS shop_order (
  id VARCHAR(36) PRIMARY KEY,
  product_id BIGINT NOT NULL,
  product_name VARCHAR(100) NOT NULL,
  unit_price DECIMAL(10,2) NOT NULL,
  quantity INT NOT NULL,
  total DECIMAL(14,2) NOT NULL,
  status VARCHAR(20) NOT NULL,
  created_at DATETIME NOT NULL,
  CONSTRAINT fk_order_product FOREIGN KEY(product_id) REFERENCES product(id),
  CONSTRAINT chk_order_qty CHECK(quantity>0),
  INDEX idx_order_status_created(status,created_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS notification (
  event_id VARCHAR(64) PRIMARY KEY,
  order_id VARCHAR(36) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;
INSERT INTO product(id,name,price,stock) VALUES(1,'键盘',99.90,10),(2,'鼠标',49.90,20)
ON DUPLICATE KEY UPDATE id=id;
