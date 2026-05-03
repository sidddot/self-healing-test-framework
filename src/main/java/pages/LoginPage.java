package pages;

import core.BasePage;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    public LoginPage(WebDriver driver) {
        super(driver, "login_page");
    }

    public void login(String username, String password) {
        find("username_field").clear();
        find("username_field").sendKeys(username);
        find("password_field").clear();
        find("password_field").sendKeys(password);
        find("login_button").click();
    }

    public String getErrorMessage() {
        return find("error_message").getText();
    }
}