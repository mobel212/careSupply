package ma.caresupply;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.mongodb.autoconfigure.MongoAutoConfiguration;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@EnableMongoRepositories(basePackages = "ma.caresupply.repository.mongo")
public class CareSupplyApplication {

    public static void main(String[] args) {
        SpringApplication.run(CareSupplyApplication.class, args);
    }

}
