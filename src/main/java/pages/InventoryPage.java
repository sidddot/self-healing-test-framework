package pages;

import core.BasePage;
import org.openqa.selenium.WebDriver;

public class InventoryPage extends BasePage {
    public InventoryPage(WebDriver driver) {
        super(driver, "inventory_page");
    }

    public String getTitle() {
        return find("title").getText();
    }

    public void addBackpackToCart() {
        find("add_to_cart_backpack").click();
    }

    public String getCartCount() {
        return find("cart_badge").getText();
    }

    public void goToCart() {
        find("cart_link").click();
    }
}