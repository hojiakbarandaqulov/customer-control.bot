package io.munkush.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
@EnableAsync
@SpringBootApplication
public class CustomerControlApplication {
	public static final Set<Long> ADMINS = ConcurrentHashMap.newKeySet();

	public static void main(String[] args) {
		SpringApplication.run(CustomerControlApplication.class, args);
	}

}
