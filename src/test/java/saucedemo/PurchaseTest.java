package saucedemo;

import java.math.BigDecimal;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

public class PurchaseTest extends BaseTest {
    private static final By ITEM_NAME = By.className("inventory_item_name");
    private static final By ITEM_PRICE = By.className("inventory_item_price");
    private static final By CART_ITEM = By.className("cart_item");

    @Test
    public void purchaseCheapestProduct() {
        login(STANDARD_USER, PASSWORD);
        wait.until(ExpectedConditions.urlToBe(BASE_URL + "inventory.html"));

        List<WebElement> products = wait.until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(By.className("inventory_item")));

        WebElement cheapestProduct = null;
        BigDecimal cheapestPrice = null;

        // Read every product price from the page instead of relying on a known product.
        for (WebElement product : products) {
            BigDecimal currentPrice = money(product.findElement(ITEM_PRICE).getText());
            if (cheapestPrice == null || currentPrice.compareTo(cheapestPrice) < 0) {
                cheapestPrice = currentPrice;
                cheapestProduct = product;
            }
        }
        Assert.assertNotNull(cheapestProduct, "No products found");
        String cheapestName = cheapestProduct.findElement(ITEM_NAME).getText();
        cheapestProduct.findElement(By.tagName("button")).click();

        click(By.className("shopping_cart_link"));
        wait.until(ExpectedConditions.urlToBe(BASE_URL + "cart.html"));
        assertCartItem(cheapestName, cheapestPrice);
        click(By.id("checkout"));

        wait.until(ExpectedConditions.urlToBe(BASE_URL + "checkout-step-one.html"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("first-name"))).sendKeys("Test");
        driver.findElement(By.id("last-name")).sendKeys("Customer");
        driver.findElement(By.id("postal-code")).sendKeys("12345");
        click(By.id("continue"));

        wait.until(ExpectedConditions.urlToBe(BASE_URL + "checkout-step-two.html"));
        assertCartItem(cheapestName, cheapestPrice);
        BigDecimal itemTotal = money(text(By.className("summary_subtotal_label")));
        BigDecimal tax = money(text(By.className("summary_tax_label")));
        BigDecimal total = money(text(By.className("summary_total_label")));

        assertMoney(itemTotal, cheapestPrice, "Item total does not match the selected product price");
        assertMoney(total, itemTotal.add(tax), "Total must equal item total plus tax");

        click(By.id("finish"));
        wait.until(ExpectedConditions.urlToBe(BASE_URL + "checkout-complete.html"));
        Assert.assertEquals(text(By.className("complete-header")), "Thank you for your order!",
                "Order completion confirmation is missing");
    }

    private void assertCartItem(String expectedName, BigDecimal expectedPrice) {
        List<WebElement> items = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(CART_ITEM));
        Assert.assertEquals(items.size(), 1, "Exactly one product should be present");
        WebElement item = items.get(0);
        Assert.assertEquals(item.findElement(ITEM_NAME).getText(), expectedName);
        Assert.assertEquals(item.findElement(By.className("cart_quantity")).getText(), "1");
        assertMoney(money(item.findElement(ITEM_PRICE).getText()), expectedPrice,
                "Product price changed during checkout");
    }

    private void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    private String text(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getText();
    }

    private static BigDecimal money(String text) {
        int dollar = text.indexOf('$');
        Assert.assertTrue(dollar >= 0, "Expected a dollar amount: " + text);
        return new BigDecimal(text.substring(dollar + 1).trim());
    }

    private static void assertMoney(BigDecimal actual, BigDecimal expected, String message) {
        Assert.assertTrue(actual.compareTo(expected) == 0,
                message + " — expected: " + expected + ", actual: " + actual);
    }
}
