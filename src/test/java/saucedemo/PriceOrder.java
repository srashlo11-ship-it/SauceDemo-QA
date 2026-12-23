package saucedemo;

import java.math.BigDecimal;
import java.util.List;

public final class PriceOrder {
    private PriceOrder() {
    }

    public static boolean isSorted(List<BigDecimal> prices, boolean ascending) {
        for (int i = 1; i < prices.size(); i++) {
            int comparison = prices.get(i - 1).compareTo(prices.get(i));
            if ((ascending && comparison > 0) || (!ascending && comparison < 0)) {
                return false;
            }
        }
        return true;
    }
}
