package rabbit_mq.rabbit_mq_generic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class RabbitMqGenericApplication {

	public static void main(String[] args) {
		SpringApplication.run(RabbitMqGenericApplication.class, args);
	}

}
