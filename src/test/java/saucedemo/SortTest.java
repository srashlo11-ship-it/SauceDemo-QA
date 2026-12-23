package saucedemo;

import java.math.BigDecimal;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SortTest extends BaseTest {
    private static final By SORT = By.className("product_sort_container");
    private static final By PRICE = By.className("inventory_item_price");

    @Test
    public void sortPriceLowToHigh() {
        verifyPriceSort("lohi", true);
    }

    @Test
    public void sortPriceHighToLow() {
        verifyPriceSort("hilo", false);
    }

    private void verifyPriceSort(String option, boolean ascending) {
        login(STANDARD_USER, PASSWORD);
        wait.until(ExpectedConditions.urlToBe(BASE_URL + "inventory.html"));
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(PRICE));

        List<BigDecimal> before = readPrices();
        Assert.assertTrue(before.size() > 1, "Sorting requires more than one product");

        new Select(wait.until(ExpectedConditions.elementToBeClickable(SORT)))
                .selectByValue(option);

        wait.until(d -> {
            List<BigDecimal> prices = readPrices();
            return prices.size() == before.size() && PriceOrder.isSorted(prices, ascending);
        });
        List<BigDecimal> after = readPrices();
        Assert.assertTrue(PriceOrder.isSorted(after, ascending), "Incorrect price order: " + after);
        Assert.assertEquals(new Select(driver.findElement(SORT)).getFirstSelectedOption()
                .getDomProperty("value"), option, "Unexpected sort selection");
        Assert.assertEquals(after.stream().sorted().toList(), before.stream().sorted().toList(),
                "Sorting should not change the set of prices or number of products");
    }

    private List<BigDecimal> readPrices() {
        return driver.findElements(PRICE).stream()
                .map(WebElement::getText)
                .map(text -> new BigDecimal(text.replace("$", "").trim()))
                .toList();
    }
}
