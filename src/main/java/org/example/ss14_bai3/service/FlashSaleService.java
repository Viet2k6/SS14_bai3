package org.example.ss14_bai3.service;

import org.example.ss14_bai3.model.Order;
import org.example.ss14_bai3.model.Product;
import org.example.ss14_bai3.util.HibernateUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.StaleObjectStateException;
import org.springframework.stereotype.Service;

@Service
public class FlashSaleService {

    public String buyProduct(Long productId, int quantity) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            Product product = session.get(Product.class, productId);

            if (product == null) {
                throw new RuntimeException("Sản phẩm không tồn tại");
            }

            if (product.getStock() < quantity) {
                return "Hết hàng";
            }

            product.setStock(product.getStock() - quantity);
            session.update(product);

            Order order = new Order(productId, quantity, "SUCCESS");
            session.save(order);

            tx.commit();
            return "Mua thành công";

        } catch (StaleObjectStateException e) {
            if (tx != null) tx.rollback();
            return "Hệ thống đang bận, vui lòng thử lại sau";

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            return "Có lỗi xảy ra";

        } finally {
            session.close();
        }
    }
}
