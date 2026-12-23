package saucedemo;

import java.math.BigDecimal;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ReviewedTest extends BaseTest {
    private static final By PRICES = By.className("inventory_item_price");
    private static final By SORT = By.className("product_sort_container");

    @Test
    public void verifyLowToHighSort() {
        login(STANDARD_USER, PASSWORD);
        wait.until(ExpectedConditions.urlToBe(BASE_URL + "inventory.html"));
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(PRICES));

        List<BigDecimal> before = readPrices();
        Assert.assertTrue(before.size() > 1, "Expected multiple products");
        List<BigDecimal> expected = before.stream().sorted().toList();

        new Select(wait.until(ExpectedConditions.elementToBeClickable(SORT)))
                .selectByValue("lohi");

        // Read fresh elements after sorting, not the pre-sort element list.
        List<BigDecimal> actual = wait.withMessage("Prices did not become sorted after selecting lohi")
                .until(d -> {
                    List<BigDecimal> prices = readPrices();
                    return prices.size() == before.size() && PriceOrder.isSorted(prices, true)
                            ? prices : null;
                });

        Assert.assertEquals(actual, expected, "Prices must be sorted numerically without losing products");
    }

    private List<BigDecimal> readPrices() {
        return driver.findElements(PRICES).stream()
                .map(WebElement::getText)
                .map(text -> new BigDecimal(text.replace("$", "").trim()))
                .toList();
    }
}
