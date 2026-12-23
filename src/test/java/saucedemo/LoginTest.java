package saucedemo;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {
    private static final By ERROR = By.cssSelector("[data-test='error']");
    private static final By INVENTORY = By.id("inventory_container");

    @Test(description = "LGN-001: Valid standard-user login")
    public void validLogin() {
        login(STANDARD_USER, PASSWORD);

        wait.until(ExpectedConditions.urlToBe(BASE_URL + "inventory.html"));
        Assert.assertEquals(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-test='title']"))).getText(), "Products");
        Assert.assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(INVENTORY))
                .isDisplayed(), "The inventory should be visible after login");
    }

    @Test(description = "LGN-002: Valid username, incorrect password")
    public void invalidPassword() {
        login(STANDARD_USER, "wrong_password");

        assertLoginRejected("Epic sadface: Username and password do not match any user in this service");
    }

    @Test(description = "LGN-004: Locked-out user cannot log in")
    public void lockedOutUser() {
        login("locked_out_user", PASSWORD);

        assertLoginRejected("Epic sadface: Sorry, this user has been locked out.");
    }

    private void assertLoginRejected(String expectedError) {
        String actualError = wait.until(ExpectedConditions.visibilityOfElementLocated(ERROR)).getText();
        Assert.assertEquals(actualError, expectedError, "Unexpected login error");
        Assert.assertEquals(driver.getCurrentUrl(), BASE_URL, "User should remain on the login page");
        Assert.assertTrue(driver.findElements(INVENTORY).isEmpty(), "Inventory must not be displayed");
    }
}
