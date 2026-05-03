package pages;

import core.BasePage;
import org.openqa.selenium.WebDriver;

public class CheckoutCompletePage extends BasePage {
    public CheckoutCompletePage(WebDriver driver) {
        super(driver, "checkout_complete_page");
    }

    public String getSuccessMessage() {
        return find("success_message").getText();
    }
}