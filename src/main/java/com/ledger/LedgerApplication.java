package com.ledger;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.ledger.mapper")
@EnableScheduling
public class LedgerApplication {
    public static void main(String[] args) {
        ConfigurableApplicationContext ctx = SpringApplication.run(LedgerApplication.class, args);
        int port = ctx.getEnvironment().getProperty("server.port", Integer.class, 8080);
        String url = "http://localhost:" + port;
        System.out.println();
        System.out.println("============================================================");
        System.out.println("  个人复式记账与消费分析系统  启动成功！");
        System.out.println("  请在浏览器打开（IDEA 控制台可按住 Ctrl 点击下面的网址）：");
        System.out.println("  " + url);
        System.out.println("============================================================");
        System.out.println();
    }
}
