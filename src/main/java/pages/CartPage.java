package pages;

import core.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

public class CartPage extends BasePage {
    public CartPage(WebDriver driver) {
        super(driver, "cart_page");
    }

    public List<WebElement> getCartItems() {
        return findAll("cart_item");
    }

    public void clickCheckout() {
        find("checkout_button").click();
    }

    public void removeItem() {
        find("remove_button").click();
    }
}