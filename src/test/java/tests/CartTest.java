package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;

public class CartTest extends BaseTest {

    @Test(groups = "smoke")
    public void testFullCheckoutFlow() {
        // 1. Login
        new LoginPage(driver).login("standard_user", "secret_sauce");

        // 2. Add item to cart
        InventoryPage inventory = new InventoryPage(driver);
        inventory.addBackpackToCart();
        Assert.assertEquals(inventory.getCartCount(), "1");
        inventory.goToCart();

        // 3. Go to Checkout
        CartPage cart = new CartPage(driver);
        cart.clickCheckout();

        // 4. Enter Info
        CheckoutInfoPage infoPage = new CheckoutInfoPage(driver);
        infoPage.enterInformation("John", "Doe", "12345");
        infoPage.clickContinue();

        // 5. Confirm Overview
        CheckoutOverviewPage overviewPage = new CheckoutOverviewPage(driver);
        overviewPage.clickFinish();

        // 6. Assert Order is Complete!
        CheckoutCompletePage completePage = new CheckoutCompletePage(driver);
        Assert.assertEquals(completePage.getSuccessMessage(), "Thank you for your order!");
    }

    @Test(groups = "regression")
    public void testRemoveItemFromCart() {
        new LoginPage(driver).login("standard_user", "secret_sauce");

        InventoryPage inventory = new InventoryPage(driver);
        inventory.addBackpackToCart();
        inventory.goToCart();

        CartPage cart = new CartPage(driver);
        cart.removeItem();
        Assert.assertEquals(cart.getCartItems().size(), 0);
    }
}