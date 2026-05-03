package pages;

import core.BasePage;
import org.openqa.selenium.WebDriver;

public class CheckoutOverviewPage extends BasePage {
    public CheckoutOverviewPage(WebDriver driver) {
        super(driver, "checkout_overview_page");
    }

    public void clickFinish() {
        find("finish_button").click();
    }
}