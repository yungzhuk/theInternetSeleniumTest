package readProperties;

import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;

public interface ConfigProvider {
    Config config = readConfig();

    static Config readConfig() {
        return ConfigFactory.systemProperties().hasPath("testProfile")
                ? ConfigFactory.load(ConfigFactory.systemProperties().getString("testProfile"))
                : ConfigFactory.load("application.conf");
    }

    String URL = readConfig().getString("url");

    String VALID_USERNAME = readConfig().getString("formValidation.valid.username");
    String VALID_EMAIL = readConfig().getString("formValidation.valid.email");
    String VALID_AGE = readConfig().getString("formValidation.valid.age");
    String VALID_WEBSITE = readConfig().getString("formValidation.valid.website");
    String VALID_PASSWORD = readConfig().getString("formValidation.valid.password");
}