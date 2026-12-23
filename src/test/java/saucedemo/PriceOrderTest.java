package saucedemo;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class PriceOrderTest {
    @DataProvider(name = "priceLists")
    public Object[][] priceLists() {
        return new Object[][] {
            {prices("2.99", "9.99", "10.00"), true, true},
            {prices("10.00", "9.99", "2.99"), false, true},
            {prices("2.99", "10.00", "9.99"), true, false},
            {prices("10.00", "2.99", "9.99"), false, false},
            {prices("10.00", "9.99"), true, false},
            {prices("9.99", "10.00"), false, false},
            {prices("2.99", "2.990", "10.00"), true, true},
            {prices("10.00", "2.99", "2.99"), false, true},
            {prices("9.99"), true, true},
            {prices("9.99"), false, true},
            {prices(), true, true},
            {prices(), false, true}
        };
    }

    @Test(dataProvider = "priceLists")
    public void checkPriceOrder(List<BigDecimal> prices, boolean ascending, boolean expected) {
        Assert.assertEquals(PriceOrder.isSorted(prices, ascending), expected,
                "Prices: " + prices + ", ascending: " + ascending);
    }

    private static List<BigDecimal> prices(String... values) {
        return Arrays.stream(values).map(BigDecimal::new).toList();
    }
}
