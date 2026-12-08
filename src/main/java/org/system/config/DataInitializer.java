package org.system.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.system.dao.MerchandiseDao;
import org.system.dao.UserDao;
import org.system.model.Merchandise;
import org.system.model.User;

import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserDao userDao, MerchandiseDao merchandiseDao) {
        return args -> {
            if (userDao.count() == 0) {
                User demoUser = new User();
                demoUser.setAccount("demo");
                demoUser.setUsername("Demo User");
                userDao.save(demoUser);
            }

            if (merchandiseDao.count() == 0) {
                merchandiseDao.saveAll(List.of(
                        createProduct("機械鍵盤", "Electronics", 2490f, 20, "青軸 RGB 背光機械鍵盤"),
                        createProduct("無線滑鼠", "Electronics", 1290f, 35, "人體工學靜音無線滑鼠"),
                        createProduct("降噪耳機", "Electronics", 3990f, 15, "主動降噪藍牙耳罩式耳機"),
                        createProduct("純棉大學T", "Clothing", 890f, 50, "重磅純棉寬鬆版型"),
                        createProduct("防風外套", "Clothing", 1680f, 25, "輕量防潑水防風連帽外套"),
                        createProduct("物件導向設計實戰", "Books", 580f, 40, "OOP 設計模式與實作指南"),
                        createProduct("精品濾掛咖啡 10入", "Food", 350f, 100, "中淺焙衣索比亞耶加雪菲")
                ));
            }
        };
    }

    private Merchandise createProduct(String name, String category, float price, int stock, String description) {
        Merchandise m = new Merchandise();
        m.setName(name);
        m.setCategory(category);
        m.setPrice(price);
        m.setStock(stock);
        m.setDescription(description);
        return m;
    }
}
