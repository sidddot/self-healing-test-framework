package pages;

import core.BasePage;
import org.openqa.selenium.WebDriver;

public class CheckoutInfoPage extends BasePage {
    public CheckoutInfoPage(WebDriver driver) {
        super(driver, "checkout_info_page");
    }

    public void enterInformation(String firstName, String lastName, String zip) {
        find("first_name").sendKeys(firstName);
        find("last_name").sendKeys(lastName);
        find("postal_code").sendKeys(zip);
    }

    public void clickContinue() {
        find("continue_button").click();
    }
}